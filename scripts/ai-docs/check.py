"""Run from the checkout root after check.sh has built the Maven classpaths."""
import argparse
import json
import os
from pathlib import Path
import re
import shutil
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
      if "#" in url:
        titles = re.findall(r"^#+ (.+)$", target.read_text(), re.M)
        anchors = [re.sub(r"[^\w -]", "", title.lower()).replace(" ", "-") for title in titles]
        require(url.split("#")[1] in anchors, f"{page}: bad anchor {url}")


def examples(work, cp):
  sources = []
  pages = sorted((DOCS / "scenarios").glob("*.md"))
  require(pages, "No scenarios")
  tables = (DOCS / "README.md").read_text() + (DOCS / "business.md").read_text()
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
  for module, (_, package, name) in MODULES.items():
    matches = [s for s in configs if s.startswith(f"wx:\n  {module}:\n")]
    require(len(matches) == 1, f"Missing or duplicate config for {module}")
    for line in matches[0].splitlines():
      if ": " in line:
        require(re.fullmatch(r"(?:  ){2,}[a-z0-9-]+: (\$\{WX_[A-Z0-9_]+\}|true|false)", line),
                f"{module}: use environment placeholders")
    source = work / (module + ".yaml")
    source.write_text(matches[0].replace("${WX_CP_AGENT_ID}", "123"))
    properties = f"com.binarywang.spring.starter.wxjava.{package}.properties.{name}"
    subprocess.run(["java", "-cp", cp, "Bind", properties, "wx." + module, source], check=True)


def index(work, cp, update):
  pom = ET.parse("pom.xml")
  modules = [m.text for m in pom.findall("./{*}modules/{*}module") if m.text.startswith("weixin-java-")]
  inputs = sorted(p for module in modules for p in Path(module, "src/main/java").rglob("*.java")
                  if p.name.endswith("Service.java") or ("bean" in p.parts and p.stem != "package-info"))
  manifest = work / "sources.txt"
  manifest.write_text("".join(f"{p}\n" for p in inputs))
  output = work / "reference"
  subprocess.run(["java", "-cp", cp, "ApiIndex", output, manifest], check=True)
  catalog = {}
  count = 0
  for file in sorted(output.glob("*/*.json")):
    data = json.loads(file.read_text())
    catalog.setdefault(file.parent.name, {})[data["service"]] = data["source"]
    count += len(data["methods"])
  require(count > 0, "Empty index")
  for page in (DOCS / "scenarios").glob("*.md"):
    for service in re.findall(r"^import ([\w.]+Service);", page.read_text(), re.M):
      require(any(service in entries for entries in catalog.values()), f"{page}: missing {service}")
  text = json.dumps(catalog, indent=2, ensure_ascii=False) + "\n"
  tracked = DOCS / "reference/modules.json"
  if update:
    tracked.write_text(text)
  require(tracked.read_text() == text, "Service catalog changed. Run scripts/ai-docs/check.sh --update")
  for module in catalog:
    root = Path(module, "src/main/java")
    beans = {".".join(p.relative_to(root).with_suffix("").parts): str(p)
             for p in sorted(root.rglob("*.java")) if "bean" in p.parts and p.stem != "package-info"}
    (output / module / "beans.json").write_text(json.dumps(beans, indent=2) + "\n")
  (output / "modules.json").write_text(text)
  (output / "version.txt").write_text(pom.findtext("./{*}version") + "\n")
  dest = Path("target/ai-reference")
  if dest.exists():
    shutil.rmtree(dest)
  output.rename(dest)
  print(f"{len(catalog)} modules, {sum(map(len, catalog.values()))} services, {count} methods in {dest}")


if __name__ == "__main__":
  parser = argparse.ArgumentParser()
  parser.add_argument("--update", action="store_true")
  args = parser.parse_args()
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
