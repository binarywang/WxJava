"""Offline checks for bounded review traces. Application fixtures are only read."""
import json
import os
from pathlib import Path
import tempfile
import unittest
from unittest.mock import patch

from bundle import ROOT
from plan import plan


class CallPathTests(unittest.TestCase):
  def setUp(self):
    tmp = tempfile.TemporaryDirectory()
    self.addCleanup(tmp.cleanup)
    self.root = Path(tmp.name)
    (self.root / "pom.xml").write_text("<project/>")

  def write(self, file, source):
    path = self.root / file
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(source, encoding="utf-8")
    return path

  def result(self):
    report = plan(ROOT, self.root, None, "pay-notify", {}, build="pom.xml", review=True)
    self.assertEqual(report["status"], "review")
    self.assertNotIn("internalOnly", json.dumps(report))
    return report["steps"][0]["review"]

  def entry(self, extra="", members=""):
    return self.write("Entry.java", """package shop;
import com.github.binarywang.wxpay.service.WxPayService;
import ledger.Book;
class Entry {
  WxPayService pay;
  private final Book book;
  void accept() {
    pay.parseOrderNotifyV3Result(raw, header);
    """ + extra + """
  }
  """ + members + """
}""")

  def test_read_only_queries_follow_only_downstream_writes(self):
    self.write("Writer.java", """package shop;
import com.github.binarywang.wxpay.service.WxPayService;
class Writer {
  WxPayService pay;
  void retry() { internalOnly(); }
  void internalOnly() { pay.refundV3(privateValue); retry(); deeper(); }
  void deeper() { pay.refundV3(other); }
}""")
    for scenario, query in (("pay-order-query", "queryOrderV3(null, no)"),
                            ("pay-refund-query", "refundQueryV3(no)"),
                            ("pay-profit-sharing-query", "getProfitSharingService().profitSharingQueryV3(no, tx)")):
      with self.subTest(scenario=scenario):
        def inspect(body, baseline=None):
          self.write("Entry.java", """package shop;
import com.github.binarywang.wxpay.service.WxPayService;
class Entry {
  WxPayService pay;
  Writer writer;
  void read() { pay.""" + query + "; " + body + """ }
  void caller() { read(); pay.refundV3(other); }
}""")
          return plan(ROOT, self.root, None, scenario, {}, review=True, with_snapshot=True, baseline=baseline)

        clean = inspect("")
        self.assertNotIn("queryWrites", clean["steps"][0]["review"])
        report = inspect("writer.retry(); writer.retry();", clean["snapshot"])
        writes = report["steps"][0]["review"]["queryWrites"]
        self.assertEqual(writes, {"count": 1, "truncated": False, "sites": [
          {"file": "Writer.java", "line": 6, "method": "refundV3",
           "calls": [{"file": "Entry.java", "line": 6}, {"file": "Writer.java", "line": 5}]}]})
        self.assertNotIn("internalOnly", json.dumps(report))
        self.assertNotIn("privateValue", json.dumps(report))
        self.assertEqual([row["metric"] for row in report["incremental"]["regressions"]], ["queryWrites"])

  def test_query_writes_keep_direct_hits_beyond_trace_limit(self):
    self.write("Entry.java", """package shop;
import com.github.binarywang.wxpay.service.WxPayService;
class Entry {
  WxPayService pay;
  void read() { pay.queryOrderV3(null, no); sixth(); }
  void more() {
""" + "    pay.queryOrderV3(null, no);\n" * 4 + """  }
  void sixth() { pay.queryOrderV3(null, no); pay.refundV3(req); retry(); }
  void retry() { pay.refundV3(req); }
}""")

    def review():
      return plan(ROOT, self.root, None, "pay-order-query", {}, review=True)["steps"][0]["review"]

    result = review()
    self.assertTrue(result["business"]["truncated"])
    self.assertEqual(result["queryWrites"]["count"], 2)
    self.assertNotIn("calls", result["queryWrites"]["sites"][0])
    with patch("call_paths.MAX_VISITS", 2):
      limited = review()
    self.assertTrue(limited["business"]["traces"]["truncated"])
    self.assertEqual(limited["queryWrites"]["count"], 1)

  def test_query_write_requires_unambiguous_interface_dispatch(self):
    self.write("Entry.java", """package shop;
import com.github.binarywang.wxpay.service.WxPayService;
class Entry {
  WxPayService pay;
  Writer writer;
  void read() { pay.refundQueryV3(no); writer.retry(); }
}""")
    self.write("Writer.java", "package shop; interface Writer { void retry(); }")
    self.write("Retry.java", """package shop;
import com.github.binarywang.wxpay.service.WxPayService;
class Retry implements Writer {
  WxPayService pay;
  public void retry() { pay.refundV3(req); }
}""")

    def review():
      return plan(ROOT, self.root, None, "pay-refund-query", {}, review=True)["steps"][0]["review"]

    self.assertEqual(review()["queryWrites"]["sites"][0]["file"], "Retry.java")
    self.write("Other.java", "package shop; class Other implements Writer { public void retry() {} }")
    self.assertNotIn("queryWrites", review())

  def test_query_write_shared_by_multiple_paths_and_direct_queries(self):
    self.write("Entry.java", """package shop;
import com.github.binarywang.wxpay.service.WxPayService;
class Entry {
  WxPayService pay;
  void read() { pay.queryOrderV3(null, no); retry(); shared(); }
  void retry() { pay.queryOrderV3(null, no); pay.refundV3(req); shared(); }
  void shared() { pay.getProfitSharingService().profitSharingV3(req); }
}""")
    report = plan(ROOT, self.root, None, "pay-order-query", {}, review=True)
    writes = report["steps"][0]["review"]["queryWrites"]
    self.assertEqual(writes["count"], 2)
    self.assertNotIn("calls", writes["sites"][0])
    self.assertEqual(writes["sites"][1]["calls"], [{"file": "Entry.java", "line": 5}])

  def test_caller_callee_scope_and_order(self):
    self.entry("this.checkAmount(); book.post();", """
  void checkAmount() { if (order.getTotal() != amount) return; }
  void unused() { order.getCurrency(); }""")
    self.write("Book.java", """package ledger;
class Book {
  void post() { internalOnly(); }
  void internalOnly() { db.markPaidIfPending(order.getTransactionId()); deeper(); }
  void deeper() { order.getCurrency(); }
}""")
    self.write("Controller.java", """package shop;
class Controller {
  Entry gateway;
  void start() { gateway.accept(); }
  void request() { order.getOutTradeNo(); start(); }
}""")
    self.write("Wrong.java", "package wrong; class Book {void post() {order.getAppid();}}")
    business = self.result()["business"]
    self.assertEqual(business["sites"][0]["observed"], {})
    paths = business["traces"]["paths"]
    self.assertEqual(len(paths), 3)
    caller, helper, ledger = paths
    self.assertEqual(caller["direction"], "caller")
    self.assertEqual([call["line"] for call in caller["calls"]], [5, 4])
    self.assertEqual(caller["observed"], {"getOutTradeNo": 5})
    self.assertEqual(helper["direction"], "callee")
    self.assertEqual(helper["observed"]["totalComparison"], 12)
    self.assertEqual(ledger["calls"], [{"file": "Entry.java", "line": 9}, {"file": "Book.java", "line": 3}])
    self.assertEqual(ledger["observed"], {"getTransactionId": 4, "conditionalWrite": 4})
    self.assertEqual(ledger["siteIndex"], 0)
    self.assertFalse(business["traces"]["truncated"])

  def test_unresolved_and_excluded(self):
    self.entry('save(); book.post(); external.send(); /* other(); */ String s = "other()";', """
  void save() { order.getMchid(); }
  void save(int x) { order.getTotal(); }
  void send() { order.getTransactionId(); }
  void other() { order.getCurrency(); }""")
    source = "package ledger; class Book { void post() { order.getOutTradeNo(); } }"
    self.write("sub/pom.xml", "<project/>")
    for directory in ("sub", "src/test/java", "target"):
      self.write(directory + "/Book.java", source)
    self.assertFalse(self.result()["business"]["traces"]["paths"])
    self.write("a/Book.java", source)
    self.write("b/Book.java", source)
    self.assertFalse(self.result()["business"]["traces"]["paths"])

  def test_interface_dispatch_both_directions(self):
    self.entry("book.post();")
    entry = self.root / "Entry.java"
    entry.write_text(entry.read_text().replace("class Entry {", "class Entry implements Gateway {")
                     .replace("void accept()", "public void accept()"))
    self.write("Gateway.java", "package shop; public interface Gateway { void accept(); }")
    self.write("Controller.java", """package shop;
class Controller {
  private final Gateway payments;
  void submit() { order.getCurrency(); payments.accept(); }
}""")
    self.write("Book.java", "package ledger; public interface Book {\n void post();\n}")
    self.write("BookImpl.java", """package accounting;
import ledger.Book;
@Service
class BookImpl implements Runnable, Book {
  @Override public void post() { db.markPaidIfPending(order.getTransactionId()); }
  public void run() {}
}""")
    self.write("Other.java", "package other; class Other implements Book { public void post() { order.getTotal(); } }")
    self.write("src/test/java/Fake.java", "class Fake implements ledger.Book { public void post() {} }")
    self.write("sub/pom.xml", "<project/>")
    self.write("sub/Stub.java", "class Stub implements ledger.Book { public void post() {} }")
    review = self.result()
    paths = review["business"]["traces"]["paths"]
    self.assertEqual([p["direction"] for p in paths], ["caller", "callee"])
    self.assertEqual(paths[0]["calls"][0]["interface"], {"file": "Gateway.java", "line": 1})
    self.assertEqual(paths[0]["calls"][0]["implementation"]["file"], "Entry.java")
    self.assertEqual(paths[1]["calls"][0]["interface"], {"file": "Book.java", "line": 2})
    self.assertEqual(paths[1]["calls"][0]["implementation"], {"file": "BookImpl.java", "line": 5})
    self.assertEqual(paths[1]["observed"], {"getTransactionId": 5, "conditionalWrite": 5})
    self.assertTrue(any("接口" in msg for msg in review["pending"]))

  def test_multiple_implementations_do_not_select_a_bean(self):
    self.entry("book.post();")
    self.write("Book.java", "package ledger; public interface Book { void post(); }")
    for name in ("Local", "Cloud"):
      self.write(name + ".java", f"""package accounting;
@Service("internalOnly")
class {name} implements ledger.Book {{
  public void post() {{ order.getTotal(); }}
}}""")
    traces = self.result()["business"]["traces"]
    self.assertEqual(traces["paths"], [])
    issue = traces["unresolved"][0]
    self.assertEqual(issue["reason"], "multipleImplementations")
    self.assertEqual(issue["siteIndex"], 0)
    self.assertEqual(issue["calls"][0], {"file": "Entry.java", "line": 9})
    self.assertEqual([row["file"] for row in issue["candidates"]], ["Cloud.java", "Local.java"])

    for i in range(5):
      self.write(f"Store{i}.java", f"class Store{i} implements ledger.Book {{public void post() {{}}}}")
    traces = self.result()["business"]["traces"]
    self.assertTrue(traces["truncated"])
    self.assertEqual(len(traces["unresolved"][0]["candidates"]), 5)
    self.assertEqual(traces["unresolved"][0]["candidateCount"], 7)

  def test_ambiguous_or_missing_interface_method(self):
    self.entry("book.post();")
    api = self.write("Book.java", "package ledger; public interface Book { void post(); }")
    impl = self.write("Impl.java", "package ledger; class Impl implements Book { public void post() { order.getTotal(); } }")
    self.assertEqual(len(self.result()["business"]["traces"]["paths"]), 1)
    for methods in ("void post(); void post(String id);",
                    "void post(); void post(@Param(value = \"id\") String id);", "void another();"):
      api.write_text("package ledger; public interface Book {" + methods + "}")
      self.assertFalse(self.result()["business"]["traces"]["paths"])
    api.write_text("package ledger; public interface Book { @Transactional(readOnly = false) void post(); }")
    self.assertEqual(len(self.result()["business"]["traces"]["paths"]), 1)
    impl.write_text("package ledger; class Impl implements Book { public void post() {order.getTotal();} public void post(int x) {} }")
    traces = self.result()["business"]["traces"]
    self.assertFalse(traces["paths"])
    self.assertEqual(traces["unresolved"][0]["reason"], "unresolvedMethod")
    impl.unlink()
    self.assertEqual(self.result()["business"]["traces"]["unresolved"][0]["reason"], "noImplementation")

  def test_incomplete_index_does_not_assume_unique_implementation(self):
    self.entry("book.post(); extra(); more();")
    self.write("Book.java", "package ledger; public interface Book { void post(); }")
    self.write("Impl.java", "package ledger; class Impl implements Book { public void post() { order.getTotal(); } }")
    with patch("call_paths.MAX_EDGES", 3):
      traces = self.result()["business"]["traces"]
      self.assertTrue(traces["truncated"])
      self.assertFalse(traces["paths"])
      self.assertEqual(traces["unresolved"][0]["reason"], "incompleteIndex")

  def test_injected_interface_receivers_stay_separate(self):
    self.write("Entry.java", """import com.github.binarywang.wxpay.service.WxPayService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
class Entry {
  private Book first;
  @javax.annotation.Resource(name = "internalOnly") Book second;
  @Autowired
  Entry(@Qualifier("internalOnly") Book selected) {
    this.first = selected;
  }
  void accept(WxPayService pay) {
    pay.parseOrderNotifyV3Result(raw, header);
    first.post();
    second.post();
  }
}""")
    self.write("Book.java", "interface Book { void post(); }")
    self.write("Local.java", "class Local implements Book { public void post() { order.getTotal(); } }")
    expected = {"kind": "constructor", "line": 8, "annotations": {"Autowired": 7},
                "parameterLine": 8, "parameterAnnotations": {"Qualifier": 8}, "assignmentLine": 9}
    paths = self.result()["business"]["traces"]["paths"]
    self.assertEqual([p["calls"][0]["line"] for p in paths], [13, 14])
    self.assertEqual(paths[0]["calls"][0]["injection"], expected)
    self.assertEqual(paths[1]["calls"][0]["injection"]["annotations"], {"Resource": 6})
    self.write("Local.java", """class Local implements Book {
  public void post() { persist(); }
  void persist() { order.getTotal(); }
}""")
    paths = self.result()["business"]["traces"]["paths"]
    self.assertEqual([p["calls"][0]["line"] for p in paths], [13, 14])
    self.assertTrue(all(len(p["calls"]) == 2 for p in paths))
    self.write("Cloud.java", "class Cloud implements Book { public void post() { order.getTotal(); } }")
    traces = self.result()["business"]["traces"]
    self.assertFalse(traces["paths"])
    first, second = traces["unresolved"]
    self.assertEqual(first["calls"][0]["injection"], expected)
    self.assertEqual(second["calls"][0]["injection"], {"kind": "field", "line": 6, "annotations": {"Resource": 6}})
    self.assertEqual([row["calls"][0]["line"] for row in (first, second)], [13, 14])

  def test_lombok_injection_on_resolved_and_unresolved_calls(self):
    entry = self.entry("book.post();")
    entry.write_text(entry.read_text().replace("class Entry", """@org.springframework.stereotype.Service
@lombok.RequiredArgsConstructor(onConstructor_ = @org.springframework.beans.factory.annotation.Autowired)
class Entry"""))
    self.write("lombok.config", "# internalOnly")
    self.write("Book.java", "package ledger; public interface Book { void post(); }")
    self.write("Local.java", "class Local implements ledger.Book { public void post() { order.getTotal(); } }")
    review = self.result()
    expected = {"kind": "lombokConstructor", "line": 8, "annotations": {"RequiredArgsConstructor": 5},
                "configFiles": ["lombok.config"]}
    self.assertEqual(review["business"]["traces"]["paths"][0]["calls"][0]["injection"], expected)
    self.assertTrue(any("Lombok" in msg for msg in review["pending"]))
    self.write("Cloud.java", "class Cloud implements ledger.Book { public void post() {} }")
    review = self.result()
    issue = review["business"]["traces"]["unresolved"][0]
    self.assertEqual(issue["reason"], "multipleImplementations")
    self.assertEqual(issue["calls"][0]["injection"], expected)

  def test_interface_factory_requires_manual_review_even_with_one_local_class(self):
    self.entry("book.post();")
    self.write("Book.java", "package ledger; public interface Book { void post(); }")
    self.write("Config.java", """package shop;
import ledger.Book;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
@Profile("internalOnly")
class Config {
  @Bean(name = {"internalOnly", "secondName"})
  @ConditionalOnMissingBean(Book.class)
  public Book internalOnly() { return provider.lookup(); }
}""")
    issue = self.result()["business"]["traces"]["unresolved"][0]
    self.assertEqual(issue["reason"], "factoryMethod")
    self.assertEqual(issue["candidateCount"], 0)
    self.assertEqual(issue["factoryCount"], 1)
    self.assertEqual(issue["factories"], [{
      "file": "Config.java", "line": 10, "returnType": "interface",
      "classAnnotations": {"Profile": 6}, "methodAnnotations": {"Bean": 8, "ConditionalOnMissingBean": 9},
    }])
    self.write("Impl.java", """package ledger;
@org.springframework.context.annotation.Primary
class Impl implements Book { public void post() { order.getTotal(); } }""")
    review = self.result()
    traces = review["business"]["traces"]
    self.assertFalse(traces["paths"])
    issue = traces["unresolved"][0]
    self.assertEqual(issue["reason"], "factoryMethod")
    self.assertEqual(issue["candidates"][0]["classAnnotations"], {"Primary": 2})
    self.assertTrue(any("@Bean" in msg for msg in review["pending"]))

  def test_concrete_factory_and_unrelated_annotations(self):
    self.entry("book.post();")
    self.write("Book.java", "package ledger; public interface Book { void post(); }")
    self.write("Impl.java", "package ledger; class Impl implements Book { public void post() { order.getTotal(); } }")
    self.write("Config.java", """package ledger;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Primary;
class Config {
  @Qualifier("internalOnly") Object unrelated;
  @org.springframework.context.annotation.Bean("internalOnly")
  @Primary
  Impl create(@Qualifier("internalOnly") Object arg) { return new Impl(); }
  Book other() { return null; }
}""")
    self.write("Fake.java", """package ledger;
import example.Bean;
import org.springframework.context.annotation.Configuration;
@Configuration
class Fake {
  // @org.springframework.context.annotation.Bean
  @Bean Book ignored() { return null; }
}""")
    self.write("Another.java", """import org.springframework.context.annotation.Bean;
class Another { @Bean other.Book other() { return null; } }""")
    excluded = "class Extra { @org.springframework.context.annotation.Bean ledger.Book make() { return null; } }"
    self.write("src/test/java/Extra.java", excluded)
    self.write("sub/pom.xml", "<project/>")
    self.write("sub/Extra.java", excluded)
    hop = self.result()["business"]["traces"]["paths"][0]["calls"][0]
    self.assertEqual(hop["factoryCount"], 1)
    self.assertEqual(hop["factories"], [{
      "file": "Config.java", "line": 8, "returnType": "implementation",
      "implementation": {"file": "Impl.java", "line": 1},
      "methodAnnotations": {"Bean": 6, "Primary": 7},
    }])

  def test_factory_limit_and_multiple_implementations(self):
    self.entry("book.post();")
    self.write("Book.java", "package ledger; public interface Book { void post(); }")
    self.write("Config.java", "import org.springframework.context.annotation.Bean; class Config {\n" +
               "".join(f"@Bean ledger.Book make{i}() {{ return null; }}\n" for i in range(7)) + "}")
    for name in ("Local", "Cloud"):
      self.write(name + ".java", f"class {name} implements ledger.Book {{ public void post() {{}} }}")
    traces = self.result()["business"]["traces"]
    issue = traces["unresolved"][0]
    self.assertEqual(issue["reason"], "multipleImplementations")
    self.assertEqual(issue["factoryCount"], 7)
    self.assertEqual([row["line"] for row in issue["factories"]], [2, 3, 4, 5, 6])
    self.assertTrue(traces["truncated"])

  def test_concrete_factory_limit_and_interface_priority(self):
    self.entry("book.post();")
    self.write("Book.java", "package ledger; public interface Book { void post(); }")
    self.write("Impl.java", "package ledger; class Impl implements Book { public void post() { order.getTotal(); } }")
    self.write("Config.java", "package ledger; import org.springframework.context.annotation.Bean; class Config {\n" +
               "".join(f"@Bean Impl make{i}() {{ return new Impl(); }}\n" for i in range(6)) + "}")
    traces = self.result()["business"]["traces"]
    hop = traces["paths"][0]["calls"][0]
    self.assertEqual(hop["factoryCount"], 6)
    self.assertEqual(len(hop["factories"]), 5)
    self.assertTrue(traces["truncated"])
    self.write("Remote.java", """class Remote {
  @org.springframework.context.annotation.Bean ledger.Book remote() { return null; }
}""")
    traces = self.result()["business"]["traces"]
    self.assertFalse(traces["paths"])
    issue = traces["unresolved"][0]
    self.assertEqual(issue["factoryCount"], 7)
    self.assertEqual(issue["factories"][0]["file"], "Remote.java")

  def test_cycles_and_bounds(self):
    self.entry("first();", "void first() { order.getTotal(); second(); } void second() { first(); }")
    traces = self.result()["business"]["traces"]
    self.assertEqual(len(traces["paths"]), 1)
    self.assertFalse(traces["truncated"])
    self.entry(" ".join(f"m{i}();" for i in range(7)),
               " ".join(f"void m{i}() {{ order.getTotal(); }}" for i in range(7)))
    traces = self.result()["business"]["traces"]
    self.assertEqual(len(traces["paths"]), 5)
    self.assertTrue(traces["truncated"])
    with patch("call_paths.MAX_EDGES", 1):
      self.assertTrue(self.result()["business"]["traces"]["truncated"])
    with patch("call_paths.MAX_VISITS", 2):
      self.assertTrue(self.result()["business"]["traces"]["truncated"])
    with patch("call_paths.MAX_CHARS", 1):
      business = self.result()["business"]
      self.assertEqual(len(business["sites"]), 1)
      self.assertEqual(business["traces"], {"paths": [], "truncated": True})

  def test_related_change_ages_report(self):
    self.entry("book.post();")
    book = self.write("Book.java", "package ledger; public interface Book { void post(); }")
    impl = self.write("Impl.java", "package ledger; class Impl implements Book { public void post() { order.getTotal(); } }")
    config = self.write("Config.java", """package ledger; class Config {
  @org.springframework.context.annotation.Bean Impl create() { return new Impl(); }
}""")
    self.write("src/test/java/NotifyTest.java", """import com.github.binarywang.wxpay.service.WxPayService;
class NotifyTest { @Test void run(WxPayService pay) { pay.parseOrderNotifyV3Result(raw, header); } }""")
    xml = self.write("target/surefire-reports/TEST-NotifyTest.xml",
                     '<testsuite><testcase classname="NotifyTest"/></testsuite>')
    self.assertEqual(self.result()["testCandidates"][0]["execution"]["status"], "passed")
    later = xml.stat().st_mtime + 60
    for path in (book, impl, config):
      original = path.stat().st_mtime_ns
      os.utime(path, (later, later))
      self.assertEqual(self.result()["testCandidates"][0]["execution"]["status"], "stale")
      os.utime(path, ns=(original, original))
    config.write_text(config.read_text().replace("Impl create()", "Book create()"))
    os.utime(config, (later, later))
    self.assertEqual(self.result()["testCandidates"][0]["execution"]["status"], "stale")


if __name__ == "__main__":
  unittest.main()
