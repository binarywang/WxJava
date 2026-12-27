"""Check compiled Spring injection evidence using only trusted, local Java fixtures."""
import json
import os
from pathlib import Path
import subprocess
import sys
import tempfile
import unittest
from unittest.mock import patch

from bundle import ROOT
from plan import plan


def compile_fixture(module, source, product="pay", names=False, extra=()):
  """Compile only the test's Java source, with the repository's resolved Lombok processor."""
  starter = ROOT / f"spring-boot-starters/wx-java-{product}-spring-boot-starter"
  cp = (starter / "target/ai-classpath.txt").read_text().strip()
  processor = next(p for p in cp.split(os.pathsep) if Path(p).name.startswith("lombok-"))
  output = module / ("target/classes" if (module / "pom.xml").exists() else "build/classes/java/main")
  output.mkdir(parents=True, exist_ok=True)
  command = ["javac", "-cp", cp, "-processorpath", processor, "-d", str(output)]
  if names:
    command.append("-parameters")
  subprocess.run([*command, str(source), *map(str, extra)], check=True, timeout=60)
  return output


class CompiledInjectionTests(unittest.TestCase):
  def setUp(self):
    temp = tempfile.TemporaryDirectory()
    self.addCleanup(temp.cleanup)
    self.root = Path(temp.name)
    self.module = self.root / "payments"
    self.entry = self.module / "src/main/java/shop/Entry.java"
    self.entry.parent.mkdir(parents=True)
    self.build = self.module / "pom.xml"
    self.build.write_text("<project/>")
    self.config = self.module / "lombok.config"
    self.config.write_text("config.stopBubbling = true\n")
    self.entry.write_text("""package shop;
import com.github.binarywang.wxpay.service.WxPayService;
import com.github.binarywang.wxpay.bean.request.WxPayRefundV3Request;
import org.springframework.beans.factory.annotation.Qualifier;
@org.springframework.stereotype.Service
@lombok.RequiredArgsConstructor
class Entry {
  private final String unrelated;
  @Qualifier("private-account") private final WxPayService privateReceiver;
  void submit(WxPayRefundV3Request request) throws Exception { privateReceiver.refundV3(request); }
}""")

  def compile(self, copy=True, names=False, extra=()):
    directive = "lombok.copyableAnnotations += org.springframework.beans.factory.annotation.Qualifier\n"
    if copy and directive not in self.config.read_text():
      self.config.write_text(self.config.read_text() + directive)
    return compile_fixture(self.module, self.entry, names=names, extra=extra) / "shop/Entry.class"

  def write_report(self):
    tests = self.module / "src/test/java"
    tests.mkdir(parents=True)
    (tests / "PayTest.java").write_text("import com.github.binarywang.wxpay.service.WxPayService; "
                                       "class PayTest { @Test void run(WxPayService pay) { pay.refundV3(req); } }")
    xml = self.module / "target/surefire-reports/TEST-PayTest.xml"
    xml.parent.mkdir(parents=True)
    xml.write_text('<testsuite><testcase classname="PayTest"/></testsuite>')
    return xml

  def review(self, compare=False):
    with patch("subprocess.run", side_effect=AssertionError("review must not run project code")):
      report = plan(ROOT, self.root, None, "pay-refund", {}, build=self.build.relative_to(self.root).as_posix(),
                    review=True, compare_qualifiers=compare)
    for private in ("private-account", "privateReceiver", "unrelated", str(self.root), "other-account",
                    "privateFactory", "internalAlias", "secretSetting", "privateLedger", "privateArgument",
                    "privateSetter", "privateMethod"):
      self.assertNotIn(private, json.dumps(report))
    return report["steps"][0]["review"]

  def evidence(self, compare=False):
    return self.review(compare)["business"]["sites"][0]["injection"]["compiled"]

  def test_cross_module_compiled_evidence(self):
    (self.root / "build.gradle").touch()
    factory = self.root / "PayFactory.java"
    factory.write_text("""package shop;
import org.springframework.context.annotation.Bean;
import com.github.binarywang.wxpay.service.WxPayService;
class PayFactory {
  @Bean("private-account") WxPayService client() { return null; }
}""")
    self.compile()
    compile_fixture(self.root, factory)
    result = plan(ROOT, self.root, None, "pay-refund", {}, build="build.gradle", include_builds=["payments/pom.xml"],
                  review=True, compare_qualifiers=True)
    self.assertNotIn("private-account", json.dumps(result))
    compiled = result["steps"][0]["review"]["business"]["sites"][0]["injection"]["compiled"]
    self.assertEqual(compiled["file"], "payments/target/classes/shop/Entry.class")
    comparison, = compiled["factoryComparisons"]
    self.assertEqual(comparison["file"], "build/classes/java/main/shop/PayFactory.class")
    self.assertEqual(comparison["beanName"], "same")

  def test_maven_qualifier_and_freshness(self):
    self.assertEqual(self.evidence()["status"], "notFound")
    path = self.compile()
    self.assertEqual(self.evidence(), {"status": "present", "parameterIndex": 1,
                      "annotations": ["Qualifier"], "file": "payments/target/classes/shop/Entry.class"})
    for source in (self.config, self.build, self.entry):
      original = source.stat().st_mtime_ns
      later = path.stat().st_mtime + 60
      os.utime(source, (later, later))
      self.assertEqual(self.evidence()["status"], "stale")
      os.utime(source, ns=(original, original))

  def test_gradle_field_annotation_does_not_prove_copy(self):
    self.build.unlink()
    self.build = self.module / "build.gradle.kts"
    self.build.write_text("plugins { java }")
    self.compile(copy=False)
    self.assertEqual(self.evidence(), {"status": "missing", "parameterIndex": 1,
                      "annotations": [], "file": "payments/build/classes/java/main/shop/Entry.class"})
    self.assertTrue(any("缺少" in item and "限定注解" in item for item in self.review()["pending"]))
    self.assertEqual(self.review(True)["injectionChecks"][0]["reason"], "missingAnnotation")

  def test_named_on_a_business_call_and_report_freshness(self):
    named = self.root / "Named.java"
    named.write_text("""package jakarta.inject;
@java.lang.annotation.Retention(java.lang.annotation.RetentionPolicy.RUNTIME)
public @interface Named { String value(); }""")
    book = self.entry.with_name("Book.java")
    book.write_text("package shop; interface Book { void check(); }")
    impl = self.entry.with_name("Ledger.java")
    impl.write_text('package shop; @jakarta.inject.Named("private-account") class Ledger implements Book {'
                    'public void check() { getStatus(); } void getStatus() {} }')
    self.entry.write_text(self.entry.read_text().replace("private final String unrelated;",
                          '@jakarta.inject.Named("private-account") private final Book unrelated;')
                          .replace("privateReceiver.refundV3", "unrelated.check(); privateReceiver.refundV3"))
    self.config.write_text(self.config.read_text() + "lombok.copyableAnnotations += jakarta.inject.Named\n")
    path = compile_fixture(self.module, self.entry, extra=(named, book, impl)) / "shop/Entry.class"
    xml = self.write_report()
    review = self.review()
    compiled = review["business"]["traces"]["paths"][0]["calls"][0]["injection"]["compiled"]
    self.assertEqual(compiled["status"], "present")
    self.assertEqual(compiled["parameterIndex"], 0)
    self.assertEqual(compiled["annotations"], ["Named"])
    self.assertEqual(review["business"]["sites"][0]["injection"]["compiled"]["status"], "missing")
    compared = self.review(True)["business"]
    matched = compared["traces"]["paths"][0]["calls"][0]["injection"]["compiled"]
    self.assertEqual(matched["valueComparison"], "same")
    self.assertNotIn("implementationComparisons", compiled)
    self.assertEqual(matched["implementationComparisons"], [
      {"candidateIndex": 0, "file": "payments/target/classes/shop/Ledger.class",
       "status": "compared", "qualifier": "same"},
    ])
    self.assertNotIn("valueComparison", compared["sites"][0]["injection"]["compiled"])
    self.assertEqual(review["testCandidates"][0]["execution"]["status"], "passed")
    later = xml.stat().st_mtime + 60
    os.utime(path, (later, later))
    self.assertEqual(self.review()["testCandidates"][0]["execution"]["status"], "stale")

  def test_duplicate_types_require_parameter_names(self):
    self.entry.write_text(self.entry.read_text().replace("String unrelated", "WxPayService unrelated"))
    self.compile()
    self.assertEqual(self.evidence()["status"], "ambiguous")
    compile_fixture(self.module, self.entry, names=True)
    matched = self.evidence()
    self.assertEqual(matched["status"], "present")
    self.assertEqual(matched["parameterIndex"], 1)

  def compile_books(self, annotations, resource=False):
    field = ('@javax.annotation.Resource(name="privateLedger") private Book unrelated;' if resource else
             '@Qualifier("privateLedger") private final Book unrelated;')
    self.entry.write_text(self.entry.read_text().replace("private final String unrelated;", field)
                          .replace("privateReceiver.refundV3", "unrelated.check(); privateReceiver.refundV3"))
    book = self.entry.with_name("Book.java")
    book.write_text("package shop; interface Book { void check(); }")
    sources = [book]
    for index, markers in enumerate(annotations):
      name = f"Ledger{index}"
      path = self.entry.with_name(name + ".java")
      path.write_text(f"""package shop;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Qualifier;
{markers}
class {name} implements Book {{
  public void check() {{ getStatus(); }}
  void getStatus() {{}}
}}""")
      sources.append(path)
    return self.compile(extra=sources).parent

  def test_multiple_components_are_compared_in_candidate_order_without_dispatch(self):
    output = self.compile_books(['@Service("privateLedger") @Qualifier("other-account")',
                                 '@org.springframework.stereotype.Component("other-account") @Qualifier("privateLedger")'])
    xml = self.write_report()
    review = self.review(True)
    traces = review["business"]["traces"]
    self.assertFalse(traces["paths"])
    issue = traces["unresolved"][0]
    self.assertEqual(issue["reason"], "multipleImplementations")
    self.assertEqual([Path(c["file"]).stem for c in issue["candidates"]], ["Ledger0", "Ledger1"])
    checked = issue["calls"][-1]["injection"]["compiled"]
    self.assertEqual(checked["implementationComparisons"], [
      {"candidateIndex": 0, "file": "payments/target/classes/shop/Ledger0.class", "status": "compared",
       "componentName": "same", "qualifier": "different"},
      {"candidateIndex": 1, "file": "payments/target/classes/shop/Ledger1.class", "status": "compared",
       "componentName": "different", "qualifier": "same"},
    ])
    priority = review["injectionChecks"][0]
    self.assertEqual(priority["at"], "/business/traces/unresolved/0/calls/0/injection")
    self.assertEqual(priority["group"], "implementations")
    self.assertEqual(priority["reason"], "splitMatches")
    self.assertEqual(priority["nameMatches"], [0])
    self.assertEqual(priority["qualifierMatches"], [1])
    self.assertEqual(review["injectionChecks"][1]["reason"], "noCandidates")
    self.assertNotIn("injectionChecks", self.review())
    self.assertNotIn("implementationComparisons", self.evidence(True))
    self.assertNotIn("implementationComparisons", json.dumps(self.review()))
    self.assertEqual(review["testCandidates"][0]["execution"]["status"], "passed")
    later = xml.stat().st_mtime + 60
    os.utime(output / "Ledger1.class", (later, later))
    self.assertEqual(self.review(True)["testCandidates"][0]["execution"]["status"], "stale")
    self.assertEqual(self.review()["testCandidates"][0]["execution"]["status"], "passed")

  def test_payment_injection_summary_keeps_scenarios_and_full_plan_pointers(self):
    self.entry.write_text(self.entry.read_text().replace("  void submit", """
  void notifyOrder() throws Exception { privateReceiver.parseOrderNotifyV3Result(null, null); }
  void submit"""))
    self.compile_books(['@Service("privateLedger") @Qualifier("other-account")',
                        '@Service("other-account") @Qualifier("privateLedger")'])
    answers = dict(merchant="direct", channel="miniapp", refund="yes", sharing="no")
    full = plan(ROOT, self.root, None, "payment", answers, review=True, compare_qualifiers=True)
    command = [sys.executable, "-B", str(ROOT / "scripts/ai-docs/wxjava.py"), "plan", "payment",
               "--project", str(self.root), "--answers", json.dumps(answers), "--review",
               "--compare-qualifiers", "--injection-summary"]
    summary = json.loads(subprocess.check_output(command))
    self.assertEqual(summary["build"], "payments/pom.xml")
    self.assertNotIn("steps", summary)
    self.assertEqual([(row["scenario"], row["status"]) for row in summary["coverage"]],
                     [("miniapp-login", "noSites"), ("pay-jsapi", "noSites"),
                      ("pay-notify", "listed"), ("pay-refund", "listed")])
    checks = summary["injectionChecks"]
    self.assertEqual([(row["scenario"], row["reason"]) for row in checks],
                     [("pay-refund", "splitMatches"), ("pay-notify", "noCandidates"),
                      ("pay-refund", "noCandidates")])
    self.assertEqual(checks[0]["candidates"], [
      {"file": f"payments/src/main/java/shop/Ledger{i}.java", "line": 5} for i in range(2)])
    self.assertEqual(checks[0]["nameMatches"], [0])
    self.assertEqual(checks[0]["qualifierMatches"], [1])
    for row in checks:
      node = full
      for key in row["at"].split("/")[1:]:
        node = node[int(key)] if isinstance(node, list) else node[key]
      self.assertIn("compiled", node)
      self.assertEqual(node["line"], row["line"])
    for private in ("private-account", "privateReceiver", "privateLedger", "other-account", str(self.root)):
      self.assertNotIn(private, json.dumps(summary))

  def test_cli_injection_detail_returns_only_the_selected_unresolved_call(self):
    output = self.compile_books(['@Service("privateLedger")', '@Service("other-account")'])
    command = [sys.executable, "-B", str(ROOT / "scripts/ai-docs/wxjava.py"), "plan", "pay-refund",
               "--project", str(self.root), "--review", "--compare-qualifiers"]
    summary = json.loads(subprocess.check_output([*command, "--injection-summary"]))
    row = next(check for check in summary["injectionChecks"] if check["group"] == "implementations")
    request = [*command, "--injection-detail", row["detailRef"]]
    result = json.loads(subprocess.check_output(request))
    self.assertEqual(result["coverage"], summary["coverage"])
    self.assertNotIn("steps", result)
    self.assertNotIn("injectionChecks", result)
    detail = result["injectionDetail"]
    self.assertEqual(detail["at"], row["at"])
    self.assertEqual(detail["detailRef"], row["detailRef"])
    self.assertEqual(detail["anchor"], "refundV3")
    business = self.review(True)["business"]
    site = business["sites"][0]
    issue = business["traces"]["unresolved"][0]
    call = issue["calls"][-1]
    for name, source in [("call", call), ("site", site)]:
      self.assertEqual(detail[name], {"file": source["file"], "line": source["line"]})
    self.assertEqual(detail["injection"], call["injection"])
    self.assertEqual(detail["context"]["candidates"], issue["candidates"])
    self.assertEqual(detail["context"]["reason"], "multipleImplementations")
    self.assertEqual([check["group"] for check in detail["checks"]], ["implementations"])
    for private in ("privateLedger", "other-account", "unrelated", "privateReceiver", str(self.root)):
      self.assertNotIn(private, json.dumps(result))
    (output / "Ledger0.class").unlink()
    changed = subprocess.run(request, capture_output=True, text=True)
    self.assertEqual(changed.returncode, 2)
    self.assertIn("重新获取注入摘要", changed.stderr)
    self.assertFalse(changed.stdout)

  def test_injection_detail_distinguishes_scenarios_sharing_a_field(self):
    self.entry.write_text(self.entry.read_text().replace("privateReceiver.refundV3",
                          "privateReceiver.parseOrderNotifyV3Result(null, null); privateReceiver.refundV3"))
    self.compile()
    args = (ROOT, self.root, None, "payment", dict(merchant="direct", channel="miniapp", refund="yes", sharing="no"))
    opts = dict(review=True, compare_qualifiers=True)
    notify, refund = plan(*args, **opts, injection_summary=True)["injectionChecks"]
    self.assertNotEqual(notify["detailRef"], refund["detailRef"])
    with patch("subprocess.run", side_effect=AssertionError("must not run project code")):
      result = plan(*args, **opts, injection_detail=refund["detailRef"])
    self.assertEqual([row["scenario"] for row in result["coverage"]], ["pay-refund"])
    detail = result["injectionDetail"]
    self.assertEqual(detail["scenario"], "pay-refund")
    self.assertNotIn("call", detail)
    self.assertEqual(detail["injection"]["compiled"], self.evidence(True))
    self.assertEqual(detail["checks"][0]["reason"], "noCandidates")
    self.assertFalse(detail["context"])
    with self.assertRaisesRegex(ValueError, "重新获取注入摘要"):
      plan(ROOT, self.root, None, "pay-refund", {}, **opts, injection_detail=refund["detailRef"])

  def test_resource_compares_only_explicit_component_names_and_respects_limit(self):
    self.compile_books(['@Service("privateLedger") @Qualifier("other-account")',
                        '@Service("${secretSetting}")', '@Service', '@Qualifier("privateLedger")',
                        '@Service("other-account")', '@Service("privateLedger")'], resource=True)
    review = self.review(True)
    traces = review["business"]["traces"]
    self.assertTrue(traces["truncated"])
    issue = traces["unresolved"][0]
    self.assertEqual(issue["candidateCount"], 6)
    rows = issue["calls"][-1]["injection"]["compiled"]["implementationComparisons"]
    self.assertEqual([row["candidateIndex"] for row in rows], list(range(5)))
    self.assertEqual([row.get("componentName") for row in rows], ["same", "unknown", "unknown", None, "different"])
    self.assertEqual(rows[3]["status"], "noMarkers")
    self.assertFalse(any("qualifier" in row for row in rows))
    check = review["injectionChecks"][0]
    self.assertEqual(check["reason"], "incomplete")
    self.assertEqual(check["nameMatches"], [0])
    self.assertEqual(check["unknownIndexes"], [1, 2, 3])
    self.assertEqual(check["omitted"], 1)

  def test_unusable_implementation_is_not_a_negative_comparison(self):
    output = self.compile_books(['@Service("privateLedger")'] * 4)
    path = output / "Ledger0.class"
    path.write_bytes(path.read_bytes().replace(b"shop/Book", b"shop/Fake"))
    later = (output / "Ledger1.class").stat().st_mtime + 60
    os.utime(self.entry.with_name("Ledger1.java"), (later, later))
    (output / "Ledger2.class").unlink()
    (output / "Ledger3.class").write_bytes(b"not a class")
    review = self.review(True)
    issue = review["business"]["traces"]["unresolved"][0]
    rows = issue["calls"][-1]["injection"]["compiled"]["implementationComparisons"]
    self.assertEqual([row["status"] for row in rows], ["mismatch", "stale", "notFound", "unreadable"])
    self.assertFalse(any("componentName" in row or "qualifier" in row for row in rows))
    self.assertEqual(review["injectionChecks"][0]["reason"], "incomplete")
    self.assertEqual(review["injectionChecks"][0]["unknownIndexes"], [0, 1, 2, 3])

  def test_two_injection_points_do_not_share_comparisons(self):
    self.entry.write_text(self.entry.read_text()
                          .replace("private final String unrelated;",
                                   'private final String unrelated;\n'
                                   '  @javax.annotation.Resource(name="other-account") private Book other;')
                          .replace("privateReceiver.refundV3", "other.check(); privateReceiver.refundV3"))
    self.compile_books(['@Service("privateLedger")', '@Service("other-account")'], resource=True)
    review = self.review(True)
    issues = review["business"]["traces"]["unresolved"]
    self.assertEqual(len(issues), 2)
    self.assertEqual(issues[0]["candidates"], issues[1]["candidates"])
    first, second = [item["calls"][-1]["injection"]["compiled"]["implementationComparisons"] for item in issues]
    self.assertEqual([row["componentName"] for row in first], ["different", "same"])
    self.assertEqual([row["componentName"] for row in second], ["same", "different"])
    sdk, *checks = review["injectionChecks"]
    self.assertEqual((sdk["group"], sdk["reason"]), ("injection", "noCandidates"))
    self.assertEqual([row["nameMatches"] for row in checks], [[1], [0]])
    self.assertEqual([row["reason"] for row in checks], ["singleMatch", "singleMatch"])

  def test_multiple_matches_and_repeated_calls_keep_one_check_per_injection(self):
    config = self.explicit_entry("""
  @javax.annotation.Resource(name="private-account") WxPayService privateReceiver;
  void submit(WxPayRefundV3Request request) throws Exception {
    privateReceiver.refundV3(request);
    privateReceiver.refundV3(request);
  }""")
    config.write_text(config.read_text().replace('@Bean("other-account")', '@Bean("private-account")'))
    self.compile(copy=False, extra=(config,))
    review = self.review(True)
    self.assertEqual(len(review["business"]["sites"]), 2)
    self.assertEqual(len(review["injectionChecks"]), 1)
    row = review["injectionChecks"][0]
    self.assertEqual(row["at"], "/business/sites/0/injection")
    self.assertEqual(row["reason"], "multipleMatches")
    self.assertEqual(row["nameMatches"], [0, 1])
    self.assertEqual(row["qualifierMatches"], [])

  def test_no_match_requires_available_evidence(self):
    config = self.explicit_entry("""
  @javax.annotation.Resource(name="privateLedger") WxPayService privateReceiver;
  void submit(WxPayRefundV3Request request) throws Exception { privateReceiver.refundV3(request); }""")
    path = self.compile(copy=False, extra=(config,))
    self.assertEqual(self.review(True)["injectionChecks"][0]["reason"], "noMatch")
    broken = self.entry.with_name("Unreadable.java")
    broken.write_bytes(b"\xff")
    row = self.review(True)["injectionChecks"][0]
    self.assertTrue(row["scanIncomplete"])
    self.assertEqual(row["reason"], "incomplete")
    broken.unlink()
    path.with_name("Config.class").unlink()
    row = self.review(True)["injectionChecks"][0]
    self.assertEqual(row["reason"], "incomplete")
    self.assertEqual(row["unknownIndexes"], [0, 1])

  def test_opt_in_compares_each_injection_without_picking_a_factory(self):
    with self.assertRaisesRegex(ValueError, "review"):
      plan(ROOT, self.root, None, "pay-refund", {}, compare_qualifiers=True)
    self.entry.write_text(self.entry.read_text()
                          .replace("private final String unrelated;",
                                   '@Qualifier("other-account") private final WxPayService unrelated;')
                          .replace("privateReceiver.refundV3(request);",
                                   "privateReceiver.refundV3(request); unrelated.refundV3(request);"))
    config = self.entry.with_name("Config.java")
    config.write_text("""package shop;
import com.github.binarywang.wxpay.service.WxPayService;
import org.springframework.context.annotation.Bean;
import org.springframework.beans.factory.annotation.Qualifier;
@org.springframework.context.annotation.Configuration
class Config {
  @Bean(name = {"internalAlias", "private-account"}) @Qualifier("private-account")
  WxPayService privateFactory() { return null; }
  @Bean @Qualifier("other-account")
  WxPayService second() { return null; }
  @Bean("${secretSetting}") WxPayService third() { return null; }
}""")
    config_class = self.compile(names=True, extra=(config,)).with_name("Config.class")
    self.assertNotIn("valueComparison", self.evidence())
    review = self.review(True)
    first, second = review["business"]["sites"]
    self.assertEqual(first["factories"], second["factories"])
    self.assertEqual(first["factoryCount"], 3)
    check = review["injectionChecks"][0]
    self.assertEqual(check["nameMatches"], [0])
    self.assertEqual(check["qualifierMatches"], [0])
    self.assertEqual(check["unknownIndexes"], [2])
    self.assertEqual(check["reason"], "incomplete")
    result = first["injection"]["compiled"]
    self.assertEqual(result["valueComparison"], "same")
    path = "payments/target/classes/shop/Config.class"
    self.assertEqual(result["factoryComparisons"], [
      {"factoryIndex": 0, "file": path, "status": "compared", "beanName": "same", "qualifier": "same"},
      {"factoryIndex": 1, "file": path, "status": "compared", "methodName": "different", "qualifier": "different"},
      {"factoryIndex": 2, "file": path, "status": "compared", "beanName": "unknown"},
    ])
    other = second["injection"]["compiled"]["factoryComparisons"]
    self.assertEqual([row.get("qualifier") for row in other], ["different", "same", None])
    later = config_class.stat().st_mtime + 60
    os.utime(config, (later, later))
    self.assertEqual(self.evidence(True)["factoryComparisons"][0],
                     {"file": path, "factoryIndex": 0, "status": "stale"})
    config_class.unlink()
    self.assertEqual(self.evidence(True)["factoryComparisons"][0], {"factoryIndex": 0, "status": "notFound"})

  def test_inconsistent_or_dynamic_values_are_not_a_match(self):
    # Simulate a separately generated constructor with the right annotation type but another qualifier.
    source = self.entry.read_text()
    compiled = self.root / "Entry.java"
    compiled.write_text(source.replace("@lombok.RequiredArgsConstructor", "").replace("class Entry {", """class Entry {
  Entry(String arg, @Qualifier("other-account") WxPayService privateReceiver) {
    this.unrelated = arg; this.privateReceiver = privateReceiver;
  }"""))
    compile_fixture(self.module, compiled)
    result = self.evidence(True)
    self.assertEqual(result["status"], "present")
    self.assertEqual(result["valueComparison"], "different")
    self.assertNotIn("factoryComparisons", result)
    self.assertEqual(self.review(True)["injectionChecks"][0]["reason"], "valueMismatch")
    self.assertTrue(any("限定值不一致" in item for item in self.review(True)["pending"]))
    for value in ('@Qualifier("${secretSetting}")', '@Qualifier("#{secretSetting}")', "@Qualifier"):
      self.entry.write_text(source.replace('@Qualifier("private-account")', value))
      self.compile()
      self.assertEqual(self.evidence(True)["valueComparison"], "unknown")

  def test_unresolved_interface_keeps_candidates_and_checks_factory_freshness(self):
    self.entry.write_text(self.entry.read_text()
                          .replace("private final String unrelated;",
                                   '@Qualifier("privateLedger") private final Book unrelated;')
                          .replace("privateReceiver.refundV3", "unrelated.check(); privateReceiver.refundV3"))
    book = self.entry.with_name("Book.java")
    book.write_text("package shop; interface Book { void check(); }")
    config = self.entry.with_name("Config.java")
    config.write_text("""package shop;
import org.springframework.context.annotation.Bean;
class Config {
  @Bean Book privateLedger() { return null; }
  @Bean Book overloaded() { return null; }
  Book overloaded(String arg) { return null; }
}""")
    config_class = self.compile(extra=(book, config)).with_name("Config.class")
    xml = self.write_report()
    review = self.review(True)
    issue = review["business"]["traces"]["unresolved"][0]
    self.assertEqual(issue["reason"], "factoryMethod")
    self.assertEqual(issue["factoryCount"], 2)
    results = issue["calls"][-1]["injection"]["compiled"]["factoryComparisons"]
    self.assertEqual(results[0]["methodName"], "same")
    self.assertEqual(results[1], {"factoryIndex": 1, "status": "ambiguous"})
    factories = next(row for row in review["injectionChecks"] if row["group"] == "factories")
    self.assertEqual(factories["nameMatches"], [0])
    self.assertEqual(factories["unknownIndexes"], [1])
    self.assertEqual(factories["reason"], "incomplete")
    self.assertEqual(review["testCandidates"][0]["execution"]["status"], "passed")
    later = xml.stat().st_mtime + 60
    os.utime(config_class, (later, later))
    self.assertEqual(self.review(True)["testCandidates"][0]["execution"]["status"], "stale")
    self.assertEqual(self.review()["testCandidates"][0]["execution"]["status"], "passed")

  def test_unusable_artifacts_are_not_negative_evidence(self):
    path = self.compile()
    data = path.read_bytes()
    path.write_bytes(data.replace(b"shop/Entry", b"shop/Other"))
    self.assertEqual(self.evidence()["status"], "mismatch")
    path.write_bytes(data[:-1])
    self.assertEqual(self.evidence()["status"], "unreadable")
    path.write_bytes(data)
    with patch("compiled_injection.MAX_FILE", 10):
      self.assertEqual(self.evidence()["status"], "unreadable")
    with patch("compiled_injection.MAX_TOTAL", 10):
      self.assertEqual(self.evidence()["status"], "unreadable")
    original = path.parent.rename(self.root / "outside")
    path.parent.symlink_to(original, target_is_directory=True)
    self.assertEqual(self.evidence()["status"], "unreadable")

  def explicit_entry(self, body):
    self.entry.write_text(self.entry.read_text().split("@lombok.")[0] + "class Entry {\n" + body + "\n}")
    config = self.entry.with_name("Config.java")
    config.write_text("""package shop;
import com.github.binarywang.wxpay.service.WxPayService;
import org.springframework.context.annotation.Bean;
import org.springframework.beans.factory.annotation.Qualifier;
class Config {
  @Bean(name = {"internalAlias", "private-account"}) @Qualifier("other-account")
  WxPayService privateFactory() { return null; }
  @Bean("other-account") @Qualifier("private-account")
  WxPayService second() { return null; }
}""")
    return config

  def test_explicit_constructor_tracks_argument_instead_of_assigned_field(self):
    config = self.explicit_entry("""
  private final WxPayService privateReceiver;
  Entry(@Qualifier("other-account") WxPayService unrelated, @Qualifier("private-account") WxPayService privateArgument) {
    this.privateReceiver = privateArgument;
  }
  void submit(WxPayRefundV3Request request) throws Exception { privateReceiver.refundV3(request); }""")
    self.assertNotIn("compiled", self.review()["business"]["sites"][0]["injection"])
    self.assertEqual(self.evidence(True), {"status": "notFound"})
    self.compile(copy=False, extra=(config,))
    self.assertEqual(self.evidence(True)["status"], "ambiguous")
    path = self.compile(copy=False, names=True, extra=(config,))
    checked = self.evidence(True)
    self.assertEqual(checked["parameterIndex"], 1)
    self.assertEqual(checked["status"], "present")
    self.assertEqual(checked["annotations"], ["Qualifier"])
    self.assertNotIn("valueComparison", checked)
    self.assertEqual([(row["beanName"], row["qualifier"]) for row in checked["factoryComparisons"]],
                     [("same", "different"), ("different", "same")])
    later = path.stat().st_mtime + 60
    os.utime(self.entry, (later, later))
    self.assertEqual(self.evidence(True)["status"], "stale")

  def test_explicit_fields_use_resource_name_without_qualifier_fallback(self):
    config = self.explicit_entry("""
  @javax.annotation.Resource(name="internalAlias") WxPayService privateReceiver;
  @javax.annotation.Resource WxPayService unrelated;
  @org.springframework.beans.factory.annotation.Autowired @Qualifier("other-account") WxPayService selected;
  void submit(WxPayRefundV3Request request) throws Exception {
    privateReceiver.refundV3(request);
    unrelated.refundV3(request);
    selected.refundV3(request);
  }""")
    self.compile(copy=False, extra=(config,))
    review = self.review(True)
    named, implicit, field = [site["injection"]["compiled"] for site in review["business"]["sites"]]
    self.assertEqual(named["annotations"], ["Resource"])
    self.assertNotIn("parameterIndex", named)
    self.assertEqual([row["beanName"] for row in named["factoryComparisons"]], ["same", "different"])
    self.assertFalse(any("qualifier" in row for row in named["factoryComparisons"]))
    self.assertEqual(implicit["valueStatus"], "unknown")
    self.assertNotIn("factoryComparisons", implicit)
    self.assertEqual(field["valueStatus"], "literal")
    self.assertEqual([row["qualifier"] for row in field["factoryComparisons"]], ["same", "different"])
    split, unknown, single = review["injectionChecks"]
    self.assertEqual((split["reason"], split["nameMatches"], split["qualifierMatches"]),
                     ("splitMatches", [1], [0]))
    self.assertEqual(unknown["reason"], "incomplete")
    self.assertEqual(single["reason"], "singleMatch")
    self.assertFalse(any("Lombok" in message for message in review["pending"]))

  def test_method_assignment_and_direct_parameter_are_checked_independently(self):
    config = self.explicit_entry("""
  private WxPayService privateReceiver;
  @org.springframework.beans.factory.annotation.Autowired
  void privateSetter(String other, @Qualifier("other-account") WxPayService privateArgument) {
    this.privateReceiver = privateArgument;
  }
  void submit(WxPayRefundV3Request request) throws Exception { privateReceiver.refundV3(request); }
  @org.springframework.context.annotation.Bean
  Object privateMethod(String arg, @Qualifier("private-account") WxPayService privateArgument) throws Exception {
    return privateArgument.refundV3(null);
  }""")
    self.compile(copy=False, extra=(config,))
    first, second = [site["injection"]["compiled"] for site in self.review(True)["business"]["sites"]]
    self.assertEqual((first["parameterIndex"], second["parameterIndex"]), (1, 1))
    self.assertEqual([row["beanName"] for row in first["factoryComparisons"]], ["different", "same"])
    self.assertEqual([row["beanName"] for row in second["factoryComparisons"]], ["same", "different"])
    self.entry.write_text(self.entry.read_text().replace("class Entry {", "class Entry { void privateSetter() {}"))
    self.compile(copy=False)
    self.assertEqual(self.evidence(True)["status"], "ambiguous")

  def test_named_parameter_and_indirect_resource_names(self):
    named = self.root / "Named.java"
    named.write_text("""package javax.inject;
@java.lang.annotation.Retention(java.lang.annotation.RetentionPolicy.RUNTIME)
public @interface Named { String value(); }""")
    resource = self.root / "Resource.java"
    resource.write_text("""package jakarta.annotation;
@java.lang.annotation.Retention(java.lang.annotation.RetentionPolicy.RUNTIME)
public @interface Resource { String name(); String lookup() default ""; }""")
    config = self.explicit_entry("""
  private final WxPayService privateReceiver;
  Entry(@javax.inject.Named("internalAlias") WxPayService privateArgument) {
    this.privateReceiver = privateArgument;
  }
  @jakarta.annotation.Resource(name="internalAlias", lookup="secretSetting") WxPayService external;
  @jakarta.annotation.Resource(name="${secretSetting}") WxPayService dynamic;
  void submit(WxPayRefundV3Request request) throws Exception {
    privateReceiver.refundV3(request);
    external.refundV3(request);
    dynamic.refundV3(request);
  }""")
    self.compile(copy=False, extra=(config, named, resource))
    direct, external, dynamic = [site["injection"]["compiled"] for site in self.review(True)["business"]["sites"]]
    self.assertEqual(direct["annotations"], ["Named"])
    self.assertEqual(direct["factoryComparisons"][0]["beanName"], "same")
    self.assertNotIn("qualifier", direct["factoryComparisons"][0])
    for item in (external, dynamic):
      self.assertEqual(item["valueStatus"], "unknown")
      self.assertNotIn("factoryComparisons", item)


if __name__ == "__main__":
  unittest.main()
