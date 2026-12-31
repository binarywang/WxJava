"""Read declared configuration only. Never load build plugins or print property values."""
from bisect import bisect_left
import json
import os
from pathlib import Path
import re
import time
import xml.etree.ElementTree as ET

if __package__:
  from .gradle_catalog import GradleCatalog
  from .maven import declarations as maven_declarations, local_parents, read_pom
else:
  from gradle_catalog import GradleCatalog
  from maven import declarations as maven_declarations, local_parents, read_pom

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


def auxiliary_source(parts):
  """Recognize benchmark and fixture roots relative to the owning build, never Java package names."""
  return (parts[0] in ("benchmark", "benchmarks")
          or parts[:2] in (("src", "testFixtures"), ("src", "jmh")))


def owner_build(file, builds):
  """Choose the closest selected build for project-relative source paths."""
  return next(builds[parent] for parent in Path(file).parents if parent in builds)


GRADLE_TOKEN = re.compile(
  r"""//[^\n]*|/\*.*?(?:\*/|\Z)|('{3}|"{3}).*?(?:\1|\Z)|"(?:\\.|[^"\\])*"|'(?:\\.|[^'\\])*'""", re.S)
GRADLE_ARGUMENT = re.compile(GRADLE_TOKEN.pattern + r"|[{}]|(?<![\w.$])libs(?:\.[a-zA-Z]\w*)+", re.S)
GRADLE_CONFIGS = r"implementation|api|compile|compileOnly|compileOnlyApi|runtimeOnly|runtime"
GRADLE_SCOPE = re.compile(
  rf"""\b(?:(?P<direct>{GRADLE_CONFIGS})\b\s*\(?|add\s*\(\s*["'](?P<add>{GRADLE_CONFIGS})["']\s*,)"""
  r"\s*(?:(?P<bom>enforcedPlatform|platform)\s*\(\s*)?$")
PLUGIN_VERSION = re.compile(
  r"""\s*\)?\s*version\b\s*\(?\s*(?:(["'])([^'"\n]*)\1|[\w.$]+(?:\(\))?)""")


def active_plugin_version(suffix):
  """None means not applied here. An empty version can be inherited or computed by Gradle."""
  version = PLUGIN_VERSION.match(suffix)
  if re.match(r"\s*\)?\s*apply\s*\(?\s*false\b", suffix[version.end() if version else 0:]):
    return None
  return version[2] if version and version[2] else ""


def gradle_declarations(text, catalog=None):
  """Keep quoted URLs intact and match coordinates only at direct dependency calls."""
  text = GRADLE_TOKEN.sub(lambda m: " " if m[0].startswith("/") or m[1] else m[0], text)
  declarations = []
  plugins = []
  constraint_depth = 0
  for literal in GRADLE_ARGUMENT.finditer(text):
    prefix = text[max(0, literal.start() - 256):literal.start()]
    # The same configuration calls inside constraints { ... } only restrict versions.
    # Count nested closures, ignoring braces inside comments and quoted values.
    if literal[0] == "{":
      if constraint_depth or re.search(r"\bconstraints\s*(?:\(\s*\))?\s*$", prefix):
        constraint_depth += 1
      continue
    if literal[0] == "}":
      constraint_depth = max(0, constraint_depth - 1)
      continue
    if literal[0] in ('"org.springframework.boot"', "'org.springframework.boot'"):
      if re.search(r"\bid\s*\(?\s*$", prefix):
        version = active_plugin_version(text[literal.end():literal.end() + 256])
        if version is not None:
          plugins.append(("plugin", "org.springframework.boot", "spring-boot", version))
      elif re.search(r"\bapply\s*\(?\s*plugin\s*[:=]\s*$", prefix):
        plugins.append(("plugin", "org.springframework.boot", "spring-boot", ""))
      continue
    scope = GRADLE_SCOPE.search(prefix)
    if literal[0].startswith("libs."):
      if not catalog:
        continue
      if literal[0].startswith("libs.plugins."):
        suffix = text[literal.end():literal.end() + 256]
        if re.search(r"\balias\s*\(?\s*$", prefix) and active_plugin_version(suffix) is not None:
          plugins.extend(("plugin", *row) for row in catalog.resolve(literal[0]))
        continue
      if not scope:
        continue
      rows = catalog.resolve(literal[0])
    else:
      coordinate = re.fullmatch(r"([\w.]+):([\w.-]+)(?::([^'\"\n]*))?", literal[0][1:-1])
      if not scope or not coordinate:
        continue
      rows = [coordinate.groups("")]
    constraint = constraint_depth or (scope["add"] and re.search(r"\bconstraints\s*\.\s*$", prefix[:scope.start()]))
    for group, artifact, version in rows:
      if not scope["bom"] or artifact in ("wx-java-bom", "spring-boot-dependencies"):
        kind = "constraint" if constraint else scope["direct"] or scope["add"]
        declarations.append((kind, group, artifact, version))
  return text, declarations + plugins


def dependencies(path, *, exercise=False, runtime_only=None, compile_only=None, constraints=None,
                 runtime_versions=None, poms=None, catalog=None):
  dependencies = []
  regular = set()

  maven = path.name == "pom.xml"
  if maven:
    java, rows = maven_declarations([read_pom(path)] if exercise or poms is None else poms, exercise)
  else:
    text, declarations = gradle_declarations(path.read_text(encoding="utf-8"), catalog)
    match = re.search(r'(?:sourceCompatibility|JavaLanguageVersion.of|jvmToolchain)\s*[=(]\s*["\x27]?(?:JavaVersion.VERSION_)?([\d_.]+)', text)
    java = match[1].replace("_", ".") if match else ""
    rows = ((group, artifact, version, scope) for scope, group, artifact, version in declarations)
  for group, artifact, version, scope in rows:
    wxjava = group == "com.github.binarywang" and ARTIFACT.fullmatch(artifact)
    if maven and scope not in ("compile", "provided", "system", "import", "runtime"):
      continue
    if scope in ("constraint", "runtime", "runtimeOnly"):
      target = constraints if scope == "constraint" else runtime_only
      if wxjava and target is not None:
        target.add(artifact)
      if wxjava and scope != "constraint" and runtime_versions is not None and fixed_version(version):
        runtime_versions.setdefault(artifact, set()).add(version)
      continue
    if not maven and exercise and scope not in ("implementation", "plugin"):
      continue
    dependencies.append((group, artifact, version))
    if wxjava and compile_only is not None:
      if scope in ("provided", "compileOnly", "compileOnlyApi"):
        compile_only.add(artifact)
      else:
        regular.add(artifact)
  if compile_only is not None:
    compile_only.difference_update(regular)
  return java, dependencies


def fixed_version(value):
  return bool(value and re.fullmatch(r"\d+\.\d+\.\d+(?:\.B)?", value))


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


def guide_placeholders(example):
  """Yield only simple WX placeholders and empty-default flags from guide YAML."""
  lines = example.splitlines()
  for key, number in configuration_keys(lines):
    value = lines[number - 1].partition(":")[2].strip()
    match = re.fullmatch(r"\$\{(WX_[A-Z0-9_]+)(:)?\}", value)
    if match:
      yield key, match[1], bool(match[2])


def configuration_entries(path, *, skip_sequences=False):
  """Read simple local scalars. None marks an indented continuation. Never report values."""
  lines = path.read_text(encoding="utf-8").splitlines()
  properties = list(configuration_keys(lines))
  boundaries = [n for n, row in enumerate(lines, 1) if re.fullmatch(r"[#!]?---(?:\s+#.*)?", row.strip())]
  conditional = ("-" in path.stem or bool(boundaries)
                 or any(re.sub("[-_]", "", prop.lower()) in ("spring.profiles", "spring.config.activate.onprofile")
                        for prop, _ in properties))
  sequence_lines = set()
  if skip_sequences and path.suffix != ".properties":
    sequence_indent = None
    for pos, row in enumerate(lines, 1):
      if not row.strip() or row.lstrip().startswith("#"):
        continue
      indent = len(row) - len(row.lstrip())
      if sequence_indent is not None and indent <= sequence_indent:
        sequence_indent = None
      if sequence_indent is None and row.lstrip().startswith("- "):
        sequence_indent = indent
      if sequence_indent is not None:
        sequence_lines.add(pos)
  for prop, number in properties:
    if number in sequence_lines:
      continue
    value = re.split("[:=]", lines[number - 1], maxsplit=1)[1].strip()
    if path.suffix != ".properties":
      value = re.split(r"(?:^|\s+)#", value, maxsplit=1)[0].strip()
      if not value:
        # An indented block can contain a mapping or a scalar on the next line.
        indent = len(lines[number - 1]) - len(lines[number - 1].lstrip())
        for index in range(number, len(lines)):
          following = lines[index]
          if not following.strip() or following.lstrip().startswith("#"):
            continue
          if len(following) - len(following.lstrip()) > indent:
            value = None
          break
      elif value in ("~", "null", "Null", "NULL"):
        value = ""
      elif len(value) >= 2 and value[0] in "\"'" and value[0] == value[-1]:
        value = value[1:-1]
    yield (re.sub("[-_]", "", prop.lower()), number, value, "profile" if conditional else "project",
           bisect_left(boundaries, number))


def scan_deprecated_methods(api):
  result = {}
  for file in sorted(api.glob("*/*Service.json")):
    service = json.loads(file.read_text(encoding="utf-8"))
    methods = service["methods"]
    live = {m["name"] for m in methods if not m["deprecated"]}
    names = {m["name"] for m in methods if m["deprecated"]} - live
    if names:
      result[service["service"].split(".")[-1]] = names
  return result


def deprecated_methods(api):
  summary = api / "deprecated-methods.json"
  if not summary.is_file():
    return scan_deprecated_methods(api)
  data = json.loads(summary.read_text(encoding="utf-8"))
  if not isinstance(data, dict) or any(
      not re.fullmatch(r"[\w$]+Service", service) or not isinstance(names, list)
      or not all(isinstance(name, str) for name in names) for service, names in data.items()):
    raise ValueError("弃用方法索引格式错误，请重新生成或解压同版文档包")
  return {service: set(names) for service, names in data.items()}


def read_index(root, load=None):
  """Read one published index, even when check.py replaces it with the same SDK version."""
  packaged = root / "api/version.txt"
  marker = packaged if packaged.is_file() else root / "target/ai-reference/version.txt"
  if not marker.parent.parent.is_dir():
    return None, {}
  seen = False
  for attempt in range(3):
    if attempt:
      # Give the publisher a chance to finish the two directory renames.
      time.sleep(0.01)
    try:
      with marker.open(encoding="utf-8") as stream:
        seen = True
        version = stream.read().strip()
        data = load(marker.parent) if load else {}
        if os.path.samestat(os.fstat(stream.fileno()), marker.stat()):
          return version, data
    except FileNotFoundError:
      # The previous directory may have moved between glob and read_text.
      continue
  if not seen:
    return None, {}
  raise ValueError("读取期间 API 索引发生变化，请在索引生成完成后重试")


def deprecations(root=ROOT):
  return read_index(root, deprecated_methods)


def index_version(root):
  return read_index(root)[0]


def inspect_module(build, sources, deprecated, root, poms, catalogs):
  findings = []

  def report(code, file=build, line=None, detail=None):
    findings.append(dict(code=code, file=file.relative_to(root).as_posix(), line=line, detail=detail))

  runtime_only = set()
  compile_only = set()
  constraints = set()
  runtime_versions = {}
  parents = local_parents(build, poms) if poms.get(build) is not None else []
  catalog = GradleCatalog(build, root, catalogs) if build not in poms else None
  java, deps = "", []
  if build in poms and poms[build] is None:
    report("unreadable_build")
  else:
    chain = [poms[path] for path in reversed([build] + parents)] if build in poms else None
    try:
      java, deps = dependencies(build, runtime_only=runtime_only, compile_only=compile_only,
                                constraints=constraints, runtime_versions=runtime_versions, poms=chain, catalog=catalog)
    except (UnicodeError, OSError):
      report("unreadable_build")
  frameworks = {}
  if catalog and catalog.problem:
    report("unresolved_gradle_catalog", detail=catalog.problem)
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
  declared = {item["artifact"] for item in artifacts}
  for artifact in sorted(runtime_only - declared):
    report("runtime_only_dependency", detail=artifact)
  for artifact in sorted(compile_only - runtime_only):
    report("compile_only_dependency", detail=artifact)
  for artifact in sorted(constraints - declared - runtime_only):
    report("gradle_constraint_only", detail=artifact)
  for artifact in sorted(runtime_versions.keys() & declared):
    # Compare explicit requests for the same coordinate. Gradle may still reconcile them during resolution.
    compiled = {item["version"] for item in artifacts if item["artifact"] == artifact and fixed_version(item["version"])}
    if compiled and len(compiled | runtime_versions[artifact]) > 1:
      report("runtime_version_mismatch", detail=artifact)
  if len(versions) > 1:
    report("mixed_declared_versions")
  for module, kinds in modes.items():
    if {"single", "multi"} <= kinds:
      report("mixed_account_modes", detail=module)
  constructors = {prefix + "ServiceImpl": module for module, prefix in SERVICES.items()
                  if modes.get(module, set()) - {"sdk"}}
  keys = []
  bean_names = set()
  service_types = {prefix + "Service" for prefix in SERVICES.values()}
  for path in sources:
    try:
      if path.suffix != ".java":
        seen = set()
        for key, line, value, _, document in configuration_entries(path, skip_sequences=True):
          keys.append((key, path, line))
          if value is None or not key.startswith(("wx.", "wxjava.", "weixin.")):
            continue
          if (document, key) in seen:
            report("duplicate_wx_property", path, line)
          seen.add((document, key))
        continue
      text = path.read_text(encoding="utf-8")
    except (UnicodeError, OSError):
      report("unreadable_source", path)
      continue
    text = re.sub(r'//[^\n]*|/\*[\s\S]*?\*/|"(?:\\.|[^"\\])*"', lambda m: ('""' if m[0].startswith('"') else " ") + "\n" * m[0].count("\n"), text)
    # Only unnamed @Bean methods derive the bean name from their method name.
    for bean in re.finditer(r"@(?:org\.springframework\.context\.annotation\.)?Bean\b(?:\s*\(\s*\))?\s+"
                            r"(?:(?:public|protected|private|static|final)\s+)*(?:[\w.]+\.)?(Wx\w+Service)\s+(\w+)\s*\(", text):
      if bean[1] in service_types:
        if bean[2] in bean_names:
          report("duplicate_wx_bean", path, text.count("\n", 0, bean.start()) + 1, bean[1])
        bean_names.add(bean[2])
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
  mp_aes = any(re.sub("[-_]", "", key.lower()) == "wx.mp.aeskey" for key, _, _ in keys)
  return {**({"mpAesKeyDeclared": True} if mp_aes else {}),
          "build": build.relative_to(root).as_posix(), "java": java if re.fullmatch(r"[0-9.]+", java) else None,
          **({"mavenParents": [p.relative_to(root).as_posix() for p in parents]} if parents else {}),
          **({"gradleCatalog": catalog.path.relative_to(root).as_posix()} if catalog and catalog.path else {}),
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
        if not auxiliary_source(path.relative_to(parent).parts):
          sources.setdefault(parent, []).append(path)
        break
  if not builds:
    raise ValueError("未找到 Maven 或 Gradle 构建文件")
  poms = {}
  for build in builds:
    if build.name == "pom.xml":
      try:
        poms[build] = read_pom(build)
      except (ET.ParseError, UnicodeError, OSError):
        poms[build] = None
  catalogs = {}
  return {"analysis": "declared-only", "indexVersion": version,
          "projects": [inspect_module(p, sources.get(p.parent, []), deprecated, root, poms, catalogs) for p in builds]}
