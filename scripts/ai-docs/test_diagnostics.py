import json
import os
from pathlib import Path
import tempfile
import unittest

from doctor import dependencies, diagnose
from evaluate import CASES, CONFIG, JAVA, compare_reports, grade, prepare, report
from launch import sdk_version


class MavenProjectTest(unittest.TestCase):
  parent = "<groupId>example</groupId><artifactId>shop</artifactId><version>1</version>"
  sdk = "<groupId>com.github.binarywang</groupId><artifactId>weixin-java-miniapp</artifactId>"

  def setUp(self):
    temp = tempfile.TemporaryDirectory()
    self.addCleanup(temp.cleanup)
    self.root = Path(temp.name)
    self.api = self.root / "api"
    self.api.mkdir()
    (self.root / "pom.xml").write_text(f"""<project xmlns="http://maven.apache.org/POM/4.0.0">
      <parent><groupId>org.springframework.boot</groupId><artifactId>spring-boot-starter-parent</artifactId>
        <version>2.1.5.RELEASE</version><relativePath/></parent>
      {self.parent}<packaging>pom</packaging>
      <properties><java.version>1.8</java.version><wx>4.1.0</wx><sdk>${{wx}}</sdk></properties>
      <dependencyManagement><dependencies><dependency>{self.sdk}<version>${{sdk}}</version></dependency>
        <dependency>{self.sdk.replace('miniapp', 'pay')}<version>4.1.0</version></dependency>
      </dependencies></dependencyManagement></project>""")

  def child(self, declaration="", relative="", extra="", parent=None, other=""):
    (self.api / "pom.xml").write_text(f"""<project><parent>{parent or self.parent}{relative}</parent>
      <artifactId>api</artifactId>{extra}
      <dependencies><dependency>{self.sdk}{declaration}</dependency>{other}</dependencies></project>""")
    return next(row for row in diagnose(self.root)["projects"] if row["build"] == "api/pom.xml")

  def test_local_management_is_not_a_dependency(self):
    row = self.child()
    self.assertEqual(row["java"], "1.8")
    self.assertEqual(row["mavenParents"], ["pom.xml"])
    self.assertEqual(row["frameworks"], {"spring-boot": "2.1.5.RELEASE"})
    self.assertEqual(row["dependencies"], [{"artifact": "weixin-java-miniapp", "version": "4.1.0"}])
    self.assertFalse(diagnose(self.root)["projects"][0]["dependencies"])
    self.assertEqual(sdk_version("auto", None, self.root, "api/pom.xml"), "4.1.0")
    self.assertEqual(dependencies(self.api / "pom.xml", exercise=True)[1][0][2], "")
    self.assertIsNone(diagnose(self.api)["projects"][0]["dependencies"][0]["version"])

  def test_inherited_dependency_and_overridden_scope(self):
    parent = self.root / "pom.xml"
    parent.write_text(parent.read_text().replace("</project>", f"""
      <dependencies><dependency>{self.sdk}</dependency></dependencies></project>"""))
    mid = self.api / "pom.xml"
    mid.write_text(f"""<project><parent>{self.parent}</parent><artifactId>api</artifactId>
      <properties><wx>4.7.0</wx></properties></project>""")
    app = self.api / "app"
    app.mkdir()
    child = app / "pom.xml"
    ref = self.parent.replace("shop", "api")
    child.write_text(f"<project><parent>{ref}</parent></project>")
    row = diagnose(self.root)["projects"][-1]
    self.assertEqual(row["mavenParents"], ["api/pom.xml", "pom.xml"])
    self.assertEqual(row["dependencies"], [{"artifact": "weixin-java-miniapp", "version": "4.7.0"}])
    child.write_text(f"""<project><parent>{ref}</parent>
      <dependencies><dependency>{self.sdk}<scope>test</scope></dependency></dependencies></project>""")
    self.assertFalse(diagnose(self.root)["projects"][-1]["dependencies"])

  def test_local_parent_cycle_does_not_supply_versions(self):
    parent = self.root / "pom.xml"
    parent.write_text(f"""<project>{self.parent}
      <parent>{self.parent.replace('shop', 'api')}<relativePath>api</relativePath></parent>
      <properties><java.version>17</java.version></properties></project>""")
    row = self.child()
    self.assertIsNone(row["java"])
    self.assertNotIn("mavenParents", row)

  def test_auto_does_not_substitute_another_products_version(self):
    pay = self.sdk.replace("miniapp", "pay")
    self.child("<version>${unknown}</version>", other=f"<dependency>{pay}</dependency>")
    with self.assertRaisesRegex(ValueError, "唯一版本"):
      sdk_version("auto", None, self.root, "api/pom.xml")

  def test_nearest_declaration_and_unknown_values(self):
    def version(*args, **kwargs):
      return self.child(*args, **kwargs)["dependencies"][0]["version"]
    self.assertEqual(version(extra="<properties><wx>4.8.0</wx></properties>"), "4.8.0")
    self.assertEqual(version("<version>4.7.0</version>"), "4.7.0")
    self.assertIsNone(version("<version>4.${unknown}</version>"))
    self.assertIsNone(version(extra="<properties><wx>${sdk}</wx></properties>"))
    for attribute in ("<classifier>sources</classifier>", "<type>test-jar</type>", "<type>pom</type>"):
      self.assertFalse(self.child(attribute)["dependencies"])
    management = f"""<dependencyManagement><dependencies><dependency>{self.sdk}
      <version>4.7.0</version><scope>runtime</scope></dependency></dependencies></dependencyManagement>"""
    row = self.child(extra=management)
    self.assertFalse(row["dependencies"])
    self.assertEqual(row["findings"][0]["code"], "runtime_only_dependency")
    self.assertEqual(version("<scope>compile</scope>", extra=management), "4.7.0")

  def test_bom_import_is_not_an_expanded_dependency_list(self):
    bom = self.sdk.replace("weixin-java-miniapp", "wx-java-bom")
    parent = self.root / "pom.xml"
    parent.write_text(f"""<project>{self.parent}<packaging>pom</packaging>
      <dependencyManagement><dependencies><dependency>{bom}<version>4.8.0</version>
        <type>pom</type><scope>import</scope></dependency></dependencies></dependencyManagement></project>""")
    row = self.child()
    self.assertEqual(row["dependencies"], [{"artifact": "wx-java-bom", "version": "4.8.0"},
                                          {"artifact": "weixin-java-miniapp", "version": None}])
    self.assertEqual(row["modules"], {"miniapp": ["sdk"]})
    with self.assertRaisesRegex(ValueError, "唯一版本"):
      sdk_version("auto", None, self.root, "api/pom.xml")

  def test_lookup_requires_an_in_scope_parent_with_matching_coordinates(self):
    self.assertIsNone(self.child(relative="<relativePath/>")["java"])
    for value in ("example", "shop", "1"):
      self.assertIsNone(self.child(parent=self.parent.replace(value, "other"))["java"])
    folder = self.root / "base"
    folder.mkdir()
    (self.root / "pom.xml").rename(folder / "pom.xml")

    def java(path):
      return self.child(relative=f"<relativePath>{path}</relativePath>")["java"]

    self.assertEqual(java("../base"), "1.8")
    self.assertEqual(java("../base/pom.xml"), "1.8")
    self.assertIsNone(java(str(folder / "pom.xml")))
    (self.root / "link").symlink_to(folder, target_is_directory=True)
    self.assertIsNone(java("../link/pom.xml"))
    (folder / "pom.xml").write_text("<broken>")
    self.assertIsNone(java("../base"))
    self.assertEqual(diagnose(self.root)["projects"][-1]["findings"][0]["code"], "unreadable_build")


class DiagnosticsTest(unittest.TestCase):
  def setUp(self):
    temp = tempfile.TemporaryDirectory()
    self.addCleanup(temp.cleanup)
    self.root = Path(temp.name) / "cases"
    prepare(self.root, True)

  def test_reference_builds(self):
    report = diagnose(self.root)
    modules = {p["build"].split("/")[0]: p for p in report["projects"]}
    self.assertEqual(set(modules), set(CASES))
    self.assertEqual(modules["multi"]["modules"], {"miniapp": ["multi"]})
    self.assertEqual(modules["boot3"]["java"], "17")
    self.assertEqual(modules["boot2"]["frameworks"], {"spring-boot": "2.5.15"})
    self.assertEqual(modules["solon"]["frameworks"], {"solon": "3.2.0"})
    self.assertEqual(modules["gradle"]["modules"], {"miniapp": ["sdk"]})
    self.assertEqual(modules["pay-jsapi"]["modules"], {"pay": ["sdk"]})
    self.assertEqual(modules["multi-account"]["modules"], {"mp": ["sdk"]})
    self.assertFalse(any(p["findings"] for p in modules.values()))

  def test_diagnose_without_printing_values_or_writing(self):
    module = self.root / "boot2"
    (module / "application-dev.yml").write_text("wx:\n  ma:\n    secret: never-print-me\n")
    (module / JAVA / "Old.java").write_text(
      "WxMaService ma = new WxMaServiceImpl();\nma.getUserService().getPhoneNoInfo(code);\n")
    (module / "target").mkdir()
    (module / "target/application.properties").write_text("wx.ma.app-id=test")
    before = {p: p.read_bytes() for p in module.rglob("*") if p.is_file()}
    report = diagnose(module)
    self.assertNotIn("never-print-me", json.dumps(report))
    self.assertCountEqual([f["code"] for f in report["projects"][0]["findings"]],
                          ["manual_service_with_starter", "deprecated_in_index", "miniapp_prefix_mismatch"])
    self.assertEqual(before, {p: p.read_bytes() for p in module.rglob("*") if p.is_file()})

  def test_mixed_and_unresolved(self):
    build = self.root / "gradle/build.gradle"
    build.write_text(build.read_text() + '''
implementation("com.github.binarywang:wx-java-miniapp-multi-spring-boot-starter:1.0")
implementation("com.github.binarywang:wx-java-miniapp-spring-boot-starter:$version")
''')
    result = diagnose(build.parent)["projects"][0]
    self.assertEqual(result["dependencies"][-1]["version"], None)
    self.assertCountEqual([f["code"] for f in result["findings"]],
                          ["mixed_account_modes", "mixed_declared_versions"])

  def test_changed_scope_and_dependency(self):
    project = self.root / "java"
    build = project / "pom.xml"
    build.write_text(build.read_text().replace("weixin-java-miniapp", "weixin-java-mp"))
    (project / JAVA / "Sessions.java").write_text("changed")
    result = grade(self.root, "java", None)
    self.assertFalse(result["scope"])
    self.assertFalse(result["dependencies"])
    self.assertEqual(result["compile"], "not_run")

  def test_login_preserves_the_existing_account_key(self):
    adapter = self.root / "java" / JAVA / "LoginAdapter.java"
    source = adapter.read_text()
    swapped = source.replace("sessions.issue(appId, result.getOpenid())", "sessions.issue(result.getOpenid(), appId)")
    self.assertNotEqual(swapped, source)
    adapter.write_text(swapped)
    result = grade(self.root, "java", os.environ["JAVA_HOME"])
    self.assertEqual(result["compile"], "pass")
    self.assertEqual(result["behavior"], "fail")
    self.assertEqual(result["diagnostics"][0]["file"], "LoginAcceptance.java")

  def test_gradle_declarations_ignore_examples_and_non_main_dependencies(self):
    build = self.root / "gradle/build.gradle"
    original = build.read_text()
    for declaration in ("runtimeOnly", "testImplementation", "compileOnly", "def sample =",
                        "def flag = true // implementation", "/* implementation */"):
      with self.subTest(declaration=declaration):
        build.write_text(original.replace("implementation", declaration))
        result = grade(self.root, "gradle", None)
        self.assertFalse(result["dependencies"])
        self.assertEqual(result["diagnostics"][0]["stage"], "dependencies")
    build.write_text(original.replace("implementation '", "implementation platform('").replace("'\n}", "')\n}"))
    self.assertFalse(grade(self.root, "gradle", None)["dependencies"])
    build.write_text('''plugins { id("org.springframework.boot") version "2.5.15" }
repositories { maven { url = "https://example.org/" } }
dependencies {
  implementation(platform("com.github.binarywang:wx-java-bom:4.8.0"))
  api(/* main */ "com.github.binarywang:weixin-java-miniapp")
  add("implementation", "com.github.binarywang:weixin-java-open:3")
  add("testImplementation", "com.github.binarywang:weixin-java-cp:4")
  testImplementation("com.github.binarywang:weixin-java-pay:1")
  implementation 'com.github.binarywang:weixin-java-mp:2' // "com.github.binarywang:weixin-java-cp:3"
  def sample = "implementation 'com.github.binarywang:weixin-java-store:4'"
}''')
    self.assertEqual(dependencies(build)[1], [
      ("com.github.binarywang", "wx-java-bom", "4.8.0"),
      ("com.github.binarywang", "weixin-java-miniapp", ""),
      ("com.github.binarywang", "weixin-java-open", "3"),
      ("com.github.binarywang", "weixin-java-mp", "2"),
      ("org.springframework.boot", "spring-boot", "2.5.15")])

  def test_maven_exercise_requires_a_direct_compile_dependency(self):
    build = self.root / "java/pom.xml"
    original = build.read_text()
    for scope in ("runtime", "test", "provided", "system"):
      with self.subTest(scope=scope):
        build.write_text(original.replace("</dependency>", f"<scope>{scope}</scope></dependency>"))
        self.assertFalse(grade(self.root, "java", None)["dependencies"])
    build.write_text(original.replace("</dependency>", "<scope>compile</scope></dependency>"))
    self.assertTrue(grade(self.root, "java", None)["dependencies"])

  def test_reject_incorrect_candidate(self):
    adapter = self.root / "java" / JAVA / "LoginAdapter.java"
    adapter.write_text(adapter.read_text().replace("config.getAppid()", '"constant"'))
    result = grade(self.root, "java", os.environ["JAVA_HOME"])
    self.assertEqual(result["compile"], "pass")
    self.assertEqual(result["behavior"], "fail")
    self.assertEqual(result["diagnostics"][0]["file"], "LoginAcceptance.java")
    self.assertEqual(result["diagnostics"][0]["stage"], "behavior")
    self.assertGreater(result["diagnostics"][0]["line"], 0)
    self.assertNotIn("constant", json.dumps(result))
    adapter.write_text(adapter.read_text().replace("getSessionInfo(", "notAnApi("))
    result = grade(self.root, "java", os.environ["JAVA_HOME"])
    self.assertEqual(result["compile"], "fail")
    self.assertEqual(result["behavior"], "not_run")
    failure, = result["diagnostics"]
    self.assertEqual(failure["file"], "LoginAdapter.java")
    self.assertTrue(failure["code"].startswith("compiler.err."))
    self.assertIn("notAnApi(", adapter.read_text().splitlines()[failure["line"] - 1])
    self.assertNotIn("notAnApi", json.dumps(result))
    self.assertNotIn(str(self.root), json.dumps(result))

  def test_configuration_mistakes(self):
    for case, correct, broken in (("boot2", "wx.miniapp.", "wx.ma."),
                                  ("multi", "WX_NORTH_SECRET", "WX_SOUTH_SECRET")):
      with self.subTest(case=case):
        config = self.root / case / CONFIG
        source = config.read_text()
        self.assertIn(correct, source)
        config.write_text(source.replace(correct, broken))
        result = grade(self.root, case, os.environ["JAVA_HOME"])
        self.assertTrue(result["dependencies"] and result["scope"])
        self.assertEqual(result["compile"], "pass")
        self.assertEqual(result["configuration"], "fail")
        self.assertEqual(result["behavior"], "pass")
        self.assertEqual(result["diagnostics"][0]["stage"], "configuration")
        self.assertIn("application.properties", result["diagnostics"][0]["next"])
        self.assertNotIn(broken, json.dumps(result))
        self.assertEqual(report([result], "candidate")["passed"], 0)

  def test_regression_comparison(self):
    passed = dict(case="java", dependencies=True, scope=True, compile="pass", configuration="not_required",
                  behavior="pass")
    failed = dict(passed, case="pay-refund", behavior="fail")
    original = report([passed, failed], "candidate")
    changed = report([dict(failed, behavior="pass"), dict(passed, compile="fail", behavior="not_run")], "candidate")
    self.assertEqual(changed["passRate"], 0.5)
    diff = compare_reports(original, changed)
    self.assertEqual(diff["regressions"], ["java"])
    self.assertEqual(diff["improvements"], ["pay-refund"])
    self.assertEqual(diff["passRateDelta"], 0)
    for invalid in [report([passed], "candidate"), dict(original, kind="reference"),
                    dict(original, sdkVersion="0.0.0"), dict(original, passed=2)]:
      with self.assertRaises(ValueError):
        compare_reports(original, invalid)

  def test_reports_must_use_the_same_grading_rules(self):
    current = report([dict(case="java", dependencies=True, scope=True, compile="pass", behavior="pass",
                           configuration="not_required")], "candidate")
    previous = dict(current)
    self.assertEqual(previous.pop("rubricVersion"), 2)
    self.assertEqual(compare_reports(previous, previous)["passRateDelta"], 0)
    with self.assertRaisesRegex(ValueError, "评分规则"):
      compare_reports(previous, current)
    for invalid in (True, "2", 99):
      with self.assertRaises(ValueError):
        compare_reports(current, dict(current, rubricVersion=invalid))

  def test_comparison_rejects_malformed_results(self):
    row = dict(case="java", dependencies=True, scope=True, compile="pass", behavior="pass",
               configuration="not_required")
    valid = report([row], "candidate")
    for invalid in [dict(valid, total=True), dict(valid, format=True), dict(valid, passed=True),
                    report([dict(row, dependencies="false")], "candidate"),
                    report([dict(row, scope=1)], "candidate"),
                    report([dict(row, compile="not_run")], "candidate"),
                    report([dict(row, behavior="unknown")], "candidate"),
                    report([dict(row, configuration="pass")], "candidate"),
                    dict(valid, results=[dict(row, **{"pass": 1})])]:
      with self.subTest(invalid=invalid), self.assertRaises(ValueError):
        compare_reports(valid, invalid)

  def test_prepare_only_exposes_the_task_and_existing_components(self):
    trial = self.root.parent / "trial"
    prepare(trial, cases=["pay-notify", "multi-account"])
    self.assertEqual({path.name for path in trial.iterdir()}, {"pay-notify", "multi-account"})
    self.assertEqual([p.name for p in trial.rglob("*.java")], ["Order.java"])
    for project in trial.iterdir():
      self.assertNotIn("com.github.binarywang", (project / "pom.xml").read_text())
      self.assertNotIn("Acceptance", (project / "TASK.md").read_text())
    with self.assertRaises(FileExistsError):
      prepare(trial)

  def test_business_exercises_reject_compilable_mistakes(self):
    mistakes = [
      ("pay-jsapi", "Checkout", "amount.setTotal(order.cents)", "amount.setTotal(order.cents / 100)"),
      ("pay-notify", "Notify", "order.credit(tx)", "true"),
      ("pay-refund", "Refund", "return false;", "return refund.confirm();"),
      ("pay-refund-followup", "RefundFollowup", "return status;", "refund.confirm(); return status;"),
      ("pay-refund-followup", "RefundFollowup", "event.getAmount().getRefund()", "event.getAmount().getPayerRefund()"),
      ("pay-refund-followup", "RefundFollowup", "return refund.confirm();", "refund.confirm(); return true;"),
      ("mp-message", "Message", ".toUser(in.getFromUser())", ".toUser(in.getToUser())"),
      ("multi-account", "Account", "WxMpConfigStorageHolder.remove();", ""),
    ]
    for case, name, correct, broken in mistakes:
      with self.subTest(case=case):
        adapter = self.root / case / JAVA / (name + "Adapter.java")
        source = adapter.read_text()
        self.assertIn(correct, source)
        try:
          adapter.write_text(source.replace(correct, broken, 1))
          result = grade(self.root, case, os.environ["JAVA_HOME"])
        finally:
          adapter.write_text(source)
        self.assertTrue(result["scope"] and result["dependencies"])
        self.assertEqual(result["compile"], "pass")
        self.assertEqual(result["behavior"], "fail")


if __name__ == "__main__":
  unittest.main()
