"""Resolve referenced entries in the default Gradle version catalog without evaluating build files."""
import re

try:
  import tomllib as toml
except ImportError:
  try:
    import tomli as toml
  except ImportError:
    toml = None


def read_catalog(path):
  if path.parent.is_symlink() or path.is_symlink() or not path.is_file():
    return {}, "missing"
  if toml is None:
    return {}, "reader"
  try:
    with path.open("rb") as stream:
      data = toml.load(stream)
    tables = {}
    for section in ("libraries", "bundles", "plugins", "versions"):
      table = data.get(section, {})
      if not isinstance(table, dict):
        return {}, "invalid"
      if section != "versions":
        normalized = {re.sub(r"[-_]", ".", key): value for key, value in table.items()}
        if len(normalized) != len(table):
          return {}, "invalid"
        table = normalized
      tables[section] = table
    return tables, None
  except (OSError, ValueError, RecursionError):
    return {}, "invalid"


SETTINGS = ("settings.gradle", "settings.gradle.kts")


def gradle_directories(build, root):
  """Walk from the module to its nearest settings file, bounded by the supplied project."""
  build.relative_to(root)
  folders = []
  for folder in build.parents:
    folders.append(folder)
    if folder == root or any((folder / name).is_symlink() or (folder / name).is_file() for name in SETTINGS):
      break
  return folders


class GradleCatalog:
  def __init__(self, build, root, cache):
    self.build = build
    self.root = root
    self.cache = cache
    self.path = None
    self.problem = None

  def load(self):
    folder = gradle_directories(self.build, self.root)[-1]
    self.path = folder / "gradle/libs.versions.toml"
    if self.path not in self.cache:
      self.cache[self.path] = read_catalog(self.path)
    self.tables, self.problem = self.cache[self.path]

  def version(self, item, group):
    value = item.get("version", "")
    if isinstance(value, dict) and len(value) == 1 and isinstance(value.get("ref"), str):
      value = self.tables["versions"].get(value["ref"])
    if not isinstance(value, str):
      if group == "com.github.binarywang":
        self.problem = "version"
      return ""
    return value

  def library(self, alias):
    item = self.tables["libraries"].get(alias)
    if isinstance(item, str):
      match = re.fullmatch(r"([\w.]+):([\w.-]+):([^:]+)", item)
      if match:
        return [match.groups()]
    if isinstance(item, dict):
      module = item.get("module")
      if module is None and isinstance(item.get("group"), str) and isinstance(item.get("name"), str):
        module = item["group"] + ":" + item["name"]
      if isinstance(module, str) and re.fullmatch(r"[\w.]+:[\w.-]+", module):
        group, name = module.split(":")
        return [(group, name, self.version(item, group))]
    self.problem = "alias"
    return []

  def resolve(self, accessor):
    if self.path is None:
      self.load()
    if not self.tables:
      return []
    alias = accessor.removeprefix("libs.")
    if alias.startswith("plugins."):
      item = self.tables["plugins"].get(alias.removeprefix("plugins."))
      if isinstance(item, dict) and isinstance(item.get("id"), str):
        if item["id"] == "org.springframework.boot":
          return [(item["id"], "spring-boot", self.version(item, item["id"]))]
        return []
      if isinstance(item, str) and ":" in item:
        name, version = item.split(":", 1)
        return [(name, "spring-boot", version)] if name == "org.springframework.boot" else []
    elif alias.startswith("bundles."):
      members = self.tables["bundles"].get(alias.removeprefix("bundles."))
      if isinstance(members, list) and all(isinstance(member, str) for member in members):
        return [row for member in members for row in self.library(re.sub(r"[-_]", ".", member))]
    else:
      return self.library(alias)
    self.problem = "alias"
    return []
