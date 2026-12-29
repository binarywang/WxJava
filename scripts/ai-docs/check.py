"""Check the service catalog directly, or run the full index after check.sh builds the Maven classpaths."""
import argparse
from functools import lru_cache
import json
import os
from pathlib import Path
import re
import subprocess
import tempfile
import xml.etree.ElementTree as ET

DOCS = Path("docs/ai")
TOOLS = Path("scripts/ai-docs")
# YAML prefix -> (Starter artifact segment, Java package segment, Properties type)
MODULES = {
  "mp": ("mp", "mp", "WxMpProperties"),
  "miniapp": ("miniapp", "miniapp", "WxMaProperties"),
  "cp": ("cp", "cp", "WxCpProperties"),
  "pay": ("pay", "pay", "WxPayProperties"),
  "open": ("open", "open", "WxOpenProperties"),
  "store": ("store", "store", "WxStoreProperties"),
  "ma": ("miniapp-multi", "miniapp", "WxMaMultiProperties"),
}
BASE = "https://github.com/binarywang/WxJava/blob/develop/"


def require(condition, message):
  if not condition:
    raise ValueError(message)


def validate_links():
  @lru_cache(maxsize=None)
  def names(directory):
    return {entry.name for entry in directory.iterdir()}

  files = [Path("llms.txt"), *Path("skills").glob("wxjava*/SKILL.md"), *DOCS.rglob("*.md")]
  for page in files + [Path("README.md")]:
    text = page.read_text()
    if page == Path("README.md"):
      text = text.split("## AI 快速接入", 1)[1].split("## 特别赞助", 1)[0]
    for url in re.findall(r"\]\(([^)]+)\)", text):
      if url.startswith(BASE):
        target = Path(url[len(BASE):].split("#")[0])
      elif url.startswith("https://"):
        continue
      else:
        target = page if url.startswith("#") else page.parent / url.split("#")[0]
      require(target.exists(), f"{page}: missing {url}")
      # A case-insensitive checkout can open links that break on Linux and GitHub.
      part = Path(os.path.normpath(target))
      while part.name:
        require(part.name in names(part.parent), f"{page}: check spelling and case of {part.name} in {url}")
        part = part.parent
      if "#" in url:
        titles = re.findall(r"^#+ (.+)$", target.read_text(), re.M)
        anchors = [re.sub(r"[^\w -]", "", title.lower()).replace(" ", "-") for title in titles]
        require(url.split("#")[1] in anchors, f"{page}: bad anchor {url}")


def examples(work, cp):
  from templates import ALL_TEMPLATES, SINGLE_ACCOUNT_TEMPLATES, TEMPLATES, compose

  sources = []
  pages = sorted((DOCS / "scenarios").glob("*.md"))
  require(pages, "No scenarios")
  basics = (DOCS / "README.md").read_text()
  templates = (DOCS / "templates/README.md").read_text()
  quickstart = Path("README.md").read_text()
  for name in ALL_TEMPLATES:
    guide = f"scenarios/{name}.md"
    require(f"]({DOCS}/{guide})" in quickstart and f"]({guide})" in basics and f"](../{guide})" in templates,
            f"Template missing from root, AI or template README: {name}")
  tables = basics + (DOCS / "business.md").read_text()
  navigation = Path("llms.txt").read_text()
  for page in pages:
    require(f"]({page.relative_to(DOCS)})" in tables and f"]({BASE}{page})" in navigation,
            f"Scenario missing from documentation index or llms.txt: {page}")
    blocks = re.findall(r"^```java\n(.*?)^```$", page.read_text(), re.M | re.S)
    require(blocks, f"No Java example in {page}")
    for i, code in enumerate(blocks):
      literal = r'(?i)(?:secret|apiV3Key|accessToken|privateKey)\s*(?:=|\()\s*"[^"]+"'
      require(not re.search(literal, code) and "PRIVATE KEY-----" not in code,
              f"{page}: remove credential literals")
      source = work / f"{page.stem}-{i}.java"
      source.write_text(code)
      sources.append(source)
  subprocess.run(["javac", "-encoding", "UTF-8", "-proc:none", "-Xlint:deprecation",
                  "-Werror", "-cp", cp, "-d", work, *sources], check=True)
  print(f"{len(sources)} Java examples OK")
  configs = re.findall(r"^```yaml\n(.*?)^```$", (DOCS / "configuration.md").read_text(), re.M | re.S)
  require(len(configs) == len(MODULES), "Unexpected YAML block count")
  combined = compose(Path("."), SINGLE_ACCOUNT_TEMPLATES, "config")["files"][0]["content"]
  shared = work / "combined.yaml"
  shared.write_text(combined.replace("${WX_CP_AGENT_ID}", "123"), encoding="utf-8")
  template_modules = {item[0] for item in TEMPLATES.values()}
  for module, (_, package, name) in MODULES.items():
    matches = [s for s in configs if s.startswith(f"wx:\n  {module}:\n")]
    require(len(matches) == 1, f"Missing or duplicate config for {module}")
    for line in matches[0].splitlines():
      if ": " in line:
        optional_refund_url = module == "pay" and line == "    refund-notify-url: ${WX_PAY_REFUND_NOTIFY_URL:}"
        client = module in ("miniapp", "mp", "store") and line == "      http-client-type: HttpClient"
        require(optional_refund_url or client or
                re.fullmatch(r"(?:  ){2,}[a-z0-9-]+: (\$\{WX_[A-Z0-9_]+\}|true|false)", line),
                f"{module}: use environment placeholders")
    source = work / (module + ".yaml")
    source.write_text(matches[0].replace("${WX_CP_AGENT_ID}", "123"))
    properties = f"com.binarywang.spring.starter.wxjava.{package}.properties.{name}"
    subprocess.run(["java", "-cp", cp, "Bind", properties, "wx." + module, source], check=True)
    if module == "mp":
      readme = Path("spring-boot-starters/wx-java-mp-spring-boot-starter/README.md").read_text()
      proxy = work / "mp-proxy.yaml"
      guide = (DOCS / "scenarios/http-proxy.md").read_text()
      sample, = re.findall(r"^```yaml\n(.*?)^```$", guide, re.M | re.S)
      proxy.write_text(sample.replace("${WX_MP_PROXY_HOST}", "proxy.example.org").replace("${WX_MP_PROXY_PORT}", "8080"))
      subprocess.run(["java", "-cp", cp, "Bind", properties, "wx.mp", proxy, "proxy"], check=True)
      redis = work / "mp-redis.properties"
      keys = ("wx.mp.config-storage.type=", "wx.mp.config-storage.key-prefix=")
      settings = "\n".join(line.strip() for line in readme.splitlines() if line.strip().startswith(keys))
      guide = (DOCS / "scenarios/shared-redis.md").read_text()
      require(f"```properties\n{settings}\n```" in guide, "MP Redis settings differ from Starter README")
      redis.write_text(settings)
      subprocess.run(["java", "-cp", cp, "Bind", properties, "wx.mp", redis], check=True)
    if module == "ma":
      multi = compose(Path("."), ["multi-tenant"], "config")["files"][0]["content"]
      require(multi == matches[0], "ma: template configuration drift")
    elif module in template_modules:
      require(matches[0].removeprefix("wx:\n") in combined, f"{module}: template configuration drift")
      subprocess.run(["java", "-cp", cp, "Bind", properties, "wx." + module, shared], check=True)
    if module == "pay":
      for scenario, expected in (("pay-jsapi", "payment"), ("pay-native", "payment"), ("pay-h5", "payment"),
                                 ("pay-app", "payment"), ("pay-refund-notify", "refund"),
                                 ("pay-order-query", "none"), ("pay-refund-query", "none"),
                                 ("pay-profit-sharing-query", "none")):
        config = work / (scenario + ".yaml")
        config.write_text(compose(Path("."), [scenario], "config")["files"][0]["content"], encoding="utf-8")
        subprocess.run(["java", "-cp", cp, "Bind", properties, "wx.pay", config, expected], check=True)


def publish_index(source, dest):
  """Move the old tree into the temporary build directory before cleanup, keeping it available for rollback."""
  previous = source.parent / "previous"
  require(not dest.is_symlink() and (not dest.exists() or dest.is_dir()), "Invalid API index directory")
  if dest.exists():
    dest.rename(previous)
  try:
    source.rename(dest)
  except OSError:
    if previous.exists() and not dest.exists():
      previous.rename(dest)
    raise


def compiled_accessors(data, binary_name):
  """Read actual public instance accessor signatures, including Lombok output and overloads."""
  from compiled_injection import Reader, class_header
  from local_sdk import types

  reader = Reader(data)
  strings, _, flags, owner = class_header(reader)
  require(owner == binary_name.replace(".", "/").encode(), "Unexpected SDK class " + binary_name)
  if not flags & 0x0001:
    return None
  reader.take(2 * reader.number())  # interfaces
  methods = []
  for section in ("fields", "methods"):
    for _ in range(reader.number()):
      access = reader.number()
      name, descriptor = strings[reader.number()], strings[reader.number()]
      for _ in reader.attributes(strings):
        pass
      # ACC_PUBLIC, excluding static, bridge and synthetic members.
      if section != "methods" or not access & 0x0001 or access & (0x0008 | 0x0040 | 0x1000):
        continue
      if not re.fullmatch(rb"(get|is|set)[A-Z_$][\w$]*", name):
        continue
      params, result = descriptor.decode()[1:].split(")")
      arguments = types(params)
      if name.startswith(b"set"):
        if len(arguments) != 1:
          continue
      elif arguments or result == "V" or (name.startswith(b"is") and result not in ("Z", "Ljava/lang/Boolean;")):
        continue
      methods.append({"name": name.decode(), "parameters": arguments, "returnType": types(result)[0]})
  return sorted(methods, key=lambda row: (row["name"], row["parameters"]))


def index_accessors(folder, module, beans):
  count = 0
  for file in sorted((folder / "fields").glob("*.json")):
    classes = json.loads(file.read_text(encoding="utf-8"))
    source = Path(beans[file.stem])
    for name, row in classes.items():
      binary = file.stem + name[len(file.stem):].replace(".", "$")
      path = Path(module, "target/classes", binary.replace(".", "/") + ".class")
      if not path.is_file() or path.stat().st_mtime_ns < source.stat().st_mtime_ns:
        continue
      accessors = compiled_accessors(path.read_bytes(), binary)
      if accessors is not None:
        row["accessors"] = accessors
        count += len(accessors)
    file.write_text(json.dumps(classes, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
  return count


def index(work, cp, update, catalog_only=False):
  pom = ET.parse("pom.xml")
  modules = [m.text for m in pom.findall("./{*}modules/{*}module") if m.text.startswith("weixin-java-")]
  inputs = sorted(p for module in modules for p in Path(module, "src/main/java").rglob("*.java")
                  if p.name.endswith("Service.java") or
                  (not catalog_only and {"bean", "config"}.intersection(p.parts) and p.stem != "package-info"))
  manifest = work / "sources.txt"
  manifest.write_text("".join(f"{p}\n" for p in inputs), encoding="utf-8")
  output = work / "reference"
  runner = "ServiceCatalog" if catalog_only else "ApiIndex"
  subprocess.run(["java", "-cp", cp, runner, output, manifest], check=True)
  catalog = {}
  count = 0
  for file in sorted(output.glob("*/*.txt" if catalog_only else "*/*.json")):
    content = file.read_text(encoding="utf-8")
    if catalog_only:
      source = content
    else:
      data = json.loads(content)
      require(data["service"] == file.stem, f"Service name mismatch in {file}")
      source = data["source"]
      count += len(data["methods"])
    catalog.setdefault(file.parent.name, {})[file.stem] = source
  require(catalog and (catalog_only or count > 0), "Empty index")
  for page in (DOCS / "scenarios").glob("*.md"):
    for service in re.findall(r"^import ([\w.]+Service);", page.read_text(), re.M):
      require(any(service in entries for entries in catalog.values()), f"{page}: missing {service}")
  text = json.dumps(catalog, indent=2, ensure_ascii=False, sort_keys=True) + "\n"
  tracked = DOCS / "reference/modules.json"
  previous = tracked.read_text(encoding="utf-8") if tracked.is_file() else "{}"
  if previous != text:
    old = json.loads(previous)
    for module in sorted(set(old) | set(catalog)):
      before, after = old.get(module, {}), catalog.get(module, {})
      for service in sorted(set(before) | set(after)):
        if before.get(service) != after.get(service):
          change = "added" if service not in before else "removed" if service not in after else "moved"
          print(f"{change} {module} {service}")
  if update:
    tracked.write_text(text, encoding="utf-8")
  require(tracked.read_text(encoding="utf-8") == text,
          "Service catalog changed. Run python3 -B scripts/ai-docs/check.py --catalog-only --update")
  if catalog_only:
    print(f"{len(catalog)} modules, {sum(map(len, catalog.values()))} services in {tracked}")
    return
  from doctor import scan_deprecated_methods
  deprecated = {name: sorted(methods) for name, methods in scan_deprecated_methods(output).items()}
  (output / "deprecated-methods.json").write_text(json.dumps(deprecated, indent=2, sort_keys=True) + "\n",
                                                  encoding="utf-8")
  accessors = 0
  for module in catalog:
    root = Path(module, "src/main/java")
    beans = {".".join(p.relative_to(root).with_suffix("").parts): str(p)
             for p in sorted(root.rglob("*.java")) if {"bean", "config"}.intersection(p.parts) and p.stem != "package-info"}
    accessors += index_accessors(output / module, module, beans)
    (output / module / "beans.json").write_text(json.dumps(beans, indent=2) + "\n")
  (output / "modules.json").write_text(text)
  (output / "version.txt").write_text(pom.findtext("./{*}version") + "\n")
  dest = Path("target/ai-reference")
  publish_index(output, dest)
  print(f"{len(catalog)} modules, {sum(map(len, catalog.values()))} services, {count} methods, {accessors} accessors in {dest}")


def service_catalog(update):
  """Parse only Service.java declarations, leaving the full method and bean indexes untouched."""
  with tempfile.TemporaryDirectory() as directory:
    work = Path(directory)
    cp = directory
    if os.getenv("JAVA_HOME"):
      cp += os.pathsep + os.path.join(os.environ["JAVA_HOME"], "lib/tools.jar")
    subprocess.run(["javac", "-encoding", "UTF-8", "-proc:none", "-cp", cp, "-d", work,
                    TOOLS / "ServiceCatalog.java"], check=True)
    index(work, cp, update, catalog_only=True)


if __name__ == "__main__":
  parser = argparse.ArgumentParser()
  parser.add_argument("--update", action="store_true")
  parser.add_argument("--catalog-only", action="store_true", help="只校验或更新 Service 目录，保留已有方法和 Bean 索引")
  args = parser.parse_args()
  if args.catalog_only:
    try:
      service_catalog(args.update)
    except (OSError, ValueError, subprocess.CalledProcessError) as error:
      parser.error(str(error))
    raise SystemExit(0)
  validate_links()
  with tempfile.TemporaryDirectory(dir="target") as directory:
    work = Path(directory)
    paths = [str(work), os.path.join(os.environ["JAVA_HOME"], "lib/tools.jar")]
    for module, _, _ in MODULES.values():
      target = Path(f"spring-boot-starters/wx-java-{module}-spring-boot-starter/target")
      paths.extend([str(target / "classes"), (target / "ai-classpath.txt").read_text().strip()])
    cp = os.pathsep.join(dict.fromkeys(os.pathsep.join(paths).split(os.pathsep)))
    subprocess.run(["javac", "-proc:none", "-cp", cp, "-d", work, *TOOLS.glob("*.java")], check=True)
    examples(work, cp)
    tests = sorted((DOCS / "examples").glob("*/*Test.java"))
    require(tests, "No runnable examples")
    test_cp = cp + os.pathsep + Path("weixin-java-mp/target/ai-classpath.txt").read_text().strip()
    subprocess.run(["javac", "-encoding", "UTF-8", "-proc:none", "-Xlint:deprecation", "-Werror",
                    "-cp", test_cp, "-d", work, *sorted((DOCS / "examples").glob("*/*.java"))], check=True)
    subprocess.run(["java", "-cp", test_cp, "org.testng.TestNG", "-usedefaultlisteners", "false",
                    "-testclass", ",".join(test.stem for test in tests)], check=True)
    index(work, cp, args.update)
