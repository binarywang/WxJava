"""Read the reviewed Spring MVC source templates without executing project code."""
from pathlib import Path
import re

# Only known templates can be read. A project must provide its own application components.
TEMPLATES = {
  "miniapp-login": ("miniapp", "MiniappLogin", "用现有账号绑定和会话服务实现 Sessions.issue，按应用隔离用户"),
  "miniapp-phone": ("miniapp", "MiniappPhone", "用服务端绑定查 OpenID，实现 Phones 并在事务内检查号码冲突"),
  "mp-oauth": ("mp", "MpOauth", "实现浏览器会话与一次性 state 存储，绑定公众号身份后更新业务会话"),
  "mp-message": ("mp", "MpMessage", "用现有公众号消息路由实现 Inbox，核对原始 ID 并按消息 ID 去重"),
  "cp-message": ("cp", "CpMessage", "从已授权通知事件取得单个成员和正文，实现 Deliveries 去重并记录不可达状态"),
  "pay-jsapi": ("pay", "PayJsapi", "实现 Orders.claim，核对登录用户、待支付订单、支付账号和 OpenID，再锁定下单请求"),
  "pay-notify": ("pay", "PayNotify", "用订单仓储实现 Ledger，在事务内校验并幂等入账，提交后才能应答"),
  "pay-refund": ("pay", "PayRefund", "用退款仓储实现 Refunds，校验权限并锁定已审批额度，按原退款单号查询和幂等确认"),
  "pay-refund-query": ("pay", "PayRefundQuery", "用 Records 按用户和商户查已授权退款，只返回核对后的状态"),
  "pay-refund-notify": ("pay", "PayRefundNotify", "用 Inbox 幂等保存已核实的退款事件，提交成功后应答，异步与主动查单共用状态转换"),
}
PARTS = ("controller", "service", "test", "config")


def available(root, scenario):
  if scenario not in TEMPLATES:
    return False
  folder = root / "docs/ai/templates" / scenario
  stem = TEMPLATES[scenario][1]
  sources = [folder / (stem + part.capitalize() + ".java") for part in ("controller", "service", "test")]
  return all(source.is_file() and not source.is_symlink() for source in sources)


def suggestion(scenario, dependency, strategy):
  module, _, integration = TEMPLATES[scenario]
  starter = f"wx-java-{module}-spring-boot-starter"
  ready = (dependency["artifact"] == starter and dependency.get("resolvedVersion")
           and "configurationExample" in dependency and not dependency.get("unconfirmedKeys")
           and strategy in ("sameVersion", "compiledFallback"))
  artifact = dependency["artifact"] or ""
  if ready:
    action = "确认使用 Spring MVC，按实际依赖预检 main 和 all，再合并模板"
  elif dependency.get("includedDeclarations"):
    action = "先确认附加模块如何提供服务实例，核实启动模块实际装配后再选取业务逻辑和测试"
  elif "-multi-" in artifact:
    action = "保留多账号映射，由服务端按可信账号选择对应服务，避免套用单账号配置或直接注入默认服务"
  elif artifact.endswith("-solon-plugin"):
    action = "保留 Solon 插件和路由，选用服务层逻辑，按项目测试框架改写 MockMvc 用例"
  elif artifact.startswith("weixin-java-") and dependency.get("action") == "reuse":
    action = "复用原生 SDK 的初始化和服务实例，按现有框架迁移业务校验和测试，不额外引入单账号 Starter"
  else:
    action = "先核对框架、单账号 Starter、配置及指南预检结果，按已有装配方式选择可复用部分"
  return {"status": "candidate" if ready else "review", "starter": starter, "integration": integration,
          "path": "templates/" + scenario, "next": action}


def template(root, scenario, part="all"):
  if scenario not in TEMPLATES:
    raise ValueError("可用模板为 " + ", ".join(TEMPLATES))
  if part != "all" and part not in PARTS:
    raise ValueError("模板部分应为 all、controller、service、test 或 config")
  module, stem, integration = TEMPLATES[scenario]
  docs = root / "docs/ai"
  files = []
  for role in PARTS:
    if part not in (role, "all"):
      continue
    if role == "config":
      source = (docs / "configuration.md").read_text(encoding="utf-8")
      section = source.split("## " + module + "\n", 1)[-1].split("\n## ", 1)[0]
      match = re.search(r"^```yaml\n(wx:\n  " + module + r":\n.*?)^```$", section, re.M | re.S)
      if not match:
        raise ValueError("缺少对应 Starter 配置，请检查文档版本")
      content = match[1]
      path = "src/main/resources/application-wxjava.yaml"
    else:
      name = stem + role.capitalize() + ".java"
      source = docs / "templates" / scenario / name
      if not source.is_file() or source.is_symlink():
        raise ValueError("此版本未提供对应模板，请使用该版本场景指南并执行预检")
      content = source.read_text(encoding="utf-8")
      scope = "test" if role == "test" else "main"
      path = f"src/{scope}/java/example/wxjava/{name}"
    files.append({"role": role, "path": path, "content": content})
  return {"scenario": scenario, "starter": f"wx-java-{module}-spring-boot-starter",
          "framework": "Spring MVC", "integration": integration, "files": files}


def compose(root, scenarios, part="all"):
  """Build the whole selection before any write, with one configuration per shared product."""
  if not scenarios or len(scenarios) != len(set(scenarios)):
    raise ValueError("请指定不重复的模板场景")
  if len(scenarios) == 1:
    return template(root, scenarios[0], part)
  files, starters, settings, integration = {}, [], {}, {}
  for scenario in scenarios:
    item = template(root, scenario, part)
    integration[scenario] = item["integration"]
    if item["starter"] not in starters:
      starters.append(item["starter"])
    for row in item["files"]:
      if row["role"] == "config":
        module = TEMPLATES[scenario][0]
        if settings.setdefault(module, row["content"]) != row["content"]:
          raise ValueError("同一产品包含不同的模板配置，请分别核对")
      elif row["path"] in files:
        raise ValueError("模板源码路径冲突，请分别导出")
      else:
        files[row["path"]] = row
  if settings:
    path = "src/main/resources/application-wxjava.yaml"
    content = "wx:\n" + "".join(value.removeprefix("wx:\n") for value in settings.values())
    files[path] = {"role": "config", "path": path, "content": content}
  return {"scenarios": scenarios, "starters": starters, "framework": "Spring MVC",
          "integration": integration, "files": list(files.values())}


def export_template(result, destination):
  """Write only a new staging directory. Never merge into an existing application."""
  folder = Path(destination).expanduser()
  folder.mkdir(parents=True, exist_ok=False)
  paths = []
  for row in result["files"]:
    path = folder / row["path"]
    path.parent.mkdir(parents=True, exist_ok=True)
    with path.open("x", encoding="utf-8") as stream:
      stream.write(row["content"])
    paths.append(row["path"])
  return {**{key: value for key, value in result.items() if key != "files"}, "paths": paths}
