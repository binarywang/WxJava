"""Inspect a caller-supplied resolved classpath without loading application classes."""
from functools import lru_cache
import json
import os
from pathlib import Path
import re
import shutil
import subprocess
from zipfile import ZipFile

PRIMITIVES = dict(zip("BCDFIJSZV", ("byte", "char", "double", "float", "int", "long", "short", "boolean", "void")))
TEST_APIS = {
  "junit-jupiter-api": ("junit5", "org/junit/jupiter/api/Test.class"),
  "testng": ("testng", "org/testng/annotations/Test.class"),
}


def types(descriptor):
  values = []
  for array, token in re.findall(r"(\[*)(L[^;]+;|[BCDFIJSZV])", descriptor):
    name = PRIMITIVES[token] if token in PRIMITIVES else token[1:-1].replace("/", ".")
    values.append(name.replace("$", ".") + "[]" * len(array))
  return values


def code_api_issue(sdk, sources, version=None):
  """Retain page validation and explicit environment in both QR code templates."""
  invocation = r'\bcreateWxaCodeUnlimitBytes\s*\(\s*[\w.]+,\s*[\w.]+,\s*true,\s*(?:"release"|ENVIRONMENT),'
  if not any(re.search(invocation, source) for source in sources):
    return None
  ma = "cn.binarywang.wx.miniapp."
  text = "java.lang.String"
  if sdk is not None:
    try:
      method = sdk.check(ma + "api.WxMaQrcodeService", "createWxaCodeUnlimitBytes",
                         [text, text, "boolean", text, "int", "boolean", ma + "bean.WxMaCodeLineColor", "boolean"])
    except ValueError:
      method = None
    if method is not None:
      if method["available"]:
        return None
      return "实际 JAR 缺少支持 checkPath 和 envVersion 的八参数 createWxaCodeUnlimitBytes"
  if version == "4.1.0":
    return "已发布的 WxJava 4.1.0 缺少支持 checkPath 和 envVersion 的八参数 createWxaCodeUnlimitBytes"
  return None


def sharing_query_issue(sdk, version=None):
  """The ordinary merchant query takes two strings, unlike the partner overload."""
  service = "com.github.binarywang.wxpay.service."
  if sdk is not None:
    try:
      if (sdk.check(service + "WxPayService", "getProfitSharingService", [])["available"]
          and sdk.check(service + "ProfitSharingService", "profitSharingQueryV3",
                        ["java.lang.String", "java.lang.String"])["available"]):
        return None
      return "实际 JAR 缺少普通商户 profitSharingQueryV3(String, String) 调用链"
    except ValueError:
      pass  # An unreadable signature still needs a compile check.
  if version == "4.1.0":
    return "已发布的 WxJava 4.1.0 缺少普通商户 profitSharingQueryV3(String, String)"
  return None


def mp_subscription_issue(sdk, version=None):
  """The standalone tests need a message ID, unlike the adapted void guide."""
  if sdk is not None:
    try:
      method = sdk.check("me.chanjar.weixin.mp.api.WxMpSubscribeMsgService", "send",
                         ["me.chanjar.weixin.mp.bean.subscribe.WxMpSubscribeMessage"])
    except ValueError:
      method = None
    if method and method["matches"]:
      if not any(row["returns"] == ["void"] for row in method["matches"]):
        return None
      return "实际公众号订阅通知 send 返回 void，无法取得消息 ID"
  if version == "4.1.0":
    return "已发布的 WxJava 4.1.0 公众号订阅通知 send 返回 void，无法取得消息 ID"
  return None


def phone_api_issue(sdk, sources, version=None):
  """Check the OpenID overload used by these sources. Only fall back to releases tested against real JARs."""
  if not any(re.search(r"\bgetPhoneNumber\s*\(\s*\w+\s*,", source) for source in sources):
    return None
  method = None
  if sdk is not None:
    try:
      method = sdk.check("cn.binarywang.wx.miniapp.api.WxMaUserService", "getPhoneNumber",
                         ["java.lang.String", "java.lang.String"])
    except ValueError:
      # An unreadable classpath is not evidence of a missing method.
      if version is None:
        return None
  if method is not None:
    if method["available"]:
      return None
    missing = not method["overloads"]
    source = "实际 WxMaUserService"
  elif version in ("4.1.0", "4.8.0"):
    missing = version == "4.1.0"
    source = f"已发布的 WxJava {version}"
  else:
    return None
  if missing:
    return ("adapt", source + " 缺少 getPhoneNumber。不能把手机号 code 传给旧版三参数 getPhoneNoInfo。"
            "选用支持 code 和 OpenID 校验的实现后重新预检")
  return ("bindingRequired", source + " 缺少 getPhoneNumber(String, String)。单参数调用无法传递 OpenID，"
          "请选用支持该重载并实际发送 openid 的实现，核实账号绑定后重新预检")


class LocalSdk:
  def __init__(self, classpath):
    self.artifacts = []
    self.jars = []
    self.classes = {}
    self.properties = {}
    self.test_frameworks = set()
    self.duplicates = set()
    self.missing = 0
    self.javap = shutil.which("javap")
    paths = classpath.read_text(encoding="utf-8").strip().replace("\n", os.pathsep)
    for entry in dict.fromkeys(paths.split(os.pathsep)):
      path = Path(entry.strip())
      if path.suffix != ".jar":
        continue
      if not path.is_absolute():
        path = classpath.parent / path
      if not path.is_file():
        self.missing += 1
        continue
      self.jars.append(str(path.absolute()))
      if not path.name.startswith(("weixin-java-", "wx-java-")):
        for artifact, (framework, annotation) in TEST_APIS.items():
          if path.stem == artifact or path.name.startswith(artifact + "-"):
            with ZipFile(path) as jar:
              if annotation in jar.namelist():
                self.test_frameworks.add(framework)
        continue
      with ZipFile(path) as jar:
        coordinates = [p for p in jar.namelist() if re.fullmatch(
          r"META-INF/maven/com\.github\.binarywang/(?:weixin-java|wx-java)-[\w-]+/pom.properties", p)]
        if len(coordinates) != 1:
          raise ValueError("无法确认 SDK JAR 的 Maven 坐标，请使用原始依赖 JAR")
        props = dict(line.split("=", 1) for line in jar.read(coordinates[0]).decode().splitlines()
                     if "=" in line and not line.startswith("#"))
        artifact = {"artifact": props["artifactId"], "version": props["version"]}
        self.artifacts.append(artifact)
        for filename in jar.namelist():
          if filename.endswith(".class") and not filename.startswith("META-INF/"):
            name = filename[:-6].replace("/", ".")
            if name in self.classes:
              self.duplicates.add(name)
            self.classes.setdefault(name, (path, artifact))
        metadata = "META-INF/spring-configuration-metadata.json"
        if metadata in jar.namelist():
          for item in json.loads(jar.read(metadata)).get("properties", []):
            source = artifact
            if item.get("type") in ("java.lang.Integer", "java.lang.Long"):
              source = {**artifact, "type": item["type"]}
            self.properties.setdefault(item["name"], []).append(source)
    if not self.artifacts:
      raise ValueError("classpath 中没有可识别的 WxJava JAR")

  def report(self):
    return {"source": "classpath", "dependencies": self.artifacts, "missingJars": self.missing,
            "duplicateClasses": len(self.duplicates), "configurationKeys": len(self.properties),
            "testFrameworks": sorted(self.test_frameworks)}

  def resolve(self, name):
    matches = [key for key in self.classes if key == name or key.endswith("." + name)]
    if len(matches) != 1 or matches[0] in self.duplicates:
      raise ValueError("类型缺失、重名或存在重复 JAR，请指定全限定类名并核对 classpath")
    return matches[0]

  @lru_cache(maxsize=128)
  def declarations(self, name):
    if not self.javap:
      raise ValueError("需要将 JDK 的 javap 加入 PATH")
    path, artifact = self.classes[name]
    if not re.fullmatch(r"[\w.$]+", name) or name in self.duplicates:
      raise ValueError("无法唯一识别类型")
    try:
      text = subprocess.run([self.javap, "-public", "-s", "-classpath", str(path), name],
                            capture_output=True, timeout=15, check=True).stdout.decode("utf-8", errors="replace")
    except (subprocess.SubprocessError, OSError) as error:
      raise ValueError("javap 无法读取此类型，请检查 JDK 与依赖版本") from error
    rows = []
    parents = []
    for line in text.splitlines():
      if line.endswith("{"):
        while re.search(r"<[^<>]*>", line):
          line = re.sub(r"<[^<>]*>", "", line)
        parents = [n for n in re.split(r"[ ,]+", line) if n != name and n in self.classes]
      if line.startswith("  public ") and "(" in line:
        declaration = line.strip()
      if "descriptor: (" in line:
        params, result = line.split("descriptor: (")[1].split(")")
        method = declaration.split("(")[0].split()[-1]
        if method != name:
          rows.append(dict(method=method, parameters=types(params), returns=types(result),
                           declaration=declaration, owner=name, **artifact))
    return rows, parents

  def methods(self, name):
    original = self.resolve(name)
    pending = [original]
    visited = set()
    result = {}
    while pending:
      current = pending.pop(0)
      if current in visited:
        continue
      visited.add(current)
      rows, parents = self.declarations(current)
      pending.extend(parents)
      for row in rows:
        if current != original and " static " in row["declaration"]:
          continue
        result.setdefault((row["method"], tuple(row["parameters"])), row)
    return list(result.values())

  def check(self, name, method, parameters):
    matches = [m for m in self.methods(name) if m["method"] == method]
    exact = [m for m in matches if m["parameters"] == [p.replace("$", ".") for p in parameters]]
    return {"available": bool(exact), "matches": exact, "overloads": matches}

  def keys(self, keys):
    known = {key.lower().replace("-", ""): key for key in self.properties}
    rows = []
    for key in keys:
      if not re.fullmatch(r"[A-Za-z0-9._-]+", key):
        raise ValueError("仅传入配置键，不要传入配置值")
      canonical = known.get(key.lower().replace("-", ""))
      rows.append({"key": key, "metadataKey": canonical, "sources": self.properties.get(canonical, [])})
    return {"keys": rows, "note": "未在元数据中找到不等于不支持，动态 Map 和自定义绑定需另查。"}
