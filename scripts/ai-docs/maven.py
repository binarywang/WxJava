"""Read Maven declarations within a project snapshot. Never invoke a model builder or resolve artifacts."""
import os
from pathlib import Path
import re
import xml.etree.ElementTree as ET


CI_VERSION = re.compile(r"(?:[\w.+-]|\$\{(?:revision|sha1|changelist)\})+")


def read_pom(path):
  pom = ET.fromstring(path.read_text(encoding="utf-8"))
  for node in pom.iter():
    node.tag = node.tag.split("}")[-1]
  return pom


def local_parents(path, poms):
  """Match raw parent coordinates within scanned POMs, including Maven CI-friendly versions."""
  parents = []
  seen = {path}
  while len(parents) < 16:
    ref = poms[path].find("parent")
    if ref is None:
      break
    relative = ref.findtext("relativePath", "../pom.xml").strip()
    if not relative or Path(relative).is_absolute() or "$" in relative:
      break
    candidate = Path(os.path.normpath(path.parent / relative))
    if candidate not in poms:
      candidate = candidate / "pom.xml"
    parent = poms.get(candidate)
    if parent is None:
      break
    if candidate in seen:
      return []
    for key in ("groupId", "artifactId", "version"):
      expected = ref.findtext(key, "").strip()
      actual = parent.findtext(key)
      if actual is None and key != "artifactId":
        actual = parent.findtext("parent/" + key)
      if not expected or expected != (actual or "").strip():
        return parents
      # Compare identical expressions only. Never substitute CLI, environment or settings values.
      if "$" in expected and (key != "version" or not CI_VERSION.fullmatch(expected)):
        return parents
    parents.append(candidate)
    seen.add(candidate)
    path = candidate
  return parents


def declarations(poms, exercise=False):
  """Merge literal declarations from parent to child, then apply dependency management."""
  props = {node.tag: (node.text or "").strip() for pom in poms for node in pom.findall("properties/*")}
  # Even inherited dependency management is interpolated against the consuming module.
  module = poms[-1]
  props["project.version"] = module.findtext("version", module.findtext("parent/version", "")).strip()

  def resolve(value):
    value = value.strip()
    for _ in range(16):
      match = re.search(r"\$\{([^{}]+)\}", value)
      if not match:
        return value
      replacement = props.get(match[1])
      if replacement is None or (not replacement and match[1] not in ("sha1", "changelist")):
        return ""
      if len(value) + len(replacement) > 512:
        return ""
      value = value[:match.start()] + replacement + value[match.end():]
    return ""

  java = next((resolve(props[k]) for k in ("maven.compiler.release", "maven.compiler.target",
                                           "java.version", "maven.compiler.source") if k in props), "")

  def entries(section):
    for pom in poms:
      for node in pom.findall(section + "dependencies/dependency"):
        key = tuple(node.findtext(name, default).strip() for name, default in
                    (("groupId", ""), ("artifactId", ""), ("type", "jar"), ("classifier", "")))
        fields = {name: resolve(node.findtext(name)) for name in ("version", "scope") if node.find(name) is not None}
        yield key, fields

  def merged(rows):
    result = {}
    for key, fields in rows:
      result.setdefault(key, {}).update(fields)
    return result

  managed = merged(entries("dependencyManagement/"))
  dependencies = []
  if not exercise:
    for pom in reversed(poms):
      parent = pom.find("parent")
      if parent is not None and parent.findtext("groupId", "").strip() == "org.springframework.boot":
        dependencies.append(("org.springframework.boot", parent.findtext("artifactId", "").strip(),
                             resolve(parent.findtext("version", "")), "compile"))
    for (group, name, kind, classifier), fields in managed.items():
      if (name in ("wx-java-bom", "spring-boot-dependencies") and kind == "pom"
          and not classifier and fields.get("scope") == "import"):
        dependencies.append((group, name, fields.get("version", ""), "import"))
  direct = entries("")
  for key, fields in (direct if exercise else merged(direct).items()):
    group, name, kind, classifier = key
    defaults = managed.get(key, {})
    scope = fields.get("scope", defaults.get("scope", "compile"))
    if kind != "jar" or classifier or scope == "import" or (exercise and scope != "compile"):
      continue
    version = fields.get("version", "" if exercise else defaults.get("version", ""))
    dependencies.append((group, name, version, scope))
  return java, dependencies
