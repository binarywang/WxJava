"""Render a compact checklist from known guides, coordinates and review counts."""
from collections import Counter
import re

if __package__:
  from .doctor import configuration_keys
else:
  from doctor import configuration_keys


PREFLIGHT = {"compiled": "指南示例编译通过", "blocked": "编译预检受阻", "failed": "指南示例编译失败",
             "unchecked": "尚未预检"}
ACTIONS = {"reuse": "核对并复用", "consider": "待确认是否引入", "review": "先确认装配方式"}


def version(value):
  return value if value and re.fullmatch(r"[\w.+-]{1,64}", value) else "待确认"


def configuration(dependency):
  entries = [key for key, _ in configuration_keys(dependency.get("configurationExample", "").splitlines())]
  leaves = [key for key in entries if not any(child.startswith(key + ".") for child in entries)]
  keys = [re.sub(r"^wx\.ma\.apps\.[^.]+\.", "wx.ma.apps.{account}.", key)
          for key in leaves + dependency.get("unconfirmedKeys", [])]
  return list(dict.fromkeys(keys))


def handoff(result):
  """Keep routing questions and out-of-scope decisions intact."""
  if "steps" not in result:
    return result
  lines = ["# WxJava 接入核对单", "", "## 依赖与配置", "",
           f"指南索引版本为 {version(result['indexVersion'])}。配置仅列键名，按实际环境核对生效值。", ""]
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
    if "review" in step:
      review = step["review"]
      methods = [m for test in review["testCandidates"] for m in test["methods"]]
      status = Counter(m["execution"]["status"] for m in methods)
      lines.append(f"- 静态定位 {len(review['calls'])} 个调用文件、{len(methods)} 个测试方法。"
                   f"方法报告通过 {status['passed']} 个，失败或不稳定 {status['failed'] + status['flaky']} 个。"
                   "仍需执行实际项目测试。")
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
