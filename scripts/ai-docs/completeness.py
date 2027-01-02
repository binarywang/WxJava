"""Collect evidence for a manual integration review, without executing business code."""
import hashlib
import json
from pathlib import Path
import re
from urllib.parse import urlsplit

if __package__:
  from .business import (AUTHORIZATION_METHODS, LAUNCH_LITERALS, LAUNCH_PREFIX, NOTIFICATION_SCENARIOS,
                         MESSAGE_ID_SCENARIOS, RULES, MP_ENCRYPTION, PAY_QUERIES, business_review,
                         mp_encryption_sites, payment_writes, sites)
  from .doctor import configuration_entries
  from .routes import template_routes
  from .preflight import MP_SERVICES, MULTI_SOLON
  from .reuse import CHANNELS, clean, method_ranges
  from .assertions import collect_tests
  from .templates import (CONTROLLER_SCENARIOS, DEFAULT_PACKAGE, PAY_CHECKOUT, STARTER_FILE, STARTER_METHOD,
                          checkout_login_key, fixed_keys, scoped_configuration, template_spec, valid_package)
else:
  from business import (AUTHORIZATION_METHODS, LAUNCH_LITERALS, LAUNCH_PREFIX, NOTIFICATION_SCENARIOS,
                        MESSAGE_ID_SCENARIOS, RULES, MP_ENCRYPTION, PAY_QUERIES, business_review,
                        mp_encryption_sites, payment_writes, sites)
  from doctor import configuration_entries
  from routes import template_routes
  from preflight import MP_SERVICES, MULTI_SOLON
  from reuse import CHANNELS, clean, method_ranges
  from assertions import collect_tests
  from templates import (CONTROLLER_SCENARIOS, DEFAULT_PACKAGE, PAY_CHECKOUT, STARTER_FILE, STARTER_METHOD,
                          checkout_login_key, fixed_keys, scoped_configuration, template_spec, valid_package)


CONFIGURATION_ADVICE = {
  "websiteAccountMismatch": "疑似引用公众号凭据。核实网站应用的独立 AppID 与密钥，检查部署变量映射",
  "invalidWebsiteCallback": "使用包含主机名的完整 HTTPS 回调地址，移除用户信息与片段，核对网站应用回调域",
  "includedOnly": "仅在附加模块找到此键。确认启动模块加载了该配置或由外部注入",
  "emptySetting": "示例所需的配置键已声明但值为空。确认生效的配置来源和覆盖顺序，使用占位值验证绑定",
  "invalidProxyPort": "代理端口应为 1 至 65535 的整数",
  "invalidProxyHost": "代理主机应只包含主机名或地址，去掉协议、认证信息、端口和路径",
  "invalidMpAesKey": "核对公众号后台的 EncodingAESKey，标准 Base64 解码后应为 32 字节。通过环境变量注入，勿记录密钥",
  "invalidAgentId": "核对应用 AgentId 的十进制数值范围与实际 Starter 属性类型",
  "checkoutAppIdMismatch": "核对生效配置，按支付 AppID 读取当前用户的 OpenID，勿跨应用复用",
  "duplicateTenantAppId": "同一配置文档内多个租户使用了相同的 AppID 或占位符。核实生效值，确保每个租户的 AppID 唯一",
  "sharedCallbackTarget": "与同一文档的 wx.pay.notify-url 使用相同地址或变量。核对支付和退款通知路由，若网关共用入口，请分别验证两类事件的分发",
  "callbackRouteMismatch": "通知地址的路径匹配另一类通知的 Controller 模板。核对支付和退款地址是否填反，若网关改写路径，请验证实际转发目标",
  "callbackPlaceholderMismatch": "占位符与另一类通知的示例变量同名。核实支付和退款回调各自的配置来源",
  "placeholderMismatch": "占位符与同一产品另一配置键的示例变量同名。核对变量映射和实际绑定，保留有意使用的自定义名称",
}
OPPOSITE_CALLBACK = {"wx.pay.notifyurl": "WX_PAY_REFUND_NOTIFY_URL", "wx.pay.refundnotifyurl": "WX_PAY_NOTIFY_URL"}
TENANT_APP_ID = {
  "ma": "wx.ma.apps.{account}.app-id",
  "mp": "wx.mp.apps.{account}.app-id",
}


def opposite_callback_paths(root, scenarios):
  if "pay-refund" not in scenarios and PAY_CHECKOUT.isdisjoint(scenarios):
    return {}
  paths = {}
  for key, name in (("wx.pay.notifyurl", "pay-refund-notify"), ("wx.pay.refundnotifyurl", "pay-notify")):
    posts = {path for method, path, _ in template_routes(root, template_spec(name)) if method == "POST"}
    if len(posts) != 1:
      return {}
    path = posts.pop()
    if path == "/" or "{" in path or any(p.endswith(path) or path.endswith(p) for p in paths.values()):
      return {}
    paths[key] = path
  return paths


def configuration_issue(key, value, bindings, agent_id_type=None, opposite_path=None):
  if value is None:
    return None
  expected, optional = bindings.get(key, (None, False))
  if expected and not optional and not value.strip():
    return "emptySetting"
  if (expected and key in ("wx.website.appid", "wx.website.secret")
      and re.fullmatch(r"\$\{(?:WX_MP_APP_ID|WX_MP_SECRET|wx\.mp\.(?:app-id|appId|secret))(?::[^{}]*)?\}", value)):
    return "websiteAccountMismatch"
  if (expected and key == "wx.website.callback" and "${" not in value
      and re.match(r"(?:[A-Za-z][A-Za-z0-9+.-]*:|/)", value)):
    try:
      uri = urlsplit(value)
      if uri.scheme != "https" or not uri.hostname or uri.username is not None or "#" in value:
        return "invalidWebsiteCallback"
    except ValueError:
      return "invalidWebsiteCallback"
  if expected and opposite_path and "${" not in value:
    try:
      uri = urlsplit(value)
      if uri.scheme in ("https", "http") and uri.hostname and uri.path.rstrip("/").endswith(opposite_path):
        return "callbackRouteMismatch"
    except ValueError:
      return None
  if expected and "${" not in value:
    # Match WxMpCryptUtil's standard Base64 alphabet and removal of ASCII spaces.
    # Leave encrypted properties, multiline YAML and external bindings to runtime validation.
    if (key == "wx.mp.aeskey" and not value.startswith(("ENC(", "{cipher}", "|", ">", "#{", "@"))
        and not re.fullmatch(r"[A-Za-z0-9+/]{43}=?", value.replace(" ", ""))):
      return "invalidMpAesKey"
    if key == "wx.mp.configstorage.httpproxyport":
      digits = value.lstrip("0")
      if not re.fullmatch(r"[0-9]{1,5}", digits) or int(digits) > 65535:
        return "invalidProxyPort"
    if key == "wx.mp.configstorage.httpproxyhost" and re.search(r"[/@?#\s]|^[^:]+:[0-9]+$", value):
      return "invalidProxyHost"
  if key == "wx.cp.agentid":
    # Leave placeholders, custom conversion and complex YAML to the application's binder.
    if re.fullmatch(r"[+-]?[0-9]+", value):
      digits = value.lstrip("+-").lstrip("0") or "0"
      bound = 2 ** 31 if agent_id_type == "Integer" else 2 ** 63
      limit = str(bound if value.startswith("-") else bound - 1)
      if (len(digits), digits) > (len(limit), limit):
        return "invalidAgentId"
    elif re.fullmatch(r"[A-Za-z][A-Za-z0-9._-]*", value):
      return "invalidAgentId"
  match = re.fullmatch(r"\$\{(WX_[A-Z0-9_]+)(?::[^{}]*)?\}", value)
  if not match:
    return None
  if match[1] == OPPOSITE_CALLBACK.get(key):
    return "callbackPlaceholderMismatch"
  if expected and expected != match[1]:
    prefix = key.rpartition(".")[0] + "."
    if any(other.startswith(prefix) and name == match[1] for other, (name, _) in bindings.items()):
      return "placeholderMismatch"
  return None


def collect_flow(flow, relative, raw):
  base = flow["module"] / "src/test/java"
  if relative.name != Path(flow["file"]).name or base not in relative.parents:
    return
  package = ".".join(relative.parent.relative_to(base).parts)
  if not valid_package(package) or relative.parent != base / package.replace(".", "/"):
    return
  if flow["fixture"] != "missing":
    flow["fixture"] = "ambiguous"
    return
  matched = any(raw == code.replace(DEFAULT_PACKAGE, package) for code in flow["sources"])
  flow.update({"file": relative.as_posix(), "package": package, "class": package + "." + relative.stem,
               "fixture": "matched" if matched else "modified"})


def compare_checkout_ids(documents, login_key, relative, evidence):
  for entries in documents.values():
    payment = entries.get("wx.pay.appid")
    login = entries.get(login_key.replace("-", ""))
    if not payment or not login:
      continue
    if not all(value and re.fullmatch(r"[A-Za-z0-9_-]+", value) for value in (payment[0], login[0])):
      continue
    if payment[0] != login[0]:
      evidence.setdefault("checkoutMismatch", {
        "key": "wx.pay.app-id", "code": "checkoutAppIdMismatch", "scope": payment[2],
        "file": relative.as_posix(), "line": payment[1], "relatedKey": login_key, "relatedLine": login[1]})
      return


def callback_target(value):
  if value and re.fullmatch(r"https?://[^\s{}]+", value):
    return value
  placeholder = re.fullmatch(r"\$\{([A-Za-z_][A-Za-z0-9_.-]*):?\}", value or "")
  return placeholder[1] if placeholder else None


def compare_callback_targets(documents, relative, evidence):
  for entries in documents.values():
    payment = entries.get("wx.pay.notifyurl")
    refund = entries.get("wx.pay.refundnotifyurl")
    if not payment or not refund:
      continue
    target = callback_target(payment[0])
    if not target or target != callback_target(refund[0]):
      continue
    evidence.setdefault("sharedCallbackTarget", {
      "key": "wx.pay.refund-notify-url", "code": "sharedCallbackTarget", "scope": refund[2],
      "file": relative.as_posix(), "line": refund[1], "relatedKey": "wx.pay.notify-url", "relatedLine": payment[1]})
    return


def collect(path, relative, scenarios, evidence, startup, is_test):
  if path.suffix != ".java":
    if path.name == "lombok.config" and not is_test:
      evidence["lombok"][relative.parent] = relative.as_posix()
      return
    if not is_test and re.fullmatch(r"(application|app)(-[\w.-]+)?\.(properties|ya?ml)", path.name):
      try:
        # Keep comparisons local to this file. Never put account names or scalar values in the report.
        tenant_ids = {}
        login_key = checkout_login_key(scenarios) if startup else None
        if login_key and not {"wx.pay.appid", login_key.replace("-", "")} <= evidence["guideBindings"].keys():
          login_key = None
        paired_keys = {"wx.pay.appid", login_key.replace("-", "")} if login_key else set()
        compare_callbacks = (startup and "pay-refund" in scenarios and not PAY_CHECKOUT.isdisjoint(scenarios)
                             and OPPOSITE_CALLBACK.keys() <= evidence["guideBindings"].keys())
        if compare_callbacks:
          paired_keys.update(OPPOSITE_CALLBACK)
        documents = {}
        for key, line, value, scope, document in configuration_entries(path):
          if not key.startswith("wx."):
            continue
          location = {"file": relative.as_posix(), "line": line}
          if startup and re.fullmatch(r"wx\.(?:ma|mp)\.apps\.[^.]+\.appid", key):
            tenant_ids[document, key] = (value, line, scope)
          if key in paired_keys:
            entries = documents.setdefault(document, {})
            # Duplicate declarations have ambiguous precedence.
            entries[key] = None if key in entries else (value, line, scope)
          # The startup module is visited before all included builds.
          if not startup and key in evidence["keys"]:
            continue
          if startup:
            evidence["startupScopes"].setdefault(key, set()).add(scope)
          evidence["keys"].setdefault(key, location)
          code = (configuration_issue(key, value, evidence["guideBindings"], evidence["agentIdType"],
                                      evidence["oppositeCallbackPaths"].get(key)) if startup else "includedOnly")
          if code:
            evidence["configurationChecks"].setdefault(key, {**location, "code": code,
                                                              "scope": scope if startup else "included"})
        if login_key:
          compare_checkout_ids(documents, login_key, relative, evidence)
        if compare_callbacks:
          compare_callback_targets(documents, relative, evidence)
        seen = {}
        for (document, key), (value, line, scope) in tenant_ids.items():
          if not value or not re.fullmatch(r"[a-zA-Z0-9_-]+|\$\{[a-zA-Z_][a-zA-Z0-9_]*\}", value):
            continue
          product = key.split(".")[1]
          previous = seen.setdefault((document, product, value), line)
          if previous != line:
            evidence["configurationChecks"].setdefault(TENANT_APP_ID[product].replace("-", ""), {
              "file": relative.as_posix(), "line": line, "relatedLine": previous,
              "code": "duplicateTenantAppId", "scope": scope})
      except (OSError, UnicodeError):
        evidence["unreadable"] += 1
    return
  try:
    raw = path.read_text(encoding="utf-8")
    keyed = None
    callback_source = None
    if LAUNCH_PREFIX.keys() & scenarios.keys() and not is_test and "createOrderV3" in raw:
      # Keep only known keys locally. Mask them at equal width for the shared call graph.
      keyed = clean(raw, keep_literals=LAUNCH_LITERALS)
      source = re.sub(r'"[a-zA-Z]+"', lambda m: " " * len(m[0]), keyed)
    else:
      source = clean(raw)
    if (not is_test and "setNotifyUrl" in source and "getConfig" in source
        and ("pay-refund" in scenarios or not PAY_CHECKOUT.isdisjoint(scenarios))):
      # Preserve literal arguments in getConfig("...") as a single marker, not an empty argument list.
      callback_source = clean(raw, keep_literals=LAUNCH_LITERALS if keyed else (), literal_mask="?")
  except (OSError, UnicodeError):
    evidence["unreadable"] += 1
    return
  if is_test:
    if startup:
      for flow in evidence.get("flows", ()):
        collect_flow(flow, relative, raw)
    wiring_method = None
    if relative == evidence["startupModule"] / STARTER_FILE:
      # A context check exercises wiring, not any specific SDK business method.
      if (re.search(r"\bpackage\s+example\.starter\s*;", source)
          and re.search(r"\bclass\s+WxJavaStarterTest\b", source)
          and re.search(r"@Test\s+public\s+void\s+" + STARTER_METHOD + r"\s*\(\s*\)", source)):
        selected = {stem: scenario for stem, scenario in CONTROLLER_SCENARIOS.items()
                    if f"assertNotNull(context.getBean({stem}Controller.class))" in source}
        imports = re.findall(r"\bimport\s+([\w.]+)\.\*\s*;", source)
        packages = [name for name in imports if valid_package(name) and f'@ComponentScan("{name}")' in raw]
        if len(packages) == 1:
          evidence["starterTest"] = {"file": relative.as_posix(), "controllers": selected, "package": packages[0]}
        wiring_method = STARTER_METHOD
    collect_tests(source, relative, scenarios, evidence, wiring_method=wiring_method)
    return
  literals = evidence.get("websiteLiterals")
  if startup and literals and "wx.website." in raw and "buildQrConnectUrl" in source:
    # Only count the template keys still injected by the website service, never comments or test fixtures.
    bindings = clean(raw, keep_literals=literals)
    for literal, key in literals.items():
      if re.search(r"@(?:org\.springframework\.beans\.factory\.annotation\.)?Value\s*\(\s*"
                   + re.escape(literal) + r"\s*\)", bindings):
        evidence.setdefault("websiteKeys", set()).add(key)
  ranges = []
  injected = None
  if evidence["graph"] is not None:
    ranges = list(method_ranges(source))
    injected = evidence["graph"].add(relative.as_posix(), source, ranges)
  if "mp-message" in scenarios:
    for key, offset in mp_encryption_sites(source, ranges):
      location = {"file": relative.as_posix(), "line": source.count("\n", 0, offset) + 1}
      evidence.setdefault("mpEncryption", {}).setdefault(key, location)
  queries = {}
  for name, site, method in sites(source, relative.as_posix(), scenarios, ranges, injected, keyed,
                                  sharing=evidence.get("profitSharing", False), callback_source=callback_source):
    if name in PAY_QUERIES and method is not None:
      queries.setdefault(method, set()).add(name)
    group = "business" if method is not None else "authorizations"
    if "channel" in site:
      group = "otherPaymentChannels"
    entries = evidence.setdefault(group, {}).setdefault(name, [])
    entries.append((site, method))
    entries.sort(key=lambda entry: (entry[0]["file"], entry[0]["line"]))
    del entries[6:]
  file = relative.as_posix()
  if queries and file in evidence["graph"].sources:
    for method, names in queries.items():
      for name in names:
        evidence.setdefault("queryMethods", {}).setdefault(name, set()).add((file, method))
  for method, operation, line in payment_writes(source, ranges, queries):
    for scenario in queries[method]:
      writes = evidence.setdefault("queryWrites", {}).setdefault(scenario, {"count": 0, "sites": []})
      record_write(writes, {"file": file, "line": line, "method": operation})
  for match in re.finditer(r"\b(catch\s*\([^)]*\)\s*\{|throws\s+[\w.]+)", source):
    marker = "throws" if match[1].startswith("throws") else "catch"
    if marker == "catch" and re.match(r"\s*}", source[match.end():]):
      marker = "emptyCatch"
    evidence["exceptions"].setdefault(relative.as_posix(), {}).setdefault(marker, source.count("\n", 0, match.start()) + 1)


def record_write(writes, site):
  writes["count"] += 1
  writes["sites"].append(site)
  writes["sites"].sort(key=lambda item: (item["file"], item["line"]))
  del writes["sites"][5:]


def review_query_writes(evidence, scenario, business):
  direct = evidence.get("queryWrites", {}).get(scenario, {})
  writes = {"count": direct.get("count", 0), "sites": list(direct.get("sites", []))}
  graph = evidence["graph"]
  roots = evidence.get("business", {}).get(scenario, [])[:5]
  paths, limited = graph.callees((site["file"], method) for site, method in roots)
  if limited:
    business["traces"]["truncated"] = True
  # A callee can itself contain a query outside the first five sites. Its writes were counted at collection.
  counted = evidence.get("queryMethods", {}).get(scenario, ())
  files = {}
  for (file, method), calls in paths.items():
    if (file, method) not in counted:
      files.setdefault(file, {})[method] = calls
  for file, methods in files.items():
    source = graph.sources[file]
    for method, operation, line in payment_writes(source, list(method_ranges(source)), methods):
      record_write(writes, {"file": file, "line": line, "method": operation, "calls": methods[method]})
  if writes["count"]:
    return dict(writes, truncated=writes["count"] > len(writes["sites"]))


def factory_bindings(graph, rows):
  """Keep the displayed factory order and reject duplicate definitions or overloaded methods."""
  result = []
  for row in rows:
    file = row["file"]
    binding = graph.beans.bindings.get((file, row["line"]))
    if binding and (graph.types.get(binding[0]) != file or not graph.definitions.get(binding[:2])):
      binding = None
    result.append((binding, file))
  return result


def implementation_rows(context):
  """Use the displayed order, including the single implementation on a resolved call."""
  return [context["implementation"]] if "implementation" in context else context.get("candidates", ())


def implementation_bindings(graph, binding, context):
  rows = implementation_rows(context)
  if not binding or not rows:
    return ()
  choices = graph.implementations.get(binding[2], {})
  owners = {row["file"]: name for name, row in choices.items() if graph.types.get(name) == row["file"]}
  return [(owners.get(row["file"]), row["file"]) for row in rows]


# In review order. These are follow-up checks, never Spring bean selection rules.
INJECTION_ACTIONS = {
  "valueMismatch": "核对字段与生成构造器参数的限定值、编译版本和实际注入账号",
  "missingAnnotation": "检查 lombok.copyableAnnotations 或在显式构造器参数上标注限定注解",
  "splitMatches": "分别核对名称和限定注解指向的候选，检查注册条件和实际注入对象",
  "multipleMatches": "检查多个匹配候选的注册条件、优先级与账号隔离测试",
  "incomplete": "核对扫描范围、编译产物、动态名称及未列出的候选，补齐证据后重新检查",
  "noMatch": "已比较的候选中未发现相同值，核对其他别名、配置和外部注册",
  "noCandidates": "当前调用没有可比对的候选，检查 Starter 自动配置、其他模块和动态注册",
  "singleMatch": "核实该候选是否实际生效，并用不同账号验证隔离",
}
INJECTION_ORDER = {reason: rank for rank, reason in enumerate(INJECTION_ACTIONS)}


def candidate_check(rows, index_key, total, incomplete):
  """Compare indices only within one group. A name and qualifier on one row count once."""
  names, qualifiers, unknown = [], [], []
  for row in rows:
    index = row[index_key]
    name = row.get("beanName") or row.get("methodName") or row.get("componentName")
    qualifier = row.get("qualifier")
    if name == "same":
      names.append(index)
    if qualifier == "same":
      qualifiers.append(index)
    if row["status"] != "compared" or "unknown" in (name, qualifier):
      unknown.append(index)
  omitted = max(0, total - len(rows))
  matches = set(names).union(qualifiers)
  if names and qualifiers and set(names).isdisjoint(qualifiers):
    reason = "splitMatches"
  elif len(matches) > 1:
    reason = "multipleMatches"
  elif unknown or omitted or incomplete:
    reason = "incomplete"
  else:
    reason = "singleMatch" if matches else "noMatch"
  return {"reason": reason, "nameMatches": names, "qualifierMatches": qualifiers,
          "unknownIndexes": unknown, "omitted": omitted}


def injection_checks(compiled, context, incomplete):
  factories = compiled.get("factoryComparisons")
  implementations = compiled.get("implementationComparisons")
  if factories:
    yield {"group": "factories", **candidate_check(factories, "factoryIndex", context["factoryCount"], incomplete)}
  if implementations:
    total = context.get("candidateCount", len(implementations))
    yield {"group": "implementations", **candidate_check(implementations, "candidateIndex", total, incomplete)}
  if factories or implementations:
    return
  reason = "incomplete"
  if compiled["status"] == "missing":
    reason = "missingAnnotation"
  elif compiled.get("valueComparison") == "different":
    reason = "valueMismatch"
  elif not incomplete and (compiled.get("valueComparison") == "same" or compiled.get("valueStatus") == "literal"):
    reason = "noCandidates"
  yield {"group": "injection", "reason": reason}


def injection_locations(business):
  """Keep the candidate owner and the originating SDK site alongside each review pointer."""
  for index, site in enumerate(business["sites"]):
    yield site, site, f"/business/sites/{index}/injection", site
  traces = business["traces"]
  for group in ("paths", "unresolved"):
    for index, trace in enumerate(traces.get(group, [])):
      site = business["sites"][trace["siteIndex"]]
      for hop, call in enumerate(trace["calls"]):
        context = trace if group == "unresolved" and hop == len(trace["calls"]) - 1 else call
        yield call, context, f"/business/traces/{group}/{index}/calls/{hop}/injection", site


def review_injections(business, evidence, pending):
  """Associate source injection points with nearby config files and existing compiled evidence."""
  configs = evidence["lombok"]
  graph = evidence["graph"]
  reader = evidence["compiled"]
  checks, seen = [], set()
  incomplete = graph.limited or bool(evidence["unreadable"])
  found = False
  statuses = set()
  comparisons = set()
  explicit = set()
  components = False
  for item, context, pointer, _ in injection_locations(business):
    hint = item.get("injection", {})
    kind = hint.get("kind")
    files = []
    if kind == "lombokConstructor":
      found = True
      files = [configs[parent] for parent in Path(item["file"]).parents if parent in configs]
      if files:
        hint["configFiles"] = files[:5]
        if len(files) > 5:
          business["traces"]["truncated"] = True
      expected = {"Qualifier", "Named"}.intersection(hint.get("fieldAnnotations", {}))
    elif reader.compare and kind == "field":
      expected = {"Qualifier", "Named", "Resource"}.intersection(hint.get("annotations", {}))
    elif reader.compare and kind in ("constructor", "method"):
      expected = {"Qualifier", "Named"}.intersection(hint.get("parameterAnnotations", {}))
    else:
      continue
    if not expected:
      continue
    # Calls through the same injection share a hint. Keep its first pointer and compiled evidence together.
    if reader.compare:
      if id(hint) in seen:
        continue
      seen.add(id(hint))
    binding = graph.injection_binding(item["file"], hint)
    factories = factory_bindings(graph, context.get("factories", ())) if reader.compare else ()
    implementations = implementation_bindings(graph, binding, context) if reader.compare else ()
    compiled = reader.inspect(kind, binding, expected, [item["file"], *files], factories, implementations)
    hint["compiled"] = compiled
    if reader.compare:
      for check in injection_checks(compiled, context, incomplete):
        if incomplete:
          check["scanIncomplete"] = True
        checks.append({"at": pointer, "file": item["file"], "line": hint.get("parameterLine", hint["line"]), **check,
                       "next": INJECTION_ACTIONS[check["reason"]]})
    if "implementationComparisons" in compiled:
      components = True
    if kind == "lombokConstructor":
      statuses.add(compiled["status"])
      if "valueComparison" in compiled:
        comparisons.add(compiled["valueComparison"])
    else:
      explicit.add(compiled.get("valueStatus", compiled["status"]))
  if components:
    pending.append("按 candidateIndex 核对接口实现的组件名、限定注解和注册条件，不能按名称直接选定实现")
  if "literal" in explicit:
    pending.append("核对字段或参数的限定值、候选 Bean 的注册条件和实际注入账号")
  if explicit - {"literal"}:
    pending.append("部分字段或参数的限定值无法静态比对，请核对编译产物、动态名称和实际装配")
  if found:
    pending.append("核对 Lombok 实际生成的构造器、参数类型和 Spring 装配结果")
  if "missing" in statuses:
    pending.append("编译产物的构造器参数缺少字段上的限定注解，请核对 lombok.copyableAnnotations 或显式标注构造器参数")
  if statuses - {"present", "missing"}:
    pending.append("核对 lombok.copyableAnnotations 和生成的参数注解，不能仅凭字段限定注解决定实际账号")
  if "different" in comparisons:
    pending.append("编译产物中字段和构造器参数的限定值不一致，请核对生成代码和实际注入的微信账号")
  if "same" in comparisons:
    pending.append("字段与参数的限定值相同，仍需核对候选工厂的名称、限定注解、注册条件和微信账号隔离")
  if "unknown" in comparisons or ("present" in statuses and not comparisons):
    pending.append("已在构造器参数发现同类型限定注解，仍需核对限定值和实际注入的微信账号")
  checks.sort(key=lambda row: INJECTION_ORDER[row["reason"]])
  return checks


def injection_details(index, step, topic, build, truncated):
  """Bind one reference to the public evidence for an injection, including both candidate groups."""
  review = step["review"]
  business = review["business"]
  groups = {}
  for row in review["injectionChecks"]:
    groups.setdefault(row["at"], []).append(row)
  for item, context, pointer, site in injection_locations(business):
    rows = groups.get(pointer)
    if not rows:
      continue
    keys = ("interface", "implementation", "candidates", "candidateCount", "reason", "factories", "factoryCount")
    detail = {
      "scenario": step["scenario"], "at": f"/steps/{index}/review" + pointer,
      "file": rows[0]["file"], "line": rows[0]["line"], "anchor": business["anchor"],
      "site": {"file": site["file"], "line": site["line"]},
      "injection": item["injection"], "context": {key: context[key] for key in keys if key in context},
      "checks": [{k: v for k, v in row.items() if k not in ("at", "file", "line")} for row in rows],
    }
    if item is not site:
      detail["call"] = {"file": item["file"], "line": item["line"]}
    # Never hash raw annotation values, source text or class bytes. Recompute on each request.
    evidence = json.dumps([topic, build, truncated, detail], sort_keys=True, separators=(",", ":"))
    detail["detailRef"] = hashlib.sha256(evidence.encode("utf-8")).hexdigest()[:24]
    yield detail


def summarize_injections(steps, topic, build, detail_ref):
  """Return a cross-scenario list or the evidence for exactly one current reference."""
  checks, coverage = [], []
  for index, step in enumerate(steps):
    scenario = step["scenario"]
    review = step["review"]
    business = review.get("business")
    rows = review.get("injectionChecks", [])
    if not business:
      status = "unsupported"
    elif not business["sites"]:
      status = "noSites"
    else:
      status = "listed" if rows else "noChecks"
    truncated = bool(business and (business["truncated"] or business["traces"]["truncated"]))
    scope = {"scenario": scenario, "status": status, "truncated": truncated, "preflight": step["preflight"]}
    coverage.append(scope)
    if not rows:
      continue
    for detail in injection_details(index, step, topic, build, truncated):
      if detail_ref is not None:
        if detail["detailRef"] == detail_ref:
          return {"coverage": [scope], "injectionDetail": detail}
        continue
      context = detail["context"]
      location = {key: detail[key] for key in ("scenario", "at", "file", "line", "detailRef")}
      for row in detail["checks"]:
        check = {**location, **row}
        if row["group"] != "injection":
          sources = context["factories"] if row["group"] == "factories" else implementation_rows(context)
          check["candidates"] = [{"file": source["file"], "line": source["line"]} for source in sources]
        checks.append(check)
  if detail_ref is not None:
    raise ValueError("当前方案找不到对应的注入证据，请重新获取注入摘要并使用最新的 detailRef")
  checks.sort(key=lambda row: INJECTION_ORDER[row["reason"]])
  return {"coverage": coverage, "injectionChecks": checks}


def summarize(step, dependency, evidence, resolved):
  artifact = dependency["artifact"]
  state = "unconfirmed"
  if artifact and artifact in resolved:
    state = "resolved"
  elif artifact and artifact in dependency["existing"]:
    state = "declared"
  calls = [hit for hit in step["reuseEvidence"] if hit["kind"] == "call"]
  markers = []
  for call in calls:
    for kind, line in evidence["exceptions"].get(call["file"], {}).items():
      markers.append({"file": call["file"], "line": line, "kind": kind})
  keys = []
  prefix = dependency["module"]
  sample = scoped_configuration(prefix, dependency.get("configurationExample", ""), [step["scenario"]], required_only=True)
  # Dynamic account names are not fixed configuration keys.
  if sample.startswith(f"wx:\n  {prefix}:"):
    for name in fixed_keys(prefix, sample):
      keys.append({"key": name, "location": evidence["keys"].get(name.replace("-", ""))})
  if step["scenario"] == "website-login":
    for name in evidence.get("websiteLiterals", {}).values():
      if name in evidence.get("websiteKeys", ()):
        keys.append({"key": name, "location": evidence["keys"].get(name.replace("-", ""))})
  tests = evidence["tests"][step["scenario"]]
  pending = []
  if state != "resolved":
    pending.append("核实启动模块实际解析的依赖")
  if not keys or any(not k["location"] for k in keys):
    pending.append("核实生效配置、动态绑定及外部配置来源")
  if not calls:
    pending.append("跟踪业务入口和间接封装，确认场景调用")
  if any(row["kind"] == "emptyCatch" for row in markers):
    pending.append("核对同文件空 catch 是否吞掉业务异常")
  pending.append("检查实际调用的异常传播、补偿及日志脱敏")
  pending.append("运行相关隔离测试并核对验收项" if tests else "查找间接测试或补充失败路径测试")
  if any(not method["assertions"] for test in tests for method in test["methods"]):
    pending.append("部分测试方法未识别到断言，请核对自定义断言或补充业务结果校验")
  if step["scenario"] in evidence["limitedTests"] or any(test["truncated"] for test in tests):
    pending.append("测试线索已截断，请继续检查其他测试文件、方法和断言")
  review = {"dependency": state, "configuration": keys, "calls": calls,
            "exceptionMarkers": markers, "testCandidates": tests,
            "unreadableFiles": evidence["unreadable"], "pending": pending}
  if step["scenario"] in evidence["limitedTests"]:
    review["testFilesTruncated"] = True
  checks = []
  relevant = [entry["key"] for entry in keys]
  if artifact in ("wx-java-miniapp-multi-spring-boot-starter", MULTI_SOLON):
    relevant.append(TENANT_APP_ID["ma"])
  elif artifact in MP_SERVICES:
    relevant.append(TENANT_APP_ID["mp"])
  if (step["scenario"] == "pay-refund" and artifact == "wx-java-pay-spring-boot-starter"
      and evidence["configurationChecks"].get("wx.pay.refundnotifyurl", {}).get("code")
      in ("callbackPlaceholderMismatch", "callbackRouteMismatch", "placeholderMismatch")):
    relevant.append("wx.pay.refund-notify-url")
  for name in relevant:
    check = evidence["configurationChecks"].get(name.replace("-", ""))
    if check:
      advice = CONFIGURATION_ADVICE[check["code"]]
      if check["code"] == "invalidAgentId" and dependency.get("agentIdType"):
        advice = f"实际 Starter 元数据类型为 {dependency['agentIdType']}，核对应用 AgentId 的十进制数值范围"
      checks.append({"key": name, **check, "next": advice})
  if step["scenario"] == "pay-refund" and "sharedCallbackTarget" in evidence:
    checks.append({**evidence["sharedCallbackTarget"], "next": CONFIGURATION_ADVICE["sharedCallbackTarget"]})
  if step["scenario"] == "pay-jsapi" and "checkoutMismatch" in evidence and "wx.pay.app-id" in relevant:
    mismatch = evidence["checkoutMismatch"]
    advice = CONFIGURATION_ADVICE[mismatch["code"]]
    checks.append({**mismatch, "next": f"与同一文档的 {mismatch['relatedKey']} 不一致。{advice}"})
  if checks:
    review["configurationChecks"] = checks
    pending.append("按 configurationChecks 核实配置来源与属性绑定，修正后重跑启动测试")
  if dependency.get("unconfirmedKeys"):
    review["unconfirmedKeys"] = dependency["unconfirmedKeys"]
  if "httpClient" in dependency:
    review["httpClient"] = dependency["httpClient"]
    if review["httpClient"]["status"] != "classesFound":
      pending.append("核对单账号 Starter 的 HTTP 客户端配置及运行时类路径")
  scenario = step["scenario"]
  if scenario in RULES:
    review["business"] = business_review(scenario, evidence["business"].get(scenario, []),
                                         evidence["graph"], evidence["targets"][scenario])
    if step.get("template", {}).get("mpEncrypted"):
      locations = evidence.get("mpEncryption", {})
      review["business"]["mpEncryption"] = {key: locations.get(key) for key in MP_ENCRYPTION}
      for key, advice in MP_ENCRYPTION.items():
        if key not in locations:
          pending.append(f"未定位 {key}，{advice}")
    if scenario == "multi-account":
      sites = review["business"]["sites"]
      ignored = sum(bool(site.get("switchResultIgnored")) for site in sites)
      if ignored:
        review["mpSwitchIgnoredWarnings"] = ignored
        if review["business"]["anchor"] == "getWxMpService":
          pending.append("使用 getWxMpService 返回的服务，返回 null 时停止后续公众号操作")
        else:
          pending.append("检查 switchover 返回值，切换失败时停止后续公众号操作")
      missing = sum("cleanupInFinally" not in site["observed"] for site in sites)
      if missing:
        review["mpCleanupWarnings"] = missing
        pending.append("核对公众号切换所在的 try 是否在 finally 中清理线程选择或恢复外层账号")
    if scenario == "multi-tenant":
      sites = review["business"]["sites"]
      if review["business"]["anchor"] == "getSessionInfo":
        missing = sum("serviceMapLookup" not in site["observed"] for site in sites)
        if missing:
          review["tenantLookupWarnings"] = missing
          pending.append("未定位部分登录调用的租户映射，请追踪服务来源并确认未知租户不会使用默认账号")
      missing = sum("cleanupInFinally" not in site["observed"] for site in sites)
      if missing:
        review["tenantCleanupWarnings"] = missing
        pending.append("核对租户调用所在的 try 是否有对应的 finally 清理，嵌套调用需恢复外层账号")
    checks = review_injections(review["business"], evidence, pending)
    if checks:
      review["injectionChecks"] = checks
    traces = review["business"]["traces"]
    if traces.get("unresolved") or any("interface" in hop for path in traces["paths"] for hop in path["calls"]):
      pending.append("核对接口注入点、候选实现、@Bean 工厂方法和实际生效的装配条件")
    if any("injection" in site for site in review["business"]["sites"]):
      pending.append("按 injection 行号核对 SDK 注入点、限定条件及实际使用的微信账号")
    if not review["business"]["sites"]:
      other = evidence.get("otherPaymentChannels", {}).get(scenario, [])
      if other:
        review["otherPaymentChannels"] = {"expected": CHANNELS[scenario], "sites": [site for site, _ in other[:5]],
                                          "truncated": len(other) > 5}
        pending.append(f"未定位 {CHANNELS[scenario]} 下单，请按 otherPaymentChannels 核对已有渠道和调用入口")
      else:
        pending.append("未定位专项调用，请按 business.anchor 追踪封装或其他重载")
    if scenario in CHANNELS or scenario == "pay-refund":
      warnings = sum("callbackSourceMismatch" in site for site in review["business"]["sites"])
      if warnings:
        review["callbackSourceWarnings"] = warnings
        pending.append("按 business.sites 的 callbackSourceMismatch 核对请求覆盖的通知地址及配置来源")
    if scenario in CHANNELS:
      warnings = sum(site["paymentChannel"] == "unknown" for site in review["business"]["sites"])
      if warnings:
        review["paymentChannelWarnings"] = warnings
        pending.append(f"按 business.sites 的 paymentChannel 追踪动态参数，验证目标入口传入 {CHANNELS[scenario]}")
      if step.get("template", {}).get("profitSharing"):
        missing = sum(site["profitSharing"]["status"] != "literalTrue" for site in review["business"]["sites"])
        if missing:
          review["profitSharingWarnings"] = missing
          pending.append("按 business.sites 的 profitSharing 核对下单前的分账标记及服务端订单来源")
    if scenario in PAY_QUERIES:
      writes = review_query_writes(evidence, scenario, review["business"])
      if writes:
        review["queryWrites"] = writes
        pending.append("按 queryWrites 核对查询方法及其下游调用，确认只读入口和失败分支不会触发写入")
    if scenario == "pay-profit-sharing-query":
      warnings = sum(len(site.get("sharingQueryIssues", [])) for site in review["business"]["sites"])
      if warnings:
        review["sharingQueryWarnings"] = warnings
        pending.append("按 business.sites 的 sharingQueryIssues 核对 profitSharingQueryV3 参数顺序和响应归属")
    if scenario in LAUNCH_PREFIX:
      prefix = LAUNCH_PREFIX[scenario]
      warnings = sum(len(site.get(prefix + "Issues", [])) for site in review["business"]["sites"])
      if warnings:
        review[prefix + "Warnings"] = warnings
        pending.append(f"按 business.sites 的 {prefix}Issues 核对 {CHANNELS[scenario]} 调起字段与 getter，用 HTTP 测试确认响应")
    if scenario == "miniapp-phone":
      warnings = sum(site["phoneOpenId"] != "argument" for site in review["business"]["sites"])
      if warnings:
        review["phoneOpenIdWarnings"] = warnings
        pending.append("按 business.sites 的 phoneOpenId 核对 getPhoneNumber 第二个参数和当前应用的登录绑定")
    if scenario in MESSAGE_ID_SCENARIOS:
      locations = review["business"]["sites"]
      legacy = step["compatibility"].get("subscriptionSendReturn") == "void"
      unexpected = ("assigned", "returned") if legacy else ("standalone",)
      warnings = sum(site["messageIdUse"] in unexpected for site in locations)
      if warnings:
        review["messageIdUseWarnings"] = warnings
        if legacy:
          pending.append("按 business.sites 的 messageIdUse 核对旧版 send 调用，void 不能赋值或作为消息 ID 返回")
        else:
          pending.append("按 business.sites 的 messageIdUse 核对实际返回类型，若返回消息 ID 则关联事件保存，受理不等于送达")
    if scenario in NOTIFICATION_SCENARIOS:
      warnings = sum(site["notificationClaim"] != "before" for site in review["business"]["sites"])
      if warnings:
        review["notificationClaimWarnings"] = warnings
        pending.append("按 business.sites 的 notificationClaim 核实发送前是否原子领取事件，领取失败时不得发送")
    if scenario in AUTHORIZATION_METHODS:
      entry = AUTHORIZATION_METHODS[scenario]
      locations = evidence["authorizations"].get(scenario, [])
      review["business"]["authorization"] = {"method": entry, "sites": [site for site, _ in locations[:5]],
                                              "truncated": len(locations) > 5}
      if not locations:
        pending.append(f"未定位 {entry}，请核对授权入口、应用身份、回调地址及 state 的保存路径")
      warnings = sum(site["oauthState"] != "before" or site.get("oauthStateStandalone", False)
                     for site in review["business"]["sites"])
      if warnings:
        review["oauthStateWarnings"] = warnings
        pending.append("按 business.sites 的 oauthState 核对兑换前是否一次性消费 state，失败时应停止兑换")
    pending.append("核对 business.checks 中的业务约束与回归用例，字段出现不代表已校验")
  return review
