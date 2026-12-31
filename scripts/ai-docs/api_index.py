"""Read a versioned service and Bean index without an MCP dependency."""
import json


def read(path):
  return json.loads(path.read_text(encoding="utf-8"))


def resolve(names, query):
  if query in names:
    return query
  matches = [name for name in names if name.endswith("." + query)]
  if not matches:
    raise ValueError("未找到该类型，请核对版本和类名")
  if len(matches) > 1:
    raise ValueError("请使用全限定类名 " + ", ".join(sorted(matches)))
  return matches[0]


class ServiceIndex:
  """Service signatures from a resolved index directory, without loading Bean metadata."""
  def __init__(self, path):
    self.path = path
    self.services = {name: module for module, names in read(path / "modules.json").items() for name in names}
    self.cache = {}

  def subservice(self, owner, getter, operation):
    """Resolve a guide's zero-argument getter only when the returned service declares the operation."""
    if owner not in self.services:
      return None
    service = self.service(owner)
    returns = {m["returnType"] for m in service["methods"]
               if m["name"] == getter and not m["parameters"] and m.get("returnType")}
    if len(returns) != 1:
      return None
    name, = returns
    if "." not in name:
      imports = [entry for entry in service.get("imports", []) if entry.endswith("." + name)]
      if len(imports) > 1:
        return None
      name = imports[0] if imports else owner.rpartition(".")[0] + "." + name
    if self.declarations(name, operation):
      return name
    return None

  def service(self, name):
    name = resolve(self.services, name)
    if name not in self.cache:
      self.cache[name] = read(self.path / self.services[name] / (name + ".json"))
    return self.cache[name]

  def declarations(self, service, method):
    if service not in self.services:
      return {}
    return {(m["name"], tuple(m["parameters"])): {k: v for k, v in m.items() if k not in ("line", "description")}
            for m in self.service(service)["methods"] if not method or m["name"] == method}


class Index(ServiceIndex):
  def __init__(self, path):
    if (path / "api/version.txt").is_file():
      path = path / "api"
    elif (path / "target/ai-reference/version.txt").is_file():
      path = path / "target/ai-reference"
    if not (path / "version.txt").is_file():
      raise ValueError("缺少索引，请先运行 scripts/ai-docs/check.sh 或解压同版 AI 文档包")
    self.version = (path / "version.txt").read_text(encoding="utf-8").strip()
    super().__init__(path)
    self.beans = {}
    for file in sorted(path.glob("*/beans.json")):
      for name, source in read(file).items():
        self.beans[name] = (file.parent, source)

  def bean(self, query, accessor=""):
    parts = query.replace("$", ".").split(".")
    for end in range(len(parts), 0, -1):
      top = ".".join(parts[:end])
      if top not in self.beans and not any(name.endswith("." + top) for name in self.beans):
        continue
      name = resolve(self.beans, top)
      folder, source = self.beans[name]
      path = folder / "fields" / (name + ".json")
      if not path.is_file():
        raise ValueError("此索引没有该类型的字段信息，请重新生成或查阅 " + source)
      types = read(path)
      key = ".".join([name, *parts[end:]])
      if key not in types:
        raise ValueError("未找到该嵌套类型")
      nested = [t for t in types if t.startswith(key + ".")]
      result = {"version": self.version, "bean": key, "source": source}
      if accessor:
        if "accessors" not in types[key]:
          raise ValueError("未收录该类型的编译方法，请重新构建索引或检查实际 JAR")
        matches = [m for m in types[key]["accessors"] if m["name"] == accessor]
        if not matches:
          raise ValueError("本类未收录该访问方法，请核对大小写、继承关系及实际 JAR")
        return {**result, "accessors": matches}
      return {**result, "nested": nested, **types[key]}
    raise ValueError("未找到 Bean，请使用完整包名或外部类.内部类")


def migration_changes(previous, current, service, method=""):
  """Compare indexed declarations. A missing signature alone does not prove binary incompatibility."""
  name = resolve(set(current.services) | set(previous.services), service)
  old = previous.declarations(name, method)
  new = current.declarations(name, method)
  if not old and not new and method:
    raise ValueError("两版均无此方法")
  changes = []
  for key in sorted(old.keys() | new.keys()):
    before, after = old.get(key), new.get(key)
    if before == after:
      continue
    if not after:
      kind, action = "missing", "核对新版重载和参数名，定位旧调用点并用目标版本重新编译"
    elif not before:
      kind, action = "added", "核对新增重载是否影响 null 参数、方法引用及自定义接口实现"
    elif any(before.get(field) != after.get(field) for field in ("returnType", "throws", "typeParameters")):
      kind, action = "signature", "检查返回值处理、泛型约束及受检异常捕获，复测成功和失败路径"
    elif after.get("deprecated") and not before.get("deprecated"):
      kind, action = "deprecated", "查阅新版方法文档中的替代接口，并验证请求字段和响应映射"
    else:
      kind, action = "changed", "核对两版声明和调用方测试"
    changes.append({"before": before, "after": after, "kind": kind, "action": action})
  return name, changes
