"""Read declared configuration only. Never load build plugins or print property values."""
import json
import os
from pathlib import Path
import re
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[2]
BUILDS = {"pom.xml", "build.gradle", "build.gradle.kts"}
SKIP = {"build", "target", "out", "node_modules", "vendor"}
ARTIFACT = re.compile(r"(?:weixin-java-([a-z]+)|wx-java-([a-z]+(?:-tp)?)(-multi)?-(spring-boot-starter|solon-plugin))$")
SERVICES = {"miniapp": "WxMa", "mp": "WxMp", "cp": "WxCp", "pay": "WxPay",
            "store": "WxStore", "open": "WxOpen", "channel": "WxChannel"}


def files(root, exclude=()):
  for folder, dirs, names in os.walk(root):
    parent = Path(folder)
    dirs[:] = sorted(d for d in dirs if d not in SKIP and not d.startswith(".")
                     and parent / d not in exclude and not (parent / d).is_symlink())
    for name in sorted(names):
      path = parent / name
      if path.is_file() and not path.is_symlink():
        yield path


def owner_build(file, builds):
  """Choose the closest selected build for project-relative source paths."""
  return next(builds[parent] for parent in Path(file).parents if parent in builds)


GRADLE_TOKEN = re.compile(
  r"""//[^\n]*|/\*.*?(?:\*/|\Z)|('{3}|"{3}).*?(?:\1|\Z)|"(?:\\.|[^"\\])*"|'(?:\\.|[^'\\])*'""", re.S)
GRADLE_CONFIGS = r"implementation|api|compile|compileOnly|compileOnlyApi|runtimeOnly|runtime"
GRADLE_SCOPE = re.compile(
  rf"""\b(?:(?P<direct>{GRADLE_CONFIGS})\b\s*\(?|add\s*\(\s*["'](?P<add>{GRADLE_CONFIGS})["']\s*,)"""
  r"\s*(?:(?P<bom>enforcedPlatform|platform)\s*\(\s*)?$")


def gradle_declarations(text):
  """Keep quoted URLs intact and match coordinates only at direct dependency calls."""
  text = GRADLE_TOKEN.sub(lambda m: " " if m[0].startswith("/") or m[1] else m[0], text)
  declarations = []
  for literal in GRADLE_TOKEN.finditer(text):
    coordinate = re.fullmatch(r"([\w.]+):([\w.-]+)(?::([^'\"\n]*))?", literal[0][1:-1])
    if not coordinate:
      continue
    prefix = text[max(0, literal.start() - 256):literal.start()]
    scope = GRADLE_SCOPE.search(prefix)
    if scope and (not scope["bom"] or coordinate[2] in ("wx-java-bom", "spring-boot-dependencies")):
      declarations.append((scope["direct"] or scope["add"], coordinate[1], coordinate[2], coordinate[3] or ""))
  return text, declarations


def dependencies(path, *, exercise=False, runtime_only=None):
  text = path.read_text(encoding="utf-8")
  dependencies = []

  def runtime(group, artifact):
    if runtime_only is not None and group == "com.github.binarywang" and ARTIFACT.fullmatch(artifact):
      runtime_only.add(artifact)

  if path.name == "pom.xml":
    pom = ET.fromstring(text)
    for node in pom.iter():
      node.tag = node.tag.split("}")[-1]
    props = {node.tag: (node.text or "").strip() for node in pom.findall("properties/*")}

    def resolve(value):
      return re.sub(r"\$\{([^}]+)\}", lambda m: props.get(m[1], ""), value.strip())

    java = next((resolve(props[k]) for k in ("maven.compiler.release", "maven.compiler.target",
                                             "java.version", "maven.compiler.source") if k in props), "")
    managed = pom.findall("dependencyManagement/dependencies/dependency")
    direct = pom.findall("dependencies/dependency")
    for node in (direct if exercise else pom.findall("parent") + direct + managed):
      artifact = node.findtext("artifactId", "").strip()
      group = node.findtext("groupId", "").strip()
      scope = resolve(node.findtext("scope", "compile"))
      if scope == "runtime":
        if node in direct:
          runtime(group, artifact)
        continue
      if scope == "test" or (exercise and (scope != "compile" or node.findtext("type", "jar").strip() != "jar")):
        continue
      if node in managed and artifact not in (
          "wx-java-bom", "spring-boot-dependencies"):
        continue
      dependencies.append((group, artifact, resolve(node.findtext("version") or "")))
  else:
    text, declarations = gradle_declarations(text)
    match = re.search(r'(?:sourceCompatibility|JavaLanguageVersion.of|jvmToolchain)\s*[=(]\s*["\x27]?(?:JavaVersion.VERSION_)?([\d_.]+)', text)
    java = match[1].replace("_", ".") if match else ""
    for scope, group, artifact, version in declarations:
      if scope in ("runtime", "runtimeOnly"):
        runtime(group, artifact)
      elif not exercise or scope == "implementation":
        dependencies.append((group, artifact, version))
    boot = re.search(r"""["']org.springframework.boot["']\)?\s+version\s*["']([\w.-]+)["']""", text)
    if boot:
      dependencies.append(("org.springframework.boot", "spring-boot", boot[1]))
  return java, dependencies


def config_keys(path):
  yield from configuration_keys(path.read_text(encoding="utf-8").splitlines())


def configuration_keys(lines):
  stack = []
  for number, line in enumerate(lines, 1):
    if line.strip() == "---":
      stack.clear()
    match = re.match(r"^( *)([\w.-]+)\s*[:=]", line)
    if not match:
      continue
    depth = len(match[1])
    while stack and stack[-1][0] >= depth:
      stack.pop()
    stack.append((depth, match[2]))
    yield ".".join(item[1] for item in stack), number


def deprecations(root=ROOT):
  api = root / "api"
  if not api.exists():
    api = root / "target/ai-reference"
  if not (api / "version.txt").is_file():
    return None, {}
  result = {}
  for file in api.glob("*/*Service.json"):
    service = json.loads(file.read_text(encoding="utf-8"))
    methods = service["methods"]
    live = {m["name"] for m in methods if not m["deprecated"]}
    names = {m["name"] for m in methods if m["deprecated"]} - live
    if names:
      result[service["service"].split(".")[-1]] = names
  return (api / "version.txt").read_text().strip(), result


def inspect_module(build, sources, deprecated, root):
  findings = []

  def report(code, file=build, line=None, detail=None):
    findings.append(dict(code=code, file=file.relative_to(root).as_posix(), line=line, detail=detail))

  runtime_only = set()
  try:
    java, deps = dependencies(build, runtime_only=runtime_only)
  except (ET.ParseError, UnicodeError):
    report("unreadable_build")
    java, deps = "", []
  frameworks = {}
  artifacts = []
  versions = set()
  modes = {}
  for group, name, version in deps:
    version = version if re.fullmatch(r"\d[\w.+-]*", version) else None
    if group == "org.springframework.boot":
      frameworks["spring-boot"] = frameworks.get("spring-boot") or version
    elif group == "org.noear" and name.startswith("solon"):
      frameworks["solon"] = frameworks.get("solon") or version
    if group != "com.github.binarywang":
      continue
    match = ARTIFACT.fullmatch(name)
    if not match and name != "wx-java-bom":
      continue
    if version:
      versions.add(version)
    artifacts.append({"artifact": name, "version": version})
    if match:
      module = match[1] or match[2]
      mode = "sdk" if match[1] else ("multi" if match[3] else "single")
      modes.setdefault(module, set()).add(mode)
      if match[4]:
        frameworks.setdefault(match[4].replace("-starter", "").replace("-plugin", ""), None)
  for artifact in sorted(runtime_only - {item["artifact"] for item in artifacts}):
    report("runtime_only_dependency", detail=artifact)
  if len(versions) > 1:
    report("mixed_declared_versions")
  for module, kinds in modes.items():
    if {"single", "multi"} <= kinds:
      report("mixed_account_modes", detail=module)
  constructors = {prefix + "ServiceImpl": module for module, prefix in SERVICES.items()
                  if modes.get(module, set()) - {"sdk"}}
  keys = []
  for path in sources:
    try:
      if path.suffix != ".java":
        keys.extend((key, path, line) for key, line in config_keys(path))
        continue
      text = path.read_text(encoding="utf-8")
    except UnicodeError:
      report("unreadable_source", path)
      continue
    text = re.sub(r'//[^\n]*|/\*[\s\S]*?\*/|"(?:\\.|[^"\\])*"', lambda m: "\n" * m[0].count("\n"), text)
    for match in re.finditer(r"\bnew\s+(?:[\w.]+\.)?(Wx\w+ServiceImpl)\s*\(", text):
      if match[1] in constructors:
        report("manual_service_with_starter", path, text.count("\n", 0, match.start()) + 1, match[1])
    if "WxMaService" in text:
      for call in re.finditer(r"\.getUserService\(\)\s*\.\s*(\w+)\s*\(", text):
        if call[1] in deprecated.get("WxMaUserService", set()):
          report("deprecated_in_index", path, text.count("\n", 0, call.start()) + 1, "WxMaUserService." + call[1])
    for service, names in deprecated.items():
      if service not in text:
        continue
      for var in re.findall(r"\b" + service + r"\s+(\w+)\b", text):
        for call in re.finditer(r"\b" + var + r"\s*\.\s*(\w+)\s*\(", text):
          if call[1] in names:
            report("deprecated_in_index", path, text.count("\n", 0, call.start()) + 1, service + "." + call[1])
  for mode, expected, other in [("single", "wx.miniapp.", "wx.ma."), ("multi", "wx.ma.", "wx.miniapp.")]:
    if modes.get("miniapp", set()) - {"sdk"} == {mode}:
      for key, path, line in keys:
        if key.startswith(other):
          report("miniapp_prefix_mismatch", path, line, expected)
          break
  return {"build": build.relative_to(root).as_posix(), "java": java if re.fullmatch(r"[0-9.]+", java) else None,
          "frameworks": frameworks, "dependencies": artifacts,
          "modules": {m: sorted(v) for m, v in modes.items()}, "findings": findings}


def diagnose(root, index_root=ROOT):
  root = root.expanduser().resolve()
  if not root.is_dir():
    raise ValueError("项目目录不存在")
  version, deprecated = deprecations(index_root)
  builds = []
  candidates = []
  sources = {}
  for path in files(root):
    if path.name in BUILDS:
      builds.append(path)
    elif path.suffix == ".java" or re.fullmatch(r"(application|app)(-[\w.-]+)?\.(properties|ya?ml)", path.name):
      if "test" in path.relative_to(root).parts:
        continue
      candidates.append(path)
  folders = {build.parent for build in builds}
  for path in candidates:
    for parent in path.parents:
      if parent in folders:
        sources.setdefault(parent, []).append(path)
        break
  if not builds:
    raise ValueError("未找到 Maven 或 Gradle 构建文件")
  return {"analysis": "declared-only", "indexVersion": version,
          "projects": [inspect_module(p, sources.get(p.parent, []), deprecated, root) for p in builds]}
