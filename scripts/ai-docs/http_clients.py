"""Check single-account Starter client choices without loading application classes or returning config values."""
from collections import Counter
from functools import lru_cache
import re
import subprocess
from zipfile import BadZipFile, ZipFile

if __package__:
  from .doctor import configuration_entries
else:
  from doctor import configuration_entries


STARTERS = {"miniapp": ("WxMa", "cn.binarywang.wx.miniapp"), "mp": ("WxMp", "me.chanjar.weixin.mp"),
            "store": ("WxStore", "com.binarywang.wxjava.store")}
MARKERS = {
  "HttpComponents": ("org.apache.hc.client5.http.impl.classic.CloseableHttpClient",
                     "org.apache.hc.core5.http.HttpEntity", "org.apache.hc.core5.http.io.HttpClientResponseHandler"),
  "HttpClient": ("org.apache.http.impl.client.CloseableHttpClient", "org.apache.http.HttpEntity"),
  "OkHttp": ("okhttp3.OkHttpClient", "okio.Buffer"),
  "JoddHttp": ("jodd.http.HttpRequest", "jodd.http.HttpConnectionProvider"),
}


@lru_cache(maxsize=8)
def starter_default(sdk, module):
  """Accept only a direct enum assignment in the actual Starter's no-arg constructor."""
  prefix = "com.binarywang.spring.starter.wxjava." + module
  name = prefix + ".properties." + STARTERS[module][0] + "Properties$ConfigStorage"
  if not sdk.javap or name not in sdk.classes or name in sdk.duplicates:
    return None
  path, owner = sdk.classes[name]
  if owner["artifact"] != f"wx-java-{module}-spring-boot-starter":
    return None
  try:
    code = subprocess.run([sdk.javap, "-c", "-classpath", str(path), name], capture_output=True, timeout=15,
                          check=True).stdout.decode("utf-8", errors="replace")
  except (subprocess.SubprocessError, OSError):
    return None
  body = code.partition("public " + name + "();")[2].split("\n\n", 1)[0]
  if re.search(r"\d+:\s+(?:if|goto|.*switch)", body) or body.count("Field httpClientType:") != 1:
    return None
  enum = re.escape(prefix.replace(".", "/") + "/enums/HttpClientType")
  match = re.search(r"getstatic\s+#\d+\s+// Field " + enum + r"\.(\w+):L" + enum +
                    r";\s+\d+: putfield\s+#\d+\s+// Field httpClientType:L" + enum + ";", body)
  return match[1] if match and match[1] in MARKERS else None


@lru_cache(maxsize=4)
def class_counts(sdk):
  # Inspect directory entries, not filenames. A renamed jar still provides its classes.
  markers = {name.replace(".", "/") + ".class": name for group in MARKERS.values() for name in group}
  counts = Counter()
  for path in sdk.jars:
    try:
      with ZipFile(path) as jar:
        counts.update(markers[entry] for entry in jar.namelist() if entry in markers)
    except (BadZipFile, OSError):
      return None
  return counts


def configured_client(paths, key):
  found = []
  for path in paths:
    try:
      for prop, _, value, scope, _ in configuration_entries(path):
        if prop != key.replace("-", ""):
          continue
        token = re.sub("[-_]", "", (value or "").lower())
        client = next((name for name in MARKERS if name.lower() == token), None)
        found.append((scope, client))
    except (UnicodeError, OSError):
      return "unresolved", None
  if not found:
    return "starterDefault", None
  return found[0] if len(found) == 1 else ("unresolved", None)


def check_client(sdk, dependency, paths, notes):
  module = dependency["module"]
  starter = f"wx-java-{module}-spring-boot-starter"
  if module not in STARTERS or dependency["artifact"] != starter:
    return
  key = f"wx.{module}.config-storage.http-client-type"
  source, client = configured_client(paths, key)
  item = {"key": key, "source": source, "status": "review"}
  dependency["httpClient"] = item
  if not sdk or not dependency.get("resolvedVersion"):
    notes.append(f"请提供含 {starter} 的运行时类路径以核对 {key}")
    return
  if source == "starterDefault":
    client = starter_default(sdk, module)
  prefix, package = STARTERS[module]
  base = package + ".api.impl." + prefix + "Service"
  counts = class_counts(sdk) if client else None
  if (client and counts is not None and not sdk.missing and not sdk.duplicates
      and base + client + "Impl" in sdk.classes
      and any(row["artifact"] == starter for row in sdk.keys([key])["keys"][0]["sources"])
      and not any(counts[name] > 1 for name in MARKERS[client])):
    missing = [name for name in MARKERS[client] if not counts[name]]
    item.update(status="missingClasses" if missing else "classesFound", missingClasses=missing)
    if source == "starterDefault":
      item["starterDefault"] = client
    if missing:
      message = f"按 {key} 的{'默认' if source == 'starterDefault' else '候选'}选择，清单缺少 " + "、".join(missing) + "。"
      if (source == "starterDefault" and client == "HttpComponents" and base + "HttpClientImpl" in sdk.classes
          and all(counts[name] == 1 for name in MARKERS["HttpClient"])):
        message += f"若启动模块沿用已有 4.x，可显式设置 {key}=HttpClient。"
      message += "核对运行时依赖、配置覆盖和实际 Starter 启动。"
    else:
      message = f"已在清单中找到 {key} 对应的关键类。仍需验证版本兼容性和实际启动。"
  else:
    message = f"无法确定 {key} 与依赖的对应关系。请核实生效配置、Starter 版本及完整运行时类路径。"
  if source == "profile":
    message += "需确认该配置在启动环境生效。"
  if sdk.test_frameworks:
    message += "清单含测试框架，请用启动模块的运行时类路径复核。"
  if item["status"] != "classesFound" or source == "profile" or sdk.test_frameworks:
    notes.append(f"请复核 {key} 的生效配置与启动模块运行时依赖，详见 configurationReview")
  existing = dependency["configurationReview"] + "。" if dependency.get("unconfirmedKeys") else ""
  dependency["configurationReview"] = existing + message
