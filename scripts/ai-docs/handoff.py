"""Render a compact checklist from known guides, coordinates and review counts."""
from collections import Counter
import re

if __package__:
  from .business import LAUNCH_PREFIX
  from .reuse import CHANNELS
  from .doctor import configuration_keys, guide_placeholders
else:
  from business import LAUNCH_PREFIX
  from reuse import CHANNELS
  from doctor import configuration_keys, guide_placeholders


PREFLIGHT = {"compiled": "指南示例编译通过", "blocked": "编译预检受阻", "failed": "指南示例编译失败",
             "unchecked": "尚未预检"}
ACTIONS = {"reuse": "核对并复用", "consider": "待确认是否引入", "review": "先确认装配方式"}


def version(value):
  return value if value and re.fullmatch(r"[\w.+-]{1,64}", value) else "待确认"


def display_key(key):
  return re.sub(r"^wx\.ma\.apps\.[^.]+\.", "wx.ma.apps.{account}.", key)


def configuration(dependency):
  entries = [key for key, _ in configuration_keys(dependency.get("configurationExample", "").splitlines())]
  leaves = [key for key in entries if not any(child.startswith(key + ".") for child in entries)]
  keys = [display_key(key) for key in leaves + dependency.get("unconfirmedKeys", [])]
  return list(dict.fromkeys(keys))


def environment_table(dependencies):
  """Read only the selected guide's simple WX placeholders, never project or process values."""
  rows = []
  for dependency in dependencies:
    for key, name, optional in guide_placeholders(dependency.get("configurationExample", "")):
      usage = "可省略" if optional else "需提供"
      rows.append(f"| `{display_key(key)}` | `{name}` | {usage} |")
  lines = ["", "## 示例环境变量", ""]
  if not rows:
    return lines + ["未找到可列出的 Starter 示例占位符，请按项目实际装配方式核对配置来源。"]
  lines.extend(["以下名称来自所选指南。沿用项目已有变量和配置来源，勿在清单中填写真实值。", "",
                "| 配置键 | 示例变量 | 使用示例时 |", "|---|---|---|", *rows])
  if any("{account}" in row for row in rows):
    lines.extend(["", "按实际账号替换 `{account}`，为每个账号分配独立变量。"])
  return lines


def handoff(result, *, env_checklist=False):
  """Keep routing questions and out-of-scope decisions intact."""
  if "steps" not in result:
    return result
  scope = "配置仅列键名和示例变量名" if env_checklist else "配置仅列键名"
  lines = ["# WxJava 接入核对单", "", "## 依赖与配置", "",
           f"指南索引版本为 {version(result['indexVersion'])}。{scope}，按实际环境核对生效值。", ""]
  declared = result["project"].get("dependencies", [])
  for item in result["dependencies"]:
    artifact = item["artifact"]
    if artifact:
      selected = {row["version"] for row in declared if row["artifact"] == artifact and row.get("version")}
      evidence = "待确认版本"
      if item.get("resolvedVersion"):
        evidence = "实际解析 " + version(item["resolvedVersion"])
      elif len(selected) == 1:
        evidence = "项目声明 " + version(selected.pop())
      lines.append(f"- {ACTIONS[item['action']]} " + "`com.github.binarywang:" + artifact + "`" + f"（{evidence}）")
    else:
      lines.append(f"- {item['module']} 需要确认装配方式")
      declarations = dict.fromkeys((d["artifact"], version(d["version"])) for d in item.get("includedDeclarations", []))
      for name, declared_version in declarations:
        lines.append(f"  - 附加模块声明 `com.github.binarywang:{name}`（{declared_version}），待核实启动模块实际依赖")
    keys = configuration(item)
    if keys:
      lines.append("  - 核对 " + "、".join("`" + key + "`" for key in keys))
    if item.get("configurationReview"):
      lines.append("  - " + item["configurationReview"])
  cp = result.get("classpath") or {}
  if cp.get("testFrameworks") and any(step.get("template") for step in result["steps"]):
    if len(cp["testFrameworks"]) == 1 and not cp["missingJars"]:
      framework = cp["testFrameworks"][0]
      lines.append(f"- 测试依赖识别到 {framework}，完整模板的预检和导出可同时使用 `--test-framework auto`。")
    else:
      lines.append("- 请核对测试依赖，预检和导出时明确选择 `--test-framework junit5` 或 `--test-framework testng`。")
  if env_checklist:
    lines.extend(environment_table(result["dependencies"]))
  lines.extend(["", "## 分场景接入与验收", ""])
  for step in result["steps"]:
    lines.extend([f"### {step['title']}（{step['scenario']}）", "", "- 前提为" + step["requires"]])
    if step.get("template"):
      template = step["template"]
      if template["status"] == "candidate":
        lines.append("- 可选 Spring MVC 模板。" + template["next"] + "。" + template["integration"])
      else:
        lines.append("- 模板待核对。" + template["next"])
    lines.append("- " + PREFLIGHT[step["preflight"]["status"]] + "。" + step["compatibility"]["next"])
    retry = step["compatibility"].get("adaptation")
    if retry and retry["status"] == "compiled":
      lines.append("- 适配示例已编译，见方案中的 compatibility.adaptation.examples。合并前仍须验证业务校验和异常路径。")
    elif retry:
      lines.append("- 适配示例未通过编译预检，需在项目中核查依赖和调用方式。")
    if "review" in step:
      review = step["review"]
      other = review.get("otherPaymentChannels")
      if other:
        channels = "、".join(sorted({site["channel"] for site in other["sites"]}))
        lines.append(f"- 未定位 `{other['expected']}` 下单，已发现其他渠道（{channels}）。"
                     "核对入口及返回值，保留仍在使用的渠道，单独验证目标渠道。")
      for check in review.get("configurationChecks", []):
        lines.append(f"- `{check['key']}` {check['next']}。")
      if review.get("paymentChannelWarnings"):
        lines.append(f"- {review['paymentChannelWarnings']} 处下单渠道无法静态确认。"
                     "分别模拟各入口，捕获 createOrderV3 首参并断言渠道和返回值。")
      prefix = LAUNCH_PREFIX.get(step["scenario"])
      if prefix and review.get(prefix + "Warnings"):
        fields = set()
        for site in review["business"]["sites"]:
          for issue in site.get(prefix + "Issues", []):
            if issue.get("code") == "extra":
              fields.add(f"核实并移除多余的 `{issue['field']}`")
            else:
              action = "补上" if issue.get("code") == "missing" else "核对"
              fields.add(f"{action} `{issue['field']}` 对应的 `{issue['getter']}()`")
        lines.append(f"- {CHANNELS[step['scenario']]} 调起字段映射需确认，" + "，".join(sorted(fields))
                     + "。用 HTTP 测试确认键名与字符串值。")
      if review.get("phoneOpenIdWarnings"):
        lines.append(f"- {review['phoneOpenIdWarnings']} 处 `getPhoneNumber` 调用缺少或无法确认 OpenID 参数。"
                     "核对 SDK 版本和实际实现，传入当前用户在该小程序绑定的非空 OpenID。")
      authorization = review.get("business", {}).get("authorization")
      if authorization and not authorization["sites"]:
        lines.append(f"- 未定位 `{authorization['method']}`。请核对授权入口和回调是否使用同一应用，"
                     "检查授权范围和一次性状态的保存路径。")
      if review.get("oauthStateWarnings"):
        lines.append(f"- {review['oauthStateWarnings']} 处授权码兑换前未确认一次性消费 `state`。"
                     "核对原浏览器会话和应用，模拟过期、跨会话与重复回调，确认均不请求微信。")
      if "starterTest" in review:
        startup = review["starterTest"]["execution"]["status"]
        lines.append(f"- 独立工程 WxJavaStarterTest 报告为 `{startup}`。需在业务应用中另行验证实际装配。")
      methods = [m for test in review["testCandidates"] for m in test["methods"]]
      status = Counter(m["execution"]["status"] for m in methods)
      lines.append(f"- 静态定位 {len(review['calls'])} 个调用文件、{len(methods)} 个测试方法。"
                   f"方法报告通过 {status['passed']} 个，失败或不稳定 {status['failed'] + status['flaky']} 个。"
                   "仍需执行实际项目测试。")
      if status["stale"]:
        lines.append(f"- {status['stale']} 个方法的测试报告已过期，按当前依赖、配置和源码重新运行后再验收。")
    acceptance = re.sub(r"\[([^\]]+)\]\([^)]+\)", r"\1", step["acceptance"])
    lines.extend(["- 待联调与回归，" + " ".join(acceptance.split()), ""])
  if result.get("incremental"):
    delta = result["incremental"]
    lines.extend([f"增量检查发现 {len(delta['regressions'])} 项退步、{len(delta['improvements'])} 项改善，"
                  f"仍有 {len(delta['remaining'])} 项需核对。详见完整审查结果。", ""])
  if result["notes"]:
    lines.extend(["## 待确认事项", ""])
    lines.extend("- " + note for note in dict.fromkeys(result["notes"]))
    lines.append("")
  lines.extend(["## 上线与回退", "",
                "1. 复核生效的账号、权限、配置来源和密钥挂载，确认真实凭据及用户数据不会写入日志。",
                "2. 取得授权后在测试环境联调。按场景核对请求、业务结果和失败重试，记录实际测试结果。",
                "3. 小范围启用并观察错误和重复处理。保留上一版依赖及配置，异常时暂停新入口并按原版本回退。"])
  if any(step["scenario"].startswith("pay-") for step in result["steps"]):
    lines.append("4. 支付回退期间保持通知和对账可用。核对在途订单与退款，先查原单再决定是否重试。")
  return {"topic": result["topic"], "status": result["status"], "markdown": "\n".join(lines) + "\n"}
