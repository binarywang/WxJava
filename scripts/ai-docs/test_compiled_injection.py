"""Check Lombok parameter evidence using only trusted, local Java fixtures."""
import json
import os
from pathlib import Path
import subprocess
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

  def compile(self, copy=True, names=False):
    if copy:
      self.config.write_text(self.config.read_text() +
                             "lombok.copyableAnnotations += org.springframework.beans.factory.annotation.Qualifier\n")
    return compile_fixture(self.module, self.entry, names=names) / "shop/Entry.class"

  def review(self):
    with patch("subprocess.run", side_effect=AssertionError("review must not run project code")):
      report = plan(ROOT, self.root, None, "pay-refund", {}, build=self.build.relative_to(self.root).as_posix(), review=True)
    for private in ("private-account", "privateReceiver", "unrelated", str(self.root)):
      self.assertNotIn(private, json.dumps(report))
    return report["steps"][0]["review"]

  def evidence(self):
    return self.review()["business"]["sites"][0]["injection"]["compiled"]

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

  def test_named_on_a_business_call_and_report_freshness(self):
    named = self.root / "Named.java"
    named.write_text("""package jakarta.inject;
@java.lang.annotation.Retention(java.lang.annotation.RetentionPolicy.RUNTIME)
public @interface Named { String value(); }""")
    book = self.entry.with_name("Book.java")
    book.write_text("package shop; class Book { void check() { getStatus(); } void getStatus() {} }")
    self.entry.write_text(self.entry.read_text().replace("private final String unrelated;",
                          '@jakarta.inject.Named("private-account") private final Book unrelated;')
                          .replace("privateReceiver.refundV3", "unrelated.check(); privateReceiver.refundV3"))
    self.config.write_text(self.config.read_text() + "lombok.copyableAnnotations += jakarta.inject.Named\n")
    path = compile_fixture(self.module, self.entry, extra=(named, book)) / "shop/Entry.class"
    tests = self.module / "src/test/java"
    tests.mkdir(parents=True)
    (tests / "PayTest.java").write_text("import com.github.binarywang.wxpay.service.WxPayService; "
                                       "class PayTest { @Test void run(WxPayService pay) { pay.refundV3(req); } }")
    xml = self.module / "target/surefire-reports/TEST-PayTest.xml"
    xml.parent.mkdir(parents=True)
    xml.write_text('<testsuite><testcase classname="PayTest"/></testsuite>')
    review = self.review()
    compiled = review["business"]["traces"]["paths"][0]["calls"][0]["injection"]["compiled"]
    self.assertEqual(compiled["status"], "present")
    self.assertEqual(compiled["parameterIndex"], 0)
    self.assertEqual(compiled["annotations"], ["Named"])
    self.assertEqual(review["business"]["sites"][0]["injection"]["compiled"]["status"], "missing")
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


if __name__ == "__main__":
  unittest.main()
