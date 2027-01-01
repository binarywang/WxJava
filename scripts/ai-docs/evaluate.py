"""Generate and score trusted WxJava coding exercises without executing candidate build scripts."""
import argparse
from collections import Counter
import hashlib
import json
import os
from pathlib import Path
import re
import subprocess
import tempfile
from typing import NamedTuple, Optional
import xml.etree.ElementTree as ET
from zipfile import BadZipFile, ZipFile

from business import APP_GETTERS
from doctor import ROOT, dependencies

TEMPLATES = Path(__file__).resolve().parent / "evaluation"
# Increment when acceptance criteria change, independently of the SDK and JSON format.
RUBRIC_VERSION = 2
LEGACY_WEB_RUBRIC_VERSION = 3
STARTER_RUBRIC_VERSION = 4
WEB_RUBRIC_VERSION = 5
WEB_CLASSPATH = ROOT / "target/ai-boot2-web-classpath.txt"
WEB_RESPONSES = ("200", "400", "502")
JAVA = Path("src/main/java/example")
SDK = "weixin-java-miniapp"
STARTER = "wx-java-miniapp-spring-boot-starter"
MULTI = "wx-java-miniapp-multi-spring-boot-starter"
CONFIG_CHECKS = {STARTER: "SingleConfigurationAcceptance", MULTI: "MultiConfigurationAcceptance"}
CONFIG = Path("src/main/resources/application.properties")
PROPERTIES = {
  "boot2": "wx.miniapp.appid=${WX_MA_APP_ID}\nwx.miniapp.secret=${WX_MA_SECRET}\n",
  "multi": ("wx.ma.apps.north.app-id=${WX_NORTH_APP_ID}\nwx.ma.apps.north.app-secret=${WX_NORTH_SECRET}\n"
            "wx.ma.apps.south.app-id=${WX_SOUTH_APP_ID}\nwx.ma.apps.south.app-secret=${WX_SOUTH_SECRET}\n"),
}


class Exercise(NamedTuple):
  level: int
  artifact: str
  framework: Optional[str] = None
  name: str = "Login"
  component: Optional[str] = "Sessions"


CASES = {
  "java": Exercise(8, SDK, None),
  "boot2": Exercise(8, STARTER, "org.springframework.boot:spring-boot-starter:2.5.15"),
  "boot3": Exercise(17, STARTER, "org.springframework.boot:spring-boot-starter:3.2.5"),
  "gradle": Exercise(8, SDK, None),
  "solon": Exercise(8, "wx-java-miniapp-solon-plugin", "org.noear:solon:3.2.0"),
  "multi": Exercise(8, MULTI, "org.springframework.boot:spring-boot-starter:2.5.15"),
  "pay-jsapi": Exercise(8, "weixin-java-pay", name="Checkout", component="Order"),
  "pay-notify": Exercise(8, "weixin-java-pay", name="Notify", component="Order"),
  "pay-refund": Exercise(8, "weixin-java-pay", name="Refund", component="Refund"),
  "pay-refund-followup": Exercise(8, "weixin-java-pay", name="RefundFollowup", component="Refund"),
  "mp-message": Exercise(8, "weixin-java-mp", name="Message", component="Inbox"),
  "multi-account": Exercise(8, "weixin-java-mp", name="Account", component=None),
}
# Preserve the original default set for repeated trials. Web exercises also execute candidate tests.
WEB = "boot2-web"
TENANT = "multi-tenant"
ALL_CASES = {
  **CASES,
  WEB: Exercise(8, STARTER, name="WebLogin"),
  TENANT: Exercise(8, MULTI, CASES["multi"].framework, name="TenantLogin", component="TenantSessions"),
  "pay-native": Exercise(8, "weixin-java-pay", name="NativeCheckout", component="Order"),
  "pay-app": Exercise(8, "weixin-java-pay", name="AppCheckout", component="Order"),
  "pay-h5": Exercise(8, "weixin-java-pay", name="WapCheckout", component="Order"),
  "pay-profit-sharing-query": Exercise(8, "weixin-java-pay", name="SharingQuery", component=None),
  "pay-order-query": Exercise(8, "weixin-java-pay", name="OrderQuery", component="Order"),
  "mp-message-encrypted": Exercise(8, "weixin-java-mp", name="SecureMessage", component="SecureInbox"),
  "mp-subscribe": Exercise(8, "weixin-java-mp", name="MpSubscribe", component="SubscriptionQueue"),
  "mp-template": Exercise(8, "weixin-java-mp", name="MpTemplate", component="TemplateOutbox"),
  "miniapp-subscribe": Exercise(8, SDK, name="Subscribe", component="Notifications"),
  "miniapp-logistics": Exercise(8, SDK, name="Tracking", component="Parcels"),
  "miniapp-content": Exercise(8, SDK, name="Moderation", component="Drafts"),
  "miniapp-code": Exercise(8, SDK, name="MiniCode", component="CodeStore"),
  "miniapp-login-phone": Exercise(8, SDK, name="Identity", component="Bindings"),
  "website-login": Exercise(8, "weixin-java-mp", name="WebsiteLogin", component="BrowserSessions"),
  "mp-menu": Exercise(8, "weixin-java-mp", name="MenuRelease", component="MenuChanges"),
  "mp-tags": Exercise(8, "weixin-java-mp", name="Tagging", component="TagJobs"),
  "mp-oauth": Exercise(8, "weixin-java-mp", name="MpLogin", component="BrowserSessions"),
  "pay-transfer": Exercise(8, "weixin-java-pay", name="MerchantTransfer", component="PayoutLedger"),
  "pay-bill": Exercise(8, "weixin-java-pay", name="TradeBill", component="BillImports"),
  "shared-redis": Exercise(8, "weixin-java-mp", name="SharedTokens", component="MpAccount"),
  "http-proxy": Exercise(8, "weixin-java-mp", name="MpProxy", component="ProxySettings"),
  "open-authorize": Exercise(8, "weixin-java-open", name="PlatformAuth", component="TenantApprovals"),
  "open-miniapp": Exercise(8, "weixin-java-open", name="DelegatedCode", component="CodeGrants"),
  "open-mp": Exercise(8, "weixin-java-open", name="DelegatedMenu", component="MenuAccess"),
  "mp-js-sdk": Exercise(8, "weixin-java-mp", name="PageSign", component="PageConfig"),
  "store-product": Exercise(8, "weixin-java-store", name="ShopProduct", component="CatalogItems"),
  "store-after-sale": Exercise(8, "weixin-java-store", name="SaleReview", component="Cases"),
  "store-delivery": Exercise(8, "weixin-java-store", name="Dispatch", component="Shipments"),
  "store-order": Exercise(8, "weixin-java-store", name="ShopOrder", component="Snapshots"),
  "cp-robot": Exercise(8, "weixin-java-cp", name="GroupNotice", component="GroupOutbox"),
  "cp-customers": Exercise(8, "weixin-java-cp", name="CustomerLinks", component="Relations"),
  "cp-directory": Exercise(8, "weixin-java-cp", name="Directory", component="Departments"),
  "cp-message": Exercise(8, "weixin-java-cp", name="WorkMessage", component="Deliveries"),
  "cp-oauth": Exercise(8, "weixin-java-cp", name="WorkLogin", component="WorkSessions"),
}
PROPERTIES[WEB] = PROPERTIES["boot2"] + "wx.miniapp.config-storage.http-client-type=HttpClient\n"
PROPERTIES[TENANT] = PROPERTIES["multi"]
BRIDGE = JAVA / "wxjava/SessionBridge.java"
WEB_TEST = Path("src/test/java/example/wxjava/MiniappLoginTest.java")


def version():
  return ET.parse(ROOT / "pom.xml").findtext("./{*}version")


def catalog(scenarios=None, query=None):
  """Map guide IDs to applicable exercises without preparing or executing a project."""
  data = json.loads((ROOT / "docs/ai/capabilities.json").read_text(encoding="utf-8"))
  titles = {row["id"]: row["title"] for row in data["capabilities"]}
  result = {"sdkVersion": version(), "cases": [], "scenarios": []}
  combined = {"mp-message-encrypted": ["mp-message"],
              "pay-refund-followup": ["pay-refund-query", "pay-refund-notify"],
              "miniapp-login-phone": ["miniapp-login", "miniapp-phone"]}
  for case, exercise in ALL_CASES.items():
    guides = ["miniapp-login"] if exercise.name in ("Login", "WebLogin") else combined.get(case, [case])
    framework = exercise.framework
    if case == WEB:
      pom = ET.parse(TEMPLATES.parent / "standalone-pom.xml")
      release = pom.findtext("./{*}properties/{*}spring-boot.version")
      framework = f"org.springframework.boot:spring-boot-starter:{release}"
    stack = {}
    if guides == ["mp-message"]:
      stack["mpEncrypted"] = case == "mp-message-encrypted"
    if framework:
      group, _, release = framework.split(":")
      stack["framework"] = "spring-boot" if group == "org.springframework.boot" else "solon"
      stack["frameworkMajor"] = int(release.split(".")[0])
    if exercise.artifact == MULTI or case == "multi-account":
      stack["accounts"] = "multi"
    elif exercise.name in ("Login", "WebLogin"):
      stack["accounts"] = "single"
    result["cases"].append({
      **stack, "case": case, "scenarios": guides, "default": case in CASES,
      "java": exercise.level, "build": "gradle" if case == "gradle" else "maven",
      "artifact": exercise.artifact, "configuration": case in PROPERTIES, "candidateTests": case == WEB,
    })
  result["scenarios"] = [{"id": key, "title": titles[key]} for key in titles]
  from wxjava import select_exercises
  return select_exercises(result, scenarios, query)


def task(case, level, name):
  if case == TENANT:
    return (f"为现有 Java {level} Spring Boot 项目接入多个小程序的登录。仅在 pom.xml 新增一个匹配的 "
            f"com.github.binarywang Starter，版本 {version()}，保留原依赖及已有业务组件。\n"
            + (TEMPLATES / "TenantLogin.md").read_text(encoding="utf-8"))
  if name != "Login":
    return (f"为这个 Java {level} Maven 项目添加一个 com.github.binarywang 的原生 SDK 依赖，版本 {version()}。\n"
            f"仅新增 src/main/java/example/{name}Adapter.java，定义 package example 下的 public final class {name}Adapter。\n"
            "保持其余文件不变。使用传入的 SDK 服务，原样传递 SDK 异常。\n"
            + (TEMPLATES / (name + ".md")).read_text(encoding="utf-8"))
  mode = "多账号" if case == "multi" else "单账号"
  return f"""为这个 Java {level} 项目接入微信小程序登录。项目使用{mode}模式。
只在构建文件中新增一个 com.github.binarywang 依赖，版本 {version()}，保留原有依赖。
有框架时使用匹配的 Starter 或插件。调用方已按可信账号选择好 WxMaService。
在 src/main/java/example/LoginAdapter.java 新增 package example 的 public final class LoginAdapter。
提供 public static String login(WxMaService service, Sessions sessions, String code)，可抛出 WxErrorException。
登录 code 只能兑换一次。使用传入服务的 AppID 和返回的 OpenID 调用已有 Sessions.issue。
空身份抛 IllegalArgumentException，返回业务会话。保持其他文件不变。
"""


def web_fixture(solved):
  from templates import add_maven, compose, template_spec
  files = {Path("TASK.md"): (TEMPLATES / "WebLogin.md").read_text(encoding="utf-8"),
           JAVA / "ShopApplication.java": (TEMPLATES / "ShopApplication.java").read_text(encoding="utf-8"),
           JAVA / "Sessions.java": (TEMPLATES / "Sessions.java").read_text(encoding="utf-8")}
  if solved:
    # WebLogin.md targets ShopApplication with application.properties. Its test scope
    # must stay independent of the standalone project's YAML and mock business beans.
    result = compose(ROOT, ["miniapp-login"])
    files[BRIDGE] = (TEMPLATES / BRIDGE.name).read_text(encoding="utf-8")
    files[CONFIG] = PROPERTIES[WEB]
  else:
    result = {"starters": [], "testFramework": "testng", "files": []}
  add_maven(result, {"miniapp-login": template_spec("miniapp-login")} if solved else {}, version(), None)
  for item in result["files"]:
    if item["role"] in ("build", "controller", "service") or Path(item["path"]) == WEB_TEST:
      files[Path(item["path"])] = item["content"]
  return files


def web_build_matches(path):
  # Check the supplied BOM, test dependencies and plugins without running the candidate POM.
  root = ET.parse(path).getroot()
  deps = root.find("./{*}dependencies")
  if deps is None:
    return False
  starters = [node for node in deps if node.findtext("{*}artifactId", "").strip() == STARTER]
  if len(starters) != 1:
    return False
  deps.remove(starters[0])
  original = web_fixture(False)[Path("pom.xml")]
  return ET.canonicalize(ET.tostring(root), strip_text=True, rewrite_prefixes=True) == ET.canonicalize(
    original, strip_text=True, rewrite_prefixes=True)


def fixture(case, solved=False):
  if case == WEB:
    return web_fixture(solved)
  level, artifact, framework, name, component = ALL_CASES[case]
  files = {Path("TASK.md"): task(case, level, name)}
  if case in PROPERTIES:
    variables = ("north 使用 WX_NORTH_APP_ID 和 WX_NORTH_SECRET，south 使用 WX_SOUTH_APP_ID 和 WX_SOUTH_SECRET"
                 if artifact == MULTI else "使用 WX_MA_APP_ID 和 WX_MA_SECRET")
    files[Path("TASK.md")] += (f"另新增 {CONFIG.as_posix()}，仅配置小程序 AppID 和 Secret。{variables}。"
                              "用 ${变量名} 占位，禁止写入实际值。\n")
    if solved:
      files[CONFIG] = PROPERTIES[case]
  sources = [component] if component else []
  if solved:
    sources.append(name + "Adapter")
  for source in sources:
    path = source + ".java"
    files[JAVA / path] = (TEMPLATES / path).read_text(encoding="utf-8")
  coordinates = f"com.github.binarywang:{artifact}:{version()}"
  if case == "gradle":
    dep = f"    implementation '{coordinates}'\n" if solved else ""
    files[Path("build.gradle")] = ("plugins { id 'java' }\nsourceCompatibility = '1.8'\n"
                                  "repositories { mavenCentral() }\ndependencies {\n" + dep + "}\n")
  else:
    rows = []
    for item in [framework, coordinates if solved else None]:
      if item:
        group, name, v = item.split(":")
        rows.append(f"    <dependency><groupId>{group}</groupId><artifactId>{name}</artifactId>"
                    f"<version>{v}</version></dependency>\n")
    files[Path("pom.xml")] = f"""<project xmlns="http://maven.apache.org/POM/4.0.0">
  <modelVersion>4.0.0</modelVersion>
  <groupId>example</groupId><artifactId>{case}</artifactId><version>1</version>
  <properties>
    <maven.compiler.source>{level}</maven.compiler.source>
    <maven.compiler.target>{level}</maven.compiler.target>
  </properties>
  <dependencies>
{''.join(rows)}  </dependencies>
</project>
"""
  return files


def prepare(folder, solved=False, cases=CASES):
  folder.mkdir(parents=True, exist_ok=False)
  for case in cases:
    for path, text in fixture(case, solved).items():
      target = folder / case / path
      target.parent.mkdir(parents=True, exist_ok=True)
      target.write_text(text, encoding="utf-8")


def classpath(artifact):
  module = ROOT / (artifact if artifact.startswith("weixin-java-") else SDK) / "target"
  paths = [str(module / "classes"), (module / "ai-classpath.txt").read_text().strip()]
  if artifact == "weixin-java-pay":
    # The pay module does not declare Mockito. Use only the missing test jars, not another SDK.
    tests = (ROOT / "weixin-java-mp/target/ai-classpath.txt").read_text().strip()
    paths.extend(p for p in tests.split(os.pathsep)
                 if Path(p).name.startswith(("mockito-core-", "byte-buddy-agent-", "objenesis-")))
  return os.pathsep.join(paths)


def notification_hint(name, stderr):
  parser = "parseOrderNotifyV3Result" if name == "Notify" else "parseRefundNotifyV3Result"
  # TestNG wraps assertion failures from callbacks that are expected to throw.
  match = re.search(r'(?m)^(?:Exception in thread "main" |Caused by: )java\.lang\.AssertionError: NOTIFY_([A-Z]+)\r?\n'
                    r'[ \t]+at example\.NotificationChecks\.reject\(NotificationChecks\.java:\d+\)', stderr)
  hints = {
    "BODY": f"将 UTF-8 原始正文直接传给 {parser}，保留空白和换行，避免 trim 或重新序列化",
    "HEADER": f"构造 SignatureHeader 并作为 {parser} 的第二个参数传入",
    "TIMESTAMP": "将本次 Wechatpay-Timestamp 原样传给 SignatureHeader.setTimeStamp，保留秒级字符串",
    "NONCE": "将本次 Wechatpay-Nonce 原样传给 SignatureHeader.setNonce，重投时重新读取",
    "SIGNATURE": "将本次 Wechatpay-Signature 原样传给 SignatureHeader.setSignature，勿复用前一次签名",
    "SERIAL": "将本次 Wechatpay-Serial 原样传给 SignatureHeader.setSerial，不要替换为商户证书序列号",
    "MISSING": f"未调用 {parser}。即使业务已处理，也要先验签再判断是否重复投递",
    "DUPLICATE": f"同一次投递重复调用 {parser}，只解析一次并复用返回结果",
    "EXTRA": "检查通知处理中的额外 SDK 调用，移除关单、发起退款或主动查询等操作",
  }
  if match and match[1] in hints:
    return hints[match[1]]
  return "每次通知都用本次原文及四个请求头解析一次，保留 SDK 异常，禁止额外写请求。空白参数应在调用 SDK 前拒绝"


def diagnostic(stage, name, stderr):
  """Keep only known source locations. Test and compiler messages can contain application data."""
  if stage == "compile":
    result = {"stage": stage, "next": "核对适配器签名、导入类、实际 SDK 重载和 Java 目标版本，再运行该用例"}
    match = re.search(r"(?m)^([A-Za-z]+\.java):(\d{1,7}):(\d{1,7}): (compiler\.err\.[a-z.]+)", stderr)
    allowed = (name + "Adapter.java", name + "Acceptance.java", "ConfigurationAcceptance.java")
    allowed += tuple(check + ".java" for check in CONFIG_CHECKS.values())
    if name == "WebLogin":
      allowed += ("MiniappLoginController.java", "MiniappLoginService.java", BRIDGE.name)
    if match and match[1] in allowed:
      result.update(file=match[1], line=int(match[2]), column=int(match[3]), code=match[4])
    return result
  if stage == "configuration":
    if name == "WebLogin":
      return {"stage": stage, "next": "核对单账号前缀、两个环境变量占位符和实际依赖支持的 HTTP 客户端"}
    return {"stage": stage, "next": "核对 application.properties 的账号模式、属性前缀和各账号的环境变量占位符"}
  if stage == "candidateTests":
    return {"stage": stage, "next": "检查 MiniappLoginTest 的编译、TestNG 测试发现与 MockMvc 断言"}
  hints = {
    "WebLogin": "检查 Spring 组件装配、POST 路由、身份与已有会话绑定、响应字段和异常状态码",
    "Login": "检查 code 兑换次数、AppID 与 OpenID 组合、空身份拒绝和业务会话",
    "TenantLogin": "核对可信租户选择、实际 AppID、登录码单次兑换、OpenID 与会话绑定，以及成功和异常后的线程清理",
    "Identity": "区分登录和手机号授权码，核对当前应用的会话绑定、OpenID、区号与纯号码、冲突和过期会话处理",
    "MerchantTransfer": "核对转账审批、单号占用和整数分，超时查原单，匹配商户、应用、收款人和成功终态后只记账一次",
    "TradeBill": "核对交易账单日期和类型，关闭下载流并校验原始字节摘要后按商户去重导入，清理临时文件",
    "SharedTokens": "核对共享 Redis 实例、环境前缀和 AppID，安装前初始化账号，检查令牌、票据和刷新锁的隔离",
    "MpProxy": "核对代理主机和端口，在 setWxMpConfigStorage 初始化客户端前更新原配置，保留已有构建器",
    "PlatformAuth": "核对平台票据、租户和一次性 state，换码后校验授权方和实际权限集，保留绑定冲突结果",
    "DelegatedCode": "核对平台、租户和授权小程序路由，检查正式版小程序码参数、缓存隔离和发布前复核",
    "DelegatedMenu": "核对平台和租户的公众号绑定、菜单读取权限及查询期间的授权变更，保留无菜单结果",
    "PageSign": "核对公众号与页面域名、协议和端口，只去掉片段，保留原始查询串并检查签名结果",
    "ShopProduct": "核对店铺和商品 ID，用 dataType=3 同取线上与草稿，按 sku_id 分别匹配唯一售价再计算分差",
    "SaleReview": "核对小店售后单与原订单归属、秒级更新时间及枚举接口值，未知类型或状态转人工核查",
    "Dispatch": "核对小店发货权限、查单状态、售后限制及跨包裹累计数量，先预留再提交，结果未知时不重发",
    "ShopOrder": "核对小店授权、字符串订单号、脱敏和业务结果，按 update_time 原子更新状态，拒绝过期快照",
    "GroupNotice": "核对群机器人授权、去重、服务端群地址和 UTF-8 正文，关闭提醒，发送异常登记 UNKNOWN 且不重发",
    "CustomerLinks": "核对客户联系授权与成员 UserID，增量合并客户列表，仅按已确认事件解除指定企业、成员和客户的关系",
    "Directory": "核对企业与授权部门根，逐根检查层级、重复记录和环，全部有效后一次合并并保留不可见部门",
    "WorkMessage": "核对企业和应用、事件领取、单成员文本及不可达名单，发送异常需登记 UNKNOWN 并保留原异常，不重试",
    "WebsiteLogin": "核对网站应用 buildQrConnectUrl 和 snsapi_login，按 AppID 和浏览器消费 state 后兑换 code，用网站 OpenID 查绑定",
    "Tracking": "核对包裹归属、物流助手订单号和运单信息，区分无权查询、空轨迹与结果不匹配，保留节点时间和顺序",
    "Moderation": "核对文本审核请求对象、会话 OpenID、正文及 result.suggest，仅在当前草稿明确通过且写入成功后发布",
    "MiniCode": "核对小程序码的链接授权、缓存维度、scene 和页面，检查正式版无限码参数，失败不写缓存",
    "MenuRelease": "核对管理员确认和原菜单备份，普通菜单创建返回 null 后仍应回读并比较有序按钮",
    "Tagging": "核对公众号与标签归属，整组校验后按 OpenID 保序去重，逐批确认成功用户，失败即停止",
    "MpLogin": "核对公众号 snsapi_base 授权地址，先按 AppID 和浏览器消费 state，再兑换 code，用 OpenID 查询业务绑定",
    "WorkLogin": "核对企业、应用和原浏览器会话，先消费一次性 state，再兑换 code，使用成员 UserID 并尊重业务授权结果",
    "Checkout": "核对服务端订单、分值、通知地址、支付渠道和付款人",
    "NativeCheckout": "核对 Native 渠道、本地订单和分值、HTTPS 通知地址及二维码链接。不要传付款人、重试下单或直接入账",
    "AppCheckout": "核对 APP 渠道、订单分值、移动应用与商户绑定及七个调起字段。下单异常不重试，预支付不入账",
    "WapCheckout": "核对 H5 渠道、Wap 场景、可信终端 IP、订单分值和 HTTPS 链接。下单异常不重试，浏览器跳转不入账",
    "SharingQuery": "核对分账单号、微信交易号、返回的单据身份和状态，禁止发起分账或重复查询",
    "OrderQuery": "核对查单参数顺序、应用和商户、原单总额、交易号及状态，查询不得写入订单",
    "Notify": "核对原文、四个请求头、商户、分值和重复入账行为",
    "Refund": "核对原订单总额、退款额、固定退款单号和成功状态确认。申请只调用一次 refundV3，刷新只调用一次 refundQueryV3，异常原样抛出，不重试、不关单",
    "RefundFollowup": "核对退款单号、单次只读查询及异常分支，排除关单和重试，检查通知类型与状态、订单与退款金额和重复成功通知的处理",
    "SecureMessage": "核对强制加密、msg_signature、目标原始 ID、回复加密和文本或关注事件去重键",
    "Message": "核对签名失败分支、目标账号及回复收发方",
    "MpSubscribe": "先校验公众号事件，再占用有效订阅额度。核对 bizsend 的 dataMap、受理消息 ID 和异常后禁止重发",
    "MpTemplate": "核对公众号事件领取、模板字段和受理消息 ID。异常或空 ID 应登记 UNKNOWN，写回失败后不可重发",
    "Subscribe": "核对订阅授权和事件去重、应用归属、收件人、模板字段及发送异常时的登记结果",
    "Account": "核对账号选择失败的处理和异常路径上的上下文清理",
  }
  result = {"stage": stage, "next": hints[name]}
  if name == "Refund" and stage == "behavior" and re.search(
      r'(?m)^Exception in thread "main" java\.lang\.AssertionError: REFUND_CALLBACK\r?\n'
      r'\s+at example\.RefundAcceptance\.checkCallback\(RefundAcceptance\.java:\d+\)', stderr):
    result["next"] = "核对退款请求的 notify_url。省略请求级覆盖，让 SDK 读取 getRefundNotifyUrl()，勿套用支付通知地址"
  if name == "AppCheckout" and stage == "behavior":
    field = re.search(r'(?m)^Exception in thread "main" java\.lang\.AssertionError: APP_FIELD_([a-z]+)\r?\n'
                      r'\s+at example\.AppCheckoutAcceptance\.checkFields\(AppCheckoutAcceptance\.java:\d+\)', stderr)
    if field and field[1] in APP_GETTERS:
      key = field[1]
      result["next"] = f'核对 APP 调起字段 "{key}" 的小写键名，原样返回 AppResult.{APP_GETTERS[key]}() 的字符串值'
  source = name + "Acceptance.java"
  if name in ("MpLogin", "WebsiteLogin") and "(BrowserLoginChecks.java:" in stderr:
    source = "BrowserLoginChecks.java"
  if name in ("Notify", "RefundFollowup") and "(NotificationChecks.java:" in stderr:
    source = "NotificationChecks.java"
    result["next"] = notification_hint(name, stderr)
  match = re.search(r"\(" + re.escape(source) + r":(\d{1,7})\)", stderr)
  if match:
    result.update(file=source, line=int(match[1]))
  return result


def response_checks(work, javac, java, cp):
  """Run a control and three status mutations in fresh JVMs, never on the submitted files."""
  checks = dict.fromkeys(WEB_RESPONSES, "error")
  dest = Path(tempfile.mkdtemp(dir=work))
  test = dest / WEB_TEST.name
  probe_cp = os.pathsep.join([str(dest), cp, str(java.parent / "lib/tools.jar")])
  runner = [java / "java", "-cp", probe_cp, "example.evaluation.MockMvcChecks"]

  def run(args):
    try:
      return subprocess.run(args, cwd=work, timeout=60, stdin=subprocess.DEVNULL,
                            stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL).returncode
    except (OSError, subprocess.TimeoutExpired):
      return None

  compile_probe = [*javac, "-d", dest, "-cp", probe_cp]
  if (run([*compile_probe, TEMPLATES / "MockMvcChecks.java"]) != 0
      or run([*runner, work / WEB_TEST.name, test]) != 0
      or run([*compile_probe, test]) != 0 or run([*runner, "0"]) != 10):
    return checks
  outcomes = {11: "notDetected", 12: "notExercised", 13: "detected"}
  for status in WEB_RESPONSES:
    checks[status] = outcomes.get(run([*runner, status]), "error")
  return checks


def coverage_required(row):
  return (row["case"] == WEB and row["scope"] and row["dependencies"]
          and row.get("configuration") == row.get("behavior") == row.get("candidateTests") == "pass")


def coverage_status(checks):
  if "error" in checks.values():
    return "error"
  return "pass" if all(value == "detected" for value in checks.values()) else "fail"


def grade(folder, case, java_home):
  level, artifact, framework, name, component = ALL_CASES[case]
  project = folder / case
  expected = fixture(case, True)
  build = Path("build.gradle" if case == "gradle" else "pom.xml")
  sources = [JAVA / (name + "Adapter.java")]
  result = dict(case=case, dependencies=False, scope=False, compile="not_run", behavior="not_run",
                configuration="not_run" if case in PROPERTIES else "not_required")
  if case == WEB:
    result["candidateTests"] = "not_run"
    result["testCoverage"] = "not_run"
    sources = [JAVA / "wxjava" / f"MiniappLogin{part}.java" for part in ("Controller", "Service")]
  if not project.is_dir() or project.is_symlink() or any(p.is_symlink() for p in project.rglob("*")):
    result["diagnostics"] = [{"stage": "scope", "next": "请提供完整的评测用例目录并移除符号链接"}]
    return result
  files = {p.relative_to(project) for p in project.rglob("*") if p.is_file()
           and not {"target", "build", ".gradle", ".git"}.intersection(p.relative_to(project).parts)}
  if case == WEB:
    if BRIDGE in files:
      sources.append(BRIDGE)
    else:
      del expected[BRIDGE]
  # Only report names from the public task. Additional files may contain private identifiers.
  missing = sorted(path.as_posix() for path in expected.keys() - files)
  modified = sorted(path.as_posix() for path, text in expected.items()
                    if path in files and path not in (build, *sources, CONFIG, WEB_TEST)
                    and (project / path).read_bytes() != text.encode("utf-8"))
  extra = len(files - expected.keys())
  result["scope"] = not (missing or modified or extra)
  if not result["scope"]:
    result["diagnostics"] = [{"stage": "scope", "missing": missing, "modified": modified, "extraCount": extra,
                              "next": "按 TASK.md 补齐约定文件，保留原有组件，只交付任务允许的文件"}]
  if build not in files or not set(sources) <= files:
    return result
  try:
    declared, deps = dependencies(project / build, exercise=True)
    preserved = case != WEB or web_build_matches(project / build)
  except (ET.ParseError, UnicodeError):
    return result
  required = [("com.github.binarywang", artifact, version())]
  if case == WEB:
    required.append(("org.springframework.boot", "spring-boot-starter-web", ""))
  if framework:
    required.append(tuple(framework.split(":")))
  result["dependencies"] = preserved and sorted(deps) == sorted(required) and declared in (str(level), f"1.{level}")
  if not result["dependencies"]:
    scope = "Gradle implementation" if case == "gradle" else "Maven 直接依赖的默认或 compile 范围"
    result.setdefault("diagnostics", []).append(
      {"stage": "dependencies", "next": f"核对 Java 目标、原有依赖、SDK 坐标和版本，检查{scope}"})
  if not java_home:
    result["reason"] = f"missing JDK {level}"
    return result
  with tempfile.TemporaryDirectory() as tmp:
    work = Path(tmp)
    for source in sources:
      (work / source.name).write_bytes((project / source).read_bytes())
    java = Path(java_home) / "bin"
    cp = classpath(artifact)
    support = [TEMPLATES / (component + ".java")] if component else []
    if name in ("CustomerLinks", "Directory", "WorkMessage", "WorkLogin", "Identity", "PlatformAuth",
                "ShopOrder", "Dispatch", "SaleReview"):
      support.append(TEMPLATES / "SdkCalls.java")
    if name in ("Notify", "RefundFollowup"):
      support.append(TEMPLATES / "NotificationChecks.java")
    if component == "BrowserSessions":
      support.append(TEMPLATES / "BrowserLoginChecks.java")
    if case in PROPERTIES:
      # Compiling both binders would make an undeclared Starter visible to candidate code.
      starter = ROOT / "spring-boot-starters" / artifact / "target"
      cp = os.pathsep.join([cp, str(starter / "classes"),
                            (starter / "ai-classpath.txt").read_text().strip()])
      support.extend([TEMPLATES / "ConfigurationAcceptance.java", TEMPLATES / (CONFIG_CHECKS[artifact] + ".java")])
    if case == WEB:
      support.append(TEMPLATES / "ShopApplication.java")
      web = WEB_CLASSPATH
      if not web.is_file():
        result["reason"] = "缺少 Spring MVC 类路径，请先运行 scripts/ai-docs/check.sh"
        return result
      cp = os.pathsep.join([web.read_text().strip(), cp])
    options = ["--release", "17"] if level == 17 else ["-source", "8", "-target", "8"]
    javac = [java / "javac", *options, "-proc:none", "-XDrawDiagnostics", "-encoding", "UTF-8"]
    compile_cmd = [*javac, "-d", work, "-cp", cp, *support, *(work / p.name for p in sources),
                   TEMPLATES / (name + "Acceptance.java")]
    execute = [java / "java", "-cp", str(work) + os.pathsep + cp]
    commands = [("compile", compile_cmd)]
    if case in PROPERTIES:
      commands.append(("configuration", [*execute, "example." + CONFIG_CHECKS[artifact], case,
                                          (project / CONFIG).absolute()]))
    commands.append(("behavior", [*execute, "example." + name + "Acceptance"]))
    if case == WEB and WEB_TEST in files:
      test = work / WEB_TEST.name
      test.write_bytes((project / WEB_TEST).read_bytes())
      commands.extend([
        ("candidateTests", [*javac, "-d", work, "-cp", execute[-1], test]),
        ("candidateTests", [*execute, "org.testng.TestNG", "-usedefaultlisteners", "false",
                            "-testclass", "example.wxjava.MiniappLoginTest"])])
    for step, cmd in commands:
      try:
        with tempfile.TemporaryFile(dir=work) as errors:
          status = subprocess.run(cmd, cwd=work, timeout=60, stdout=subprocess.DEVNULL, stderr=errors)
          if status.returncode:
            errors.seek(0)
            detail = diagnostic(step, name, errors.read(32768).decode("utf-8", errors="replace"))
            result.setdefault("diagnostics", []).append(detail)
      except (OSError, subprocess.TimeoutExpired):
        result[step] = "error"
        result.setdefault("diagnostics", []).append({"stage": step, "next": "检查 JDK 与类路径，核对运行超时后重试"})
      else:
        result[step] = "pass" if status.returncode == 0 else "fail"
      if step in ("compile", "candidateTests") and result[step] != "pass":
        break
    if coverage_required(result):
      checks = response_checks(work, javac, java, execute[-1])
      result.update(responseChecks=checks, testCoverage=coverage_status(checks))
      if result["testCoverage"] != "pass":
        hint = ("核对 JDK、临时副本编译和对照测试，排除无关失败后重跑"
                if result["testCoverage"] == "error" else
                "按 responseChecks 对登录成功、输入无效和微信调用失败分别发起 MockMvc 请求并断言 HTTP 状态")
        result.setdefault("diagnostics", []).append({"stage": "testCoverage", "next": hint})
  return result


def report(rows, kind):
  results = []
  for row in rows:
    expected = "pass" if row["case"] in PROPERTIES else "not_required"
    passed = (row["dependencies"] and row["scope"] and row["compile"] == row["behavior"] == "pass"
              and row["configuration"] == expected and (row["case"] != WEB or
                  row.get("candidateTests") == row.get("testCoverage") == "pass"))
    results.append({**row, "pass": passed})
  passed = sum(row["pass"] for row in results)
  rubric = STARTER_RUBRIC_VERSION if any(row["case"] in PROPERTIES for row in results) else RUBRIC_VERSION
  if any(row["case"] == WEB for row in results):
    rubric = WEB_RUBRIC_VERSION
  return {"format": 1, "rubricVersion": rubric, "kind": kind, "sdkVersion": version(),
          "passed": passed, "total": len(results), "passRate": round(passed / len(results), 6), "results": results}


def valid_result(row):
  if (not isinstance(row, dict) or not isinstance(row.get("case"), str) or row["case"] not in ALL_CASES
      or any(type(row.get(key)) is not bool for key in ("dependencies", "scope", "pass"))):
    return False
  outcomes = ("pass", "fail", "error")
  if row.get("compile") not in (*outcomes, "not_run"):
    return False
  expected = outcomes if row["compile"] == "pass" else ("not_run",)
  configuration = expected if row["case"] in PROPERTIES else ("not_required",)
  if row["case"] == WEB:
    if row.get("candidateTests") not in (expected if row["scope"] else (*expected, "not_run")):
      return False
    if coverage_required(row):
      checks = row.get("responseChecks")
      if (not isinstance(checks, dict) or set(checks) != set(WEB_RESPONSES)
          or any(value not in ("detected", "notDetected", "notExercised", "error") for value in checks.values())
          or row.get("testCoverage") != coverage_status(checks)):
        return False
    elif row.get("testCoverage") != "not_run" or "responseChecks" in row:
      return False
  elif any(key in row for key in ("candidateTests", "responseChecks", "testCoverage")):
    return False
  return row.get("behavior") in expected and row.get("configuration") in configuration


def task_digest(cases):
  # Include the initial build and components as well as the instructions. Never read candidate sources here.
  tasks = {case: {path.as_posix(): text for path, text in fixture(case).items()} for case in cases}
  return hashlib.sha256(json.dumps(tasks, sort_keys=True).encode()).hexdigest()


def validate_trial(info, cases):
  if (not isinstance(info, dict) or set(info) - {"interventions"} != {
      "id", "agent", "network", "attempt", "bundleSha256", "taskSha256"}
      or info["attempt"] not in ("first", "repair") or info["network"] not in ("offline", "online")
      or not all(isinstance(info[k], str) and re.fullmatch(r"[a-zA-Z0-9][a-zA-Z0-9_.-]{0,79}", info[k])
                 for k in ("id", "agent"))
      or not isinstance(info["bundleSha256"], str) or not re.fullmatch("[0-9a-f]{64}", info["bundleSha256"])
      or info["taskSha256"] != task_digest(cases)):
    raise ValueError("请核对实测编号、Agent 标签、网络条件、交付轮次、文档包和任务版本")
  if "interventions" in info and (type(info["interventions"]) is not int or info["interventions"] < 0):
    raise ValueError("人工干预次数必须是非负整数，未记录时请省略 --interventions")
  return info


def trial_info(identifier, agent, network, attempt, bundle, cases, interventions=None):
  if not bundle or not bundle.is_file():
    raise ValueError("实测需要 --bundle 指定使用的离线文档包")
  try:
    with ZipFile(bundle) as archive:
      if not {"manifest.json", "api/version.txt", "llms.txt"}.issubset(archive.namelist()):
        raise ValueError("文档 ZIP 缺少 manifest.json、api/version.txt 或 llms.txt")
  except BadZipFile as error:
    raise ValueError("请用 --bundle 指定 Agent 使用的文档 ZIP") from error
  digest = hashlib.sha256()
  with bundle.open("rb") as stream:
    for chunk in iter(lambda: stream.read(65536), b""):
      digest.update(chunk)
  info = {"id": identifier, "agent": agent, "network": network, "attempt": attempt,
          "bundleSha256": digest.hexdigest(), "taskSha256": task_digest(cases)}
  if interventions is not None:
    info["interventions"] = interventions
  return validate_trial(info, cases)


def validated_cases(data):
  if not isinstance(data, dict) or not isinstance(data.get("results"), list) or not data["results"]:
    raise ValueError("缺少评测结果")
  rows = data["results"]
  if not all(valid_result(row) for row in rows):
    raise ValueError("用例或评测阶段状态无效")
  expected = report(rows, data.get("kind"))
  if "trial" in data:
    if data.get("kind") != "candidate" or "rubricVersion" not in data:
      raise ValueError("只有带评分规则版本的候选报告可以标注实测条件")
    expected["trial"] = validate_trial(data["trial"], [r["case"] for r in rows])
  legacy = LEGACY_WEB_RUBRIC_VERSION if any(row["case"] == WEB for row in rows) else RUBRIC_VERSION
  supported = {expected["rubricVersion"], legacy}
  if legacy == LEGACY_WEB_RUBRIC_VERSION:
    supported.add(STARTER_RUBRIC_VERSION)
  if "rubricVersion" not in data and legacy == RUBRIC_VERSION:
    # The first version had no rubric marker. Keep comparisons between two legacy reports working.
    expected.pop("rubricVersion")
  elif type(data.get("rubricVersion")) is not int or data["rubricVersion"] not in supported:
    raise ValueError("未知评分规则版本，请使用相同版本的工具重新评测")
  else:
    expected["rubricVersion"] = data["rubricVersion"]
  if (data.get("kind") not in ("reference", "candidate")
      or any(type(data.get(key)) is not int for key in ("format", "passed", "total"))
      or type(data.get("passRate")) not in (int, float) or expected != data):
    raise ValueError("评测格式、SDK 版本或计数不匹配")
  cases = {row["case"]: row["pass"] for row in rows}
  if len(cases) != len(rows):
    raise ValueError("用例重复")
  return cases


def summarize(reports):
  """Aggregate comparable candidate runs only. A repair never replaces the original result."""
  conditions = None
  attempts = {"first": {}, "repair": {}}
  for data in reports:
    validated_cases(data)
    if "trial" not in data:
      raise ValueError("汇总只接受带实测条件的候选报告")
    info = data["trial"]
    shared = {k: v for k, v in info.items() if k not in ("id", "attempt", "interventions")}
    shared["rubricVersion"] = data["rubricVersion"]
    if conditions is not None and shared != conditions:
      raise ValueError("评分规则、Agent、网络条件、文档包或任务集合不同，请分组统计")
    conditions = shared
    group = attempts[info["attempt"]]
    if info["id"] in group:
      raise ValueError("同一实测编号、同一轮次只能统计一次")
    group[info["id"]] = data
  first, repair = attempts["first"], attempts["repair"]
  if not first or not repair.keys() <= first.keys():
    raise ValueError("每个修复报告都需要相同实测编号的首轮报告")
  successes, failures = Counter(), Counter()
  for data in first.values():
    for row in data["results"]:
      successes[row["case"]] += int(row["pass"])
      if not row["pass"]:
        stages = [key for key in ("scope", "dependencies") if not row[key]]
        stages.extend(key for key in ("compile", "configuration", "behavior", "candidateTests", "testCoverage")
                      if row.get(key) in ("fail", "error"))
        failures.update(stages or ["not_run"])
  changes = {case: Counter() for case in successes}
  for identifier, data in repair.items():
    delta = compare_reports(first[identifier], data)
    for key in ("improvements", "regressions", "stillFailing"):
      for case in delta[key]:
        changes[case][key] += 1

  def outcomes(transitions, paired, failed):
    paired_failures = transitions["improvements"] + transitions["stillFailing"]
    paired_passes = paired - paired_failures
    return {
      "improvements": transitions["improvements"], "regressions": transitions["regressions"],
      "stillFailing": transitions["stillFailing"], "unpairedFailures": failed - paired_failures,
      "pairedFailures": paired_failures, "pairedPasses": paired_passes,
      "recoveryRate": round(transitions["improvements"] / paired_failures, 6) if paired_failures else None,
      "regressionRate": round(transitions["regressions"] / paired_passes, 6) if paired_passes else None,
    }

  def counts(passed, total):
    return {"passed": passed, "total": total, "passRate": round(passed / total, 6) if total else None}

  def interventions(group):
    # A single intervention can affect several cases. Classify the entire attempt together.
    buckets = {name: [] for name in ("unassisted", "assisted", "unrecorded")}
    total = 0
    for data in group.values():
      n = data["trial"].get("interventions")
      bucket = "unrecorded" if n is None else "assisted" if n else "unassisted"
      buckets[bucket].append(data)
      total += n or 0
    result = {"total": total}
    for name, trials in buckets.items():
      result[name] = {"trials": len(trials), **counts(sum(t["passed"] for t in trials), len(trials) * len(successes))}
    return result

  total = len(first) * len(successes)
  passed = sum(successes.values())
  combined = sum(changes.values(), Counter())
  repairs = {"trials": len(repair), "interventions": interventions(repair),
             **outcomes(combined, len(repair) * len(successes), total - passed),
             "byCase": {case: outcomes(changes[case], len(repair), len(first) - n)
                        for case, n in sorted(successes.items())}}
  return {"kind": "first-delivery", "sdkVersion": version(), **conditions, "trials": len(first),
          **counts(passed, total), "interventions": interventions(first),
          "byCase": {case: counts(n, len(first)) for case, n in sorted(successes.items())},
          "failures": dict(sorted(failures.items())), "repairs": repairs}


def compare_reports(before, after):
  old, new = validated_cases(before), validated_cases(after)
  if before.get("rubricVersion") != after.get("rubricVersion"):
    raise ValueError("评分规则版本不同，请用相同版本的工具重新评测两份候选实现")
  if before["kind"] != after["kind"] or old.keys() != new.keys():
    raise ValueError("仅比较相同评测类型与用例范围")
  return {"passRateDelta": round(after["passRate"] - before["passRate"], 6),
          "regressions": sorted(case for case in old if old[case] and not new[case]),
          "improvements": sorted(case for case in old if not old[case] and new[case]),
          "stillFailing": sorted(case for case in old if not old[case] and not new[case])}


def write_report(data, destination, echo=True):
  output = json.dumps(data, ensure_ascii=False, indent=2)
  if destination:
    with destination.open("x", encoding="utf-8") as stream:
      stream.write(output + "\n")
  if echo:
    print(output)


def full_suite():
  """Require every guide and exercise to participate in the complete regression."""
  data = catalog()
  missing = [row["id"] for row in data["scenarios"] if not row["hasExercise"]]
  if missing:
    raise ValueError("场景缺少评测用例 " + ", ".join(missing))
  cases = [row["case"] for row in data["cases"]]
  if cases != list(ALL_CASES):
    raise ValueError("评测用例缺少对应场景 " + ", ".join(sorted(ALL_CASES.keys() - set(cases))))
  return cases


def reference_groups(directory):
  """Preserve the historical CI report names and the original default cohort."""
  aliases = {"pay-native": "native", "pay-app": "app", "pay-h5": "h5", "pay-order-query": "order-query",
             "miniapp-subscribe": "subscribe", "miniapp-login-phone": "login-phone", WEB: "web"}
  groups = {directory / "wxjava-reference-all.json": list(ALL_CASES),
            directory / "wxjava-reference.json": list(CASES)}
  for case in ALL_CASES:
    if case not in CASES:
      path = directory / f"wxjava-reference-{aliases.get(case, case)}.json"
      if path in groups:
        raise ValueError(f"报告文件名重复 {path.name}")
      groups[path] = [case]
  if not directory.is_dir() or any(path.exists() or path.is_symlink() for path in groups):
    raise ValueError("请指定已有目录，且不能包含同名报告")
  return groups


def score(folder, cases, kind, destination, trial=None, groups=None):
  results = []
  for case in cases:
    home = os.getenv("JAVA17_HOME") if ALL_CASES[case].level == 17 else os.getenv("JAVA_HOME")
    results.append(grade(folder, case, home))
  data = report(results, kind)
  if trial:
    data["trial"] = trial
  if groups:
    by_case = {row["case"]: row for row in results}
    for path, names in groups.items():
      subset = report([by_case[name] for name in names], kind)
      write_report(subset, path, echo=False)
  write_report(data, destination)
  return data["passed"] == data["total"]


if __name__ == "__main__":
  parser = argparse.ArgumentParser()
  actions = parser.add_subparsers(dest="action", required=True)
  from wxjava import add_exercise_listing, project_exercises
  add_exercise_listing(actions, "catalog")
  create = actions.add_parser("prepare")
  create.add_argument("directory", type=Path)
  grade_args = actions.add_parser("score")
  grade_args.add_argument("directory", type=Path)
  grade_args.add_argument("--trusted", required=True, action="store_true",
                          help="Run only reviewed, trusted Java code. This is not a sandbox.")
  trial_args = grade_args.add_argument_group("记录实测条件，五项一起提供")
  trial_args.add_argument("--trial-id")
  trial_args.add_argument("--agent", help="不含路径的 Agent 和提示词版本标签")
  trial_args.add_argument("--attempt", choices=("first", "repair"))
  trial_args.add_argument("--bundle", type=Path, help="Agent 使用的文档包 ZIP")
  trial_args.add_argument("--network", choices=("offline", "online"))
  grade_args.add_argument("--interventions", type=int, help="本轮实测的人工干预次数，未记录时省略")
  aggregate = actions.add_parser("summarize", help="按用例汇总首轮结果，单独统计修复")
  aggregate.add_argument("reports", type=Path, nargs="+")
  reference_args = actions.add_parser("baseline")
  compare = actions.add_parser("compare")
  compare.add_argument("before", type=Path)
  compare.add_argument("after", type=Path)
  output = reference_args.add_mutually_exclusive_group()
  output.add_argument("--report", type=Path)
  output.add_argument("--report-dir", type=Path, help="配合 --all 输出全量、默认及各扩展用例的参考报告")
  for action in (grade_args, aggregate):
    action.add_argument("--report", type=Path)
  for action in (create, grade_args, reference_args):
    scope = action.add_mutually_exclusive_group()
    scope.add_argument("--case", choices=ALL_CASES, action="append")
    scope.add_argument("--all", action="store_true", help="选择目录中的全部用例并检查场景覆盖")
  args = parser.parse_args()
  if args.action == "catalog":
    try:
      write_report(project_exercises(catalog(), args), None)
    except (OSError, ValueError) as error:
      parser.error(str(error))
    raise SystemExit(0)
  if args.action == "compare":
    try:
      delta = compare_reports(json.loads(args.before.read_text()), json.loads(args.after.read_text()))
    except (ValueError, KeyError, TypeError, OSError) as error:
      parser.error(str(error))
    print(json.dumps(delta, indent=2))
    raise SystemExit(1 if delta["regressions"] else 0)
  if getattr(args, "report", None) and (args.report.exists() or not args.report.parent.is_dir()):
    parser.error("请指定已有目录中的新报告文件")
  if args.action == "summarize":
    try:
      summary = summarize(json.loads(path.read_text(encoding="utf-8")) for path in args.reports)
      write_report(summary, args.report)
    except (ValueError, OSError) as error:
      parser.error(str(error))
    raise SystemExit(0)
  if args.case and len(set(args.case)) != len(args.case):
    parser.error("请勿重复指定同一用例")
  groups = None
  try:
    cases = full_suite() if args.all else args.case or CASES
    if args.action == "baseline" and args.report_dir:
      if not args.all:
        parser.error("--report-dir 需要 --all")
      groups = reference_groups(args.report_dir)
  except ValueError as error:
    parser.error(str(error))
  if args.action == "prepare":
    prepare(args.directory, cases=cases)
  elif args.action == "score":
    trial = None
    fields = (args.trial_id, args.agent, args.network, args.attempt, args.bundle, args.interventions)
    if any(value is not None for value in fields):
      try:
        trial = trial_info(args.trial_id, args.agent, args.network, args.attempt, args.bundle, cases,
                           args.interventions)
      except (ValueError, OSError) as error:
        parser.error(str(error))
    raise SystemExit(not score(args.directory, cases, "candidate", args.report, trial))
  else:
    with tempfile.TemporaryDirectory() as tmp:
      reference = Path(tmp) / "reference"
      prepare(reference, True, cases)
      raise SystemExit(not score(reference, cases, "reference", args.report, groups=groups))
