"""Read class-level JUnit XML evidence from one module without exposing test output."""
from pathlib import Path
import xml.etree.ElementTree as ET

MAX_FILE = 8 * 1024 * 1024
MAX_TOTAL = 32 * 1024 * 1024


class Counts:
  """XML parser target. Discard all text, arguments, failure messages and properties."""
  def __init__(self, names):
    self.names = names
    self.root = None
    self.rows = {}
    self.active = None
    self.outcome = None

  def doctype(self, *args):
    raise ValueError("不支持 DTD")

  def start(self, tag, attributes):
    if self.root is None:
      if tag not in ("testsuite", "testsuites"):
        raise ValueError("非 JUnit XML")
      self.root = tag
    if tag == "testcase":
      self.active = attributes.get("classname")
      self.outcome = "skipped" if attributes.get("status") in ("notrun", "disabled") else "passed"
    elif self.active:
      if tag in ("failure", "error", "rerunFailure", "rerunError"):
        self.outcome = "failed"
      elif tag in ("flakyFailure", "flakyError") and self.outcome != "failed":
        self.outcome = "flaky"
      elif tag == "skipped" and self.outcome == "passed":
        self.outcome = "skipped"

  def end(self, tag):
    if tag == "testcase":
      if self.active in self.names:
        row = self.rows.setdefault(self.active, dict(passed=0, failed=0, skipped=0, flaky=0))
        row[self.outcome] += 1
      self.active = None

  def close(self):
    return self.rows


def read_reports(project, build, names):
  module = project / Path(build).parent
  folders = ("target/surefire-reports", "target/failsafe-reports")
  if Path(build).name != "pom.xml":
    folders = ("build/test-results/test",)
  results = {}
  remaining = MAX_TOTAL
  ignored = 0
  if not names:
    return results, ignored
  for folder in folders:
    directory = module / folder
    if any((module / parent).is_symlink() for parent in [Path(folder), *Path(folder).parents]):
      ignored += 1
      continue
    for path in sorted(directory.glob("TEST-*.xml")):
      try:
        if path.is_symlink() or not path.is_file():
          ignored += 1
          continue
        stat = path.stat()
        if stat.st_size > min(MAX_FILE, remaining):
          ignored += 1
          continue
        with path.open("rb") as stream:
          data = stream.read(min(MAX_FILE, remaining) + 1)
        remaining -= len(data)
        if remaining < 0 or len(data) > MAX_FILE:
          ignored += 1
          continue
        rows = ET.fromstring(data, parser=ET.XMLParser(target=Counts(names)))
      except (ET.ParseError, ValueError, OSError, LookupError):
        ignored += 1
        continue
      for name, counts in rows.items():
        results.setdefault(name, []).append((stat.st_mtime_ns, folder, counts))
  return results, ignored


def attach_reports(project, build, steps, classes):
  reports, ignored = read_reports(project, build, set(classes.values()))
  for step in steps:
    review = step["review"]
    review["ignoredReports"] = ignored
    if ignored:
      review["pending"].append("部分测试报告未读取，请确认报告格式与大小")
    business = review.get("business", {})
    sources = {build, *(call["file"] for call in review["calls"])}
    traces = business.get("traces", {})
    for trace in traces.get("paths", []) + traces.get("unresolved", []):
      sources.add(business["sites"][trace["siteIndex"]]["file"])
      for item in [trace, *trace["calls"]]:
        if "file" in item:
          sources.add(item["file"])
        for name in ("interface", "implementation"):
          if name in item:
            sources.add(item[name]["file"])
        sources.update(row["file"] for row in item.get("candidates", []))
        for factory in item.get("factories", []):
          sources.add(factory["file"])
          if "implementation" in factory:
            sources.add(factory["implementation"]["file"])
    for test in review["testCandidates"]:
      matches = reports.get(classes.get(test["file"]), [])
      if not matches:
        test["execution"] = {"status": "unknown"}
        continue
      timestamp, folder, counts = max(matches, key=lambda row: row[0])
      if sum(row[0] == timestamp for row in matches) > 1:
        test["execution"] = {"status": "ambiguous"}
        continue
      status = next(key for key in ("failed", "flaky", "skipped", "passed") if counts[key])
      if status == "skipped" and counts["passed"]:
        status = "partial"
      try:
        if any((project / file).stat().st_mtime_ns > timestamp for file in sources | {test["file"]}):
          status = "stale"
      except OSError:
        status = "unknown"
      test["execution"] = {"status": status, "directory": folder, "counts": counts, "matchedReports": len(matches)}
      if status != "passed":
        review["pending"].append(f"核对测试类报告并重跑隔离测试（{test['file']}，{status}）")
