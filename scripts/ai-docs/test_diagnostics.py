import json
import os
from pathlib import Path
import subprocess
import sys
import tempfile
import unittest
from unittest.mock import patch
from zipfile import ZipFile

from doctor import dependencies, diagnose
from evaluate import (ALL_CASES, CASES, CONFIG, JAVA, catalog, compare_reports, diagnostic, grade, prepare, report,
                      full_suite, reference_groups, response_checks, summarize, trial_info, validated_cases)
from launch import sdk_version
from maven import read_pom
from plan import ROOT, plan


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

  def test_ci_version_parent_chain_supplies_managed_sdk_only(self):
    parent = self.root / "pom.xml"
    original = parent.read_text().replace("<properties>", """<properties>
      <revision>1.2.3</revision><sha1/><changelist>-SNAPSHOT</changelist>""")
    app = self.api / "app"
    app.mkdir()
    for expression in ("${revision}", "${revision}${sha1}${changelist}", "1.2.3${changelist}"):
      with self.subTest(expression=expression):
        coords = self.parent.replace(">1<", ">" + expression + "<")
        parent.write_text(original.replace(self.parent, coords))
        (self.api / "pom.xml").write_text(f"""<project><parent>{coords}</parent><artifactId>api</artifactId>
          <packaging>pom</packaging><properties><wx>4.8.0</wx></properties></project>""")
        (app / "pom.xml").write_text(f"""<project><parent>{coords.replace("shop", "api")}</parent>
          <dependencies><dependency>{self.sdk}</dependency></dependencies></project>""")
        row = diagnose(self.root)["projects"][-1]
        self.assertEqual(row["mavenParents"], ["api/pom.xml", "pom.xml"])
        self.assertEqual(row["java"], "1.8")
        self.assertEqual(row["frameworks"], {"spring-boot": "2.1.5.RELEASE"})
        self.assertEqual(row["dependencies"], [{"artifact": "weixin-java-miniapp", "version": "4.8.0"}])
        self.assertEqual(sdk_version("auto", None, self.root, "api/app/pom.xml"), "4.8.0")

  def test_ci_version_parent_requires_an_exact_supported_expression(self):
    parent = self.root / "pom.xml"
    original = parent.read_text()
    for value, replacement in (("1", "${unknown}"), ("1", "${revision}${other}"),
                               ("shop", "${revision}"), ("example", "${revision}")):
      coords = self.parent.replace(value, replacement)
      parent.write_text(original.replace(self.parent, coords))
      self.assertNotIn("mavenParents", self.child(parent=coords))
    coords = self.parent.replace(">1<", ">${revision}<")
    parent.write_text(original.replace(self.parent, coords))
    self.assertNotIn("mavenParents", self.child(parent=coords.replace("${revision}", "${revision}${changelist}")))
    self.assertNotIn("mavenParents", self.child(parent=coords, relative="<relativePath/>"))
    self.assertNotIn("mavenParents", self.child())

  def test_project_version_is_resolved_for_the_declaring_module(self):
    parent = self.root / "pom.xml"
    parent.write_text(parent.read_text().replace("${sdk}", "${project.version}"))
    self.assertEqual(self.child()["dependencies"][0]["version"], "1")
    child = self.child(extra="<version>4.8.0</version>")
    self.assertEqual(child["dependencies"][0]["version"], "4.8.0")
    self.assertEqual(sdk_version("auto", None, self.root, "api/pom.xml"), "4.8.0")
    # A normal project version cannot supply a missing SDK version implicitly.
    unmanaged = self.child(extra="<version>4.8.0</version>", relative="<relativePath/>")
    self.assertIsNone(unmanaged["dependencies"][0]["version"])

  def test_explicit_project_version_handles_ci_values_and_unresolved_references(self):
    def version(project_version, props=""):
      self.api.joinpath("pom.xml").write_text(f"""<project><version>{project_version}</version>
        <properties>{props}<wx.version>${{project.version}}</wx.version></properties>
        <dependencies><dependency>{self.sdk}<version>${{wx.version}}</version></dependency></dependencies></project>""")
      return diagnose(self.api)["projects"][0]["dependencies"][0]["version"]

    ci = "${revision}${sha1}${changelist}"
    self.assertEqual(version(ci, "<revision>4.8.7</revision><sha1/><changelist>.B</changelist>"), "4.8.7.B")
    self.assertIsNone(version(ci, "<revision>4.8.7</revision><sha1/>"))
    self.assertIsNone(version("${revision}", "<revision>${project.version}</revision>"))
    self.assertIsNone(version("${unknown}"))

  def test_repository_starter_uses_inherited_project_version(self):
    starter = ROOT / "spring-boot-starters/wx-java-miniapp-spring-boot-starter/pom.xml"
    expected = read_pom(ROOT / "pom.xml").findtext("version")
    self.assertIn(("com.github.binarywang", "weixin-java-miniapp", expected), dependencies(starter)[1])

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

  def test_managed_provided_scope_respects_child_override(self):
    parent = self.root / "pom.xml"
    parent.write_text(parent.read_text().replace("${sdk}</version>", "${sdk}</version><scope>provided</scope>"))
    self.assertEqual(self.child()["findings"][0]["code"], "compile_only_dependency")
    self.assertEqual(self.child("<scope>compile</scope>")["findings"], [])


class GradleCatalogTest(unittest.TestCase):
  def setUp(self):
    temp = tempfile.TemporaryDirectory()
    self.addCleanup(temp.cleanup)
    self.root = Path(temp.name).resolve()
    (self.root / "settings.gradle").write_text("include 'shop'")
    self.build = self.root / "shop/build.gradle"
    self.build.parent.mkdir()
    self.build.write_text("""plugins { id 'java-library' }
dependencies {
  implementation libs.wx.mini
  api(libs.bundles.client)
  testImplementation(libs.wx.open)
  // implementation(libs.wx.open)
  def example = "implementation(libs.wx.open)"
}""")
    self.catalog = self.root / "gradle/libs.versions.toml"
    self.catalog.parent.mkdir()
    self.catalog.write_text("""[versions]
wx = "4.8.7.B"
[libraries]
wx-mini = { module = "com.github.binarywang:wx-java-miniapp-spring-boot-starter", version.ref = "wx" }
wx-pay = { group = "com.github.binarywang", name = "weixin-java-pay", version.ref = "wx" }
wx-mp = "com.github.binarywang:weixin-java-mp:4.8.7.B"
wx-open = "com.github.binarywang:weixin-java-open:4.1.0"
[bundles]
client = ["wx-pay","wx-mp"]
""")

  def reader(self):
    from gradle_catalog import toml
    if not toml:
      self.skipTest("Python 3.11+ or tomli needed for TOML parsing")

  def module(self):
    return diagnose(self.root)["projects"][0]

  def test_catalog_matches_main_dependencies_and_reuses_starter(self):
    self.reader()
    module = self.module()
    self.assertEqual(module["gradleCatalog"], "gradle/libs.versions.toml")
    self.assertEqual(module["findings"], [])
    self.assertEqual(module["modules"], {"miniapp": ["single"], "mp": ["sdk"], "pay": ["sdk"]})
    self.assertEqual(sdk_version("auto", None, self.root, "shop/build.gradle"), "4.8.7.B")
    result = plan(ROOT, self.root, None, "miniapp-login", {})
    self.assertEqual(result["dependencies"][0]["action"], "reuse")
    self.assertEqual(result["dependencies"][0]["artifact"], "wx-java-miniapp-spring-boot-starter")
    self.assertEqual(dependencies(self.build, exercise=True)[1], [])

  def test_kotlin_aliases_plugin_bom_and_runtime_only(self):
    self.reader()
    self.catalog.write_text(self.catalog.read_text().replace("[libraries]", """[plugins]
spring-boot = { id = "org.springframework.boot", version = "3.2.5" }
[libraries]
wx-bom = "com.github.binarywang:wx-java-bom:4.8.7.B" """))
    self.build = self.build.rename(self.build.with_name("build.gradle.kts"))
    script = """plugins { alias(libs.plugins.spring.boot) }
dependencies {
  implementation(platform(libs.wx.bom))
  add("implementation", libs.wx.mp)
  runtimeOnly(libs.wx.pay)
  testImplementation(libs.wx.nonexistent)
}"""
    self.build.write_text(script)
    module = self.module()
    self.assertEqual(module["frameworks"], {"spring-boot": "3.2.5"})
    self.assertEqual([d["artifact"] for d in module["dependencies"]], ["wx-java-bom", "weixin-java-mp"])
    self.assertEqual([f["code"] for f in module["findings"]], ["runtime_only_dependency"])
    self.build.write_text(script.replace("boot)", "boot) apply false"))
    self.assertEqual(self.module()["frameworks"], {})

  def test_missing_reader_never_hides_explicit_coordinates(self):
    self.build.write_text(self.build.read_text() + "\nimplementation 'com.github.binarywang:weixin-java-mp:4.8.0'")
    with patch("gradle_catalog.toml", None):
      module = self.module()
      self.assertEqual(module["modules"], {"mp": ["sdk"]})
      self.assertEqual(module["findings"][0]["detail"], "reader")
      with self.assertRaises(ValueError):
        sdk_version("auto", None, self.root)
      result = plan(ROOT, self.root, None, "miniapp-login", {})
      self.assertEqual(result["dependencies"][0]["action"], "review")

  def test_disabled_plugin_in_root_and_enabled_child_use_different_artifacts(self):
    (self.root / "build.gradle.kts").write_text(
      'plugins { id("org.springframework.boot") version "3.2.5" /* root */ apply false }')
    self.build.write_text("plugins { id 'org.springframework.boot' }")
    root, app = diagnose(self.root)["projects"]
    self.assertEqual(root["frameworks"], {})
    self.assertEqual(app["frameworks"], {"spring-boot": None})
    for row, artifact in ((root, "weixin-java-miniapp"), (app, "wx-java-miniapp-spring-boot-starter")):
      result = plan(ROOT, self.root, None, "miniapp-login", {}, build=row["build"])
      self.assertEqual(result["dependencies"][0]["artifact"], artifact)

  def test_only_direct_active_boot_plugins_count(self):
    for script in ('plugins { id("org.springframework.boot") version("3.2.5") apply(false) }',
                   "plugins { id 'org.springframework.boot' version '2.5.15' apply false }",
                   'plugins { id("org.springframework.boot") version libs.versions.boot.get() apply false }',
                   'plugins { id("org.springframework.boot") apply false }',
                   """def sample = "id 'org.springframework.boot' version '2.5.15'" """,
                   """// plugins { id("org.springframework.boot") version "3.2.5" }"""):
      with self.subTest(script=script):
        self.build.write_text(script)
        self.assertEqual(self.module()["frameworks"], {})
    for script, version in [('plugins { id("org.springframework.boot") }', None),
                            ('plugins { id("org.springframework.boot") version("3.2.5") }', "3.2.5"),
                            ("plugins { id 'org.springframework.boot' version '2.5.15' }", "2.5.15"),
                            ('plugins { id("org.springframework.boot") version "$bootVersion" }', None),
                            ('apply(plugin = "org.springframework.boot")', None),
                            ("apply plugin: 'org.springframework.boot'", None)]:
      with self.subTest(script=script):
        self.build.write_text(script)
        self.assertEqual(self.module()["frameworks"], {"spring-boot": version})

  def test_version_constraints_do_not_supply_a_compile_dependency(self):
    self.build.write_text("""plugins { id 'java-library' }
dependencies {
  constraints /* keep this block */ {
    implementation("com.github.binarywang:wx-java-miniapp-spring-boot-starter:4.8.7.B") {
      because("private-value }")
      version { strictly("4.8.7.B") }
    }
    api 'com.github.binarywang:weixin-java-mp:4.8.0'
    testImplementation 'com.github.binarywang:weixin-java-store:4.8.0'
  }
  constraints.add("implementation", "com.github.binarywang:weixin-java-pay:4.1.0")
}""")
    module = self.module()
    self.assertEqual(module["dependencies"], [])
    self.assertEqual(module["modules"], {})
    self.assertEqual(module["frameworks"], {})
    self.assertNotIn("private-value", json.dumps(module))
    self.assertEqual([(f["code"], f["detail"]) for f in module["findings"]],
                     [("gradle_constraint_only", name) for name in
                      ("weixin-java-mp", "weixin-java-pay", "wx-java-miniapp-spring-boot-starter")])
    with self.assertRaisesRegex(ValueError, "唯一版本"):
      sdk_version("auto", None, self.root)
    result = plan(ROOT, self.root, None, "miniapp-login", {})
    self.assertEqual(result["dependencies"][0]["action"], "consider")
    self.assertFalse(result["dependencies"][0]["existing"])
    self.assertTrue(any("constraints" in note for note in result["notes"]))

  def test_catalog_constraints_and_real_dependencies_are_independent(self):
    self.reader()
    self.build = self.build.rename(self.build.with_name("build.gradle.kts"))
    self.build.write_text("""dependencies {
  val example = "constraints {"
  constraints {
    implementation(libs.wx.mini)
    add("implementation", libs.wx.pay)
    api("com.github.binarywang:weixin-java-mp:4.1.0")
  }
  // constraints {
  implementation(libs.wx.mp)
  runtimeOnly(libs.wx.pay)
}""")
    module = self.module()
    self.assertEqual(module["dependencies"], [{"artifact": "weixin-java-mp", "version": "4.8.7.B"}])
    self.assertEqual(module["modules"], {"mp": ["sdk"]})
    self.assertEqual({f["code"] for f in module["findings"]}, {"gradle_constraint_only", "runtime_only_dependency"})
    self.assertEqual(sdk_version("auto", None, self.root), "4.8.7.B")
    self.assertEqual(plan(ROOT, self.root, None, "mp-oauth", {})["dependencies"][0]["action"], "reuse")

  def test_compile_only_checks_the_same_artifact_across_all_scopes(self):
    self.reader()
    self.build.write_text("dependencies { compileOnly(libs.wx.mini); runtimeOnly(libs.wx.pay) }")
    self.assertEqual({f["code"] for f in self.module()["findings"]},
                     {"runtime_only_dependency", "compile_only_dependency"})
    for other in ("runtimeOnly", "implementation", "api"):
      for order in (["compileOnly", other], [other, "compileOnly"]):
        self.build.write_text("dependencies { " + "; ".join(k + "(libs.wx.mini)" for k in order) + " }")
        self.assertFalse(self.module()["findings"], order)

  def test_distinct_runtime_version_prevents_guessing_the_guide(self):
    self.reader()
    self.build.write_text("""dependencies {
      compileOnly(libs.wx.pay)
      runtimeOnly("com.github.binarywang:weixin-java-pay:4.1.0")
    }""")
    module = self.module()
    self.assertEqual(module["dependencies"], [{"artifact": "weixin-java-pay", "version": "4.8.7.B"}])
    issue, = module["findings"]
    self.assertEqual((issue["code"], issue["detail"]), ("runtime_version_mismatch", "weixin-java-pay"))
    with self.assertRaisesRegex(ValueError, "运行时"):
      sdk_version("auto", None, self.root)
    self.assertEqual(sdk_version("4.8.0", None, self.root), "4.8.0")
    self.build.write_text(self.build.read_text().replace("4.1.0", "$unresolvedVersion"))
    self.assertFalse(self.module()["findings"])
    self.assertNotIn("unresolvedVersion", json.dumps(self.module()))
    self.build.write_text("""dependencies {
      runtimeOnly("com.github.binarywang:weixin-java-pay:4.1.0")
      api(libs.wx.mp)
    }""")
    self.assertEqual(sdk_version("auto", None, self.root), "4.8.7.B")
    self.assertEqual([f["code"] for f in self.module()["findings"]], ["runtime_only_dependency"])

  def test_invalid_or_out_of_scope_catalog(self):
    self.reader()
    original = self.catalog.read_text()
    for malformed in ("[invalid private-value", "[libraries]\nwx-mini = 1", "libraries = 123",
                      original.replace('wx = "4.8.7.B"', 'secret = "private-value"')):
      self.catalog.write_text(malformed)
      module = self.module()
      self.assertNotIn("private-value", json.dumps(module))
      self.assertIn("unresolved_gradle_catalog", [f["code"] for f in module["findings"]])
      with self.assertRaises(ValueError):
        sdk_version("auto", None, self.root)
    self.catalog.write_text(original)
    self.assertEqual(diagnose(self.build.parent)["projects"][0]["dependencies"], [])
    settings = self.build.parent / "settings.gradle.kts"
    settings.touch()
    self.assertEqual(self.module()["dependencies"], [])
    settings.unlink()
    real = self.catalog.rename(self.root / "other.toml")
    self.catalog.symlink_to(real)
    self.assertEqual(self.module()["dependencies"], [])
    self.catalog.unlink()
    self.catalog.parent.rmdir()
    folder = self.root / "catalog"
    folder.mkdir()
    real.rename(folder / self.catalog.name)
    self.catalog.parent.symlink_to(folder, target_is_directory=True)
    self.assertEqual(self.module()["dependencies"], [])


class EvaluationCatalogTest(unittest.TestCase):
  def test_catalog_covers_all_tasks_and_reports_unmapped_guides(self):
    data = catalog()
    self.assertEqual(data["status"], "catalog")
    self.assertEqual([row["case"] for row in data["cases"]], list(ALL_CASES))
    self.assertEqual([row["case"] for row in data["cases"] if row["default"]], list(CASES))
    guides = {row["id"] for row in data["scenarios"]}
    self.assertEqual(guides, {path.stem for path in (ROOT / "docs/ai/scenarios").glob("*.md")})
    for row in data["cases"]:
      self.assertTrue(set(row["scenarios"]) <= guides)
    login = {row["case"]: row for row in catalog(["miniapp-login"])["cases"]}
    self.assertEqual(login["boot3"]["java"], 17)
    self.assertEqual(login["gradle"]["build"], "gradle")
    self.assertTrue(login["boot2-web"]["candidateTests"])
    self.assertTrue(login["multi"]["configuration"])
    self.assertNotIn("multi-tenant", login)
    self.assertIn("miniapp-phone", login["miniapp-login-phone"]["scenarios"])

  def test_full_suite_requires_complete_coverage(self):
    self.assertEqual(full_suite(), list(ALL_CASES))
    with patch.dict(ALL_CASES):
      del ALL_CASES["pay-transfer"]
      with self.assertRaisesRegex(ValueError, "pay-transfer"):
        full_suite()
    with patch.dict(ALL_CASES, {"orphan": ALL_CASES["pay-transfer"]}):
      with self.assertRaisesRegex(ValueError, "orphan"):
        full_suite()

  def test_all_cli_preserves_default_scope_and_requires_explicit_trust(self):
    def cli(*args):
      return subprocess.run([sys.executable, "-B", ROOT / "scripts/ai-docs/evaluate.py", *args],
                            capture_output=True, text=True, timeout=30)

    with tempfile.TemporaryDirectory() as tmp:
      root = Path(tmp)
      for name, flags, expected in [("all", ["--all"], ALL_CASES), ("default", [], CASES),
                                    ("pair", ["--case", "java", "--case", "gradle"], ["java", "gradle"])]:
        directory = root / name
        prepared = cli("prepare", directory, *flags)
        self.assertEqual(prepared.returncode, 0, prepared.stderr)
        self.assertEqual({path.name for path in directory.iterdir()}, set(expected))
        scored = cli("score", directory, "--trusted", *flags)
        self.assertEqual(scored.returncode, 1, scored.stderr)
        data = json.loads(scored.stdout)
        self.assertEqual(list(validated_cases(data)), list(expected))
        self.assertEqual(data["passed"], 0)
      for args in [("score", root, "--all"), ("baseline", "--all", "--case", "java"),
                   ("prepare", root / "bad", "--all", "--case", "java"),
                   ("score", root, "--trusted", "--all", "--case", "java"),
                   ("baseline", "--report-dir", root),
                   ("baseline", "--all", "--report-dir", root, "--report", root / "out.json")]:
        self.assertEqual(cli(*args).returncode, 2, args)
      self.assertFalse((root / "bad").exists())

  def test_full_baseline_preserves_failed_results_and_reports_without_jdks(self):
    with tempfile.TemporaryDirectory() as tmp:
      root = Path(tmp)
      groups = reference_groups(root)
      command = [sys.executable, "-B", ROOT / "scripts/ai-docs/evaluate.py", "baseline", "--all", "--report-dir", root]
      run = subprocess.run(command, capture_output=True, text=True, timeout=30,
                           env={**os.environ, "JAVA_HOME": "", "JAVA17_HOME": ""})
      self.assertEqual(run.returncode, 1, run.stderr)
      self.assertEqual(set(root.iterdir()), set(groups))
      for path, cases in groups.items():
        data = json.loads(path.read_text())
        self.assertEqual(list(validated_cases(data)), cases)
        self.assertEqual(data["passed"], 0)
        self.assertTrue(all(row["compile"] == "not_run" for row in data["results"]))
      self.assertEqual(json.loads(run.stdout), json.loads((root / "wxjava-reference-all.json").read_text()))

  def test_reference_groups_keep_legacy_names_and_reject_overwrite(self):
    with tempfile.TemporaryDirectory() as tmp:
      root = Path(tmp)
      groups = reference_groups(root)
      self.assertEqual(groups.pop(root / "wxjava-reference-all.json"), list(ALL_CASES))
      self.assertEqual(groups.pop(root / "wxjava-reference.json"), list(CASES))
      self.assertEqual(groups[root / "wxjava-reference-web.json"], ["boot2-web"])
      self.assertEqual(groups[root / "wxjava-reference-app.json"], ["pay-app"])
      self.assertEqual(sorted(groups.values()), [[case] for case in sorted(ALL_CASES.keys() - CASES.keys())])
      existing = root / "wxjava-reference-app.json"
      existing.write_text("keep")
      with self.assertRaises(ValueError):
        reference_groups(root)
      self.assertEqual(existing.read_text(), "keep")

  def test_mp_message_exercises_preserve_the_requested_mode(self):
    for phrase, encrypted in (("公众号安全模式接收文本消息并自动回复", True),
                              ("公众号消息回调需要 msg_signature", True),
                              ("公众号兼容模式回调", True), ("公众号回调不加密", False)):
      with self.subTest(phrase=phrase):
        result = catalog(query=phrase)
        case, = result["cases"]
        self.assertEqual(case["case"], "mp-message-encrypted" if encrypted else "mp-message")
        self.assertEqual(case["mpEncrypted"], encrypted)
        self.assertEqual(result["constraints"]["mpEncrypted"], encrypted)
    self.assertEqual([row["case"] for row in catalog(query="公众号接收文本消息")["cases"]],
                     ["mp-message", "mp-message-encrypted"])
    self.assertEqual(catalog(query="公众号收到消息后回复，明文还是安全模式")["status"], "clarify")
    with patch.dict(ALL_CASES):
      del ALL_CASES["mp-message-encrypted"]
      self.assertEqual(catalog(query="公众号安全模式回调")["status"], "no_exercise")

  def test_project_mp_callback_mode_uses_only_the_selected_module(self):
    with tempfile.TemporaryDirectory() as tmp:
      root = Path(tmp)
      for module in ("app", "other"):
        (root / module).mkdir()
        (root / module / "pom.xml").write_text("<project/>")
      tests = root / "app/src/test/resources"
      tests.mkdir(parents=True)
      (tests / "application.yml").write_text("wx:\n  mp:\n    aes-key: ignored")
      (root / "other/application-prod.properties").write_text("wx.mp.aesKey=PRIVATE_FIXTURE_VALUE")

      def select(module, *args):
        command = [sys.executable, "-B", str(ROOT / "scripts/ai-docs/wxjava.py"), "exercises",
                   "--project", tmp, "--build", module + "/pom.xml", *args]
        output = subprocess.check_output(command, text=True)
        self.assertNotIn("PRIVATE_FIXTURE_VALUE", output)
        return json.loads(output)

      request = "Java 8 Maven 公众号接收文本消息并自动回复"
      self.assertEqual(len(select("app", "--query", request)["cases"]), 2)
      for args in (("--query", request), ("--scenario", "mp-message")):
        result = select("other", *args)
        self.assertEqual(result["status"], "clarify")
        self.assertIn("wx.mp.aes-key", result["question"])
        self.assertFalse(result["cases"])
      encrypted = select("other", "--query", request + "，采用安全模式")
      self.assertEqual([row["case"] for row in encrypted["cases"]], ["mp-message-encrypted"])
      plain = select("other", "--query", "公众号明文回调")
      self.assertEqual([row["case"] for row in plain["cases"]], ["mp-message"])
      self.assertIn("wx.mp.aes-key", str(plain["notes"]))
      self.assertNotIn("notes", select("app", "--query", "公众号明文回调"))
      self.assertEqual(select("other", "--query", "公众号网页授权")["status"], "matched")
      self.assertEqual(select("other", "--query", "Gradle 公众号接收文本消息")["status"], "clarify")
      self.assertEqual(select("other", "--query", "JDK 17 公众号安全模式接收文本消息")["status"], "no_exercise")
      self.assertEqual(select("other")["status"], "matched")

  def test_bound_openid_exercises_skip_identity_and_order_lookup(self):
    phrase = "已有小程序 OpenID，只接 JSAPI 下单和支付通知"
    self.assertEqual(catalog(query=phrase)["status"], "clarify")
    self.assertEqual(catalog(query=phrase + "，普通商户 V3，只收款"), catalog(["pay-jsapi", "pay-notify"]))
    self.assertEqual(catalog(query="小程序已有 OpenID，只查支付状态"), catalog(["pay-order-query"]))
    self.assertEqual(catalog(query="已有公众号 OpenID，只接支付回调"), catalog(["pay-notify"]))

  def test_openid_checkout_exercises_follow_the_selected_client(self):
    for phrase, identity in (("微信内 H5 网页获取 OpenID 后发起支付", "mp-oauth"),
                             ("小程序登录获取 OpenID 后调起微信支付", "miniapp-login")):
      self.assertEqual(catalog(query=phrase)["status"], "clarify")
      self.assertEqual(catalog(query=phrase + "，普通商户 V3，只收款"),
                       catalog([identity, "pay-jsapi", "pay-notify"]))
    self.assertEqual(catalog(query="企业微信内 H5 获取 OpenID 后支付")["status"], "clarify")

  def test_callback_verification_catalog_keeps_both_exercises(self):
    for query in ("支付和退款回调，验签后处理", "退款和支付的异步通知都接入"):
      self.assertEqual(catalog(query=query), catalog(["pay-notify", "pay-refund-notify"]))
    self.assertEqual(catalog(query="前端支付和退款回调都要接")["status"], "clarify")

  def test_catalog_matches_combined_and_partial_requests_once(self):
    result = catalog(query="查退款和退款通知")
    self.assertEqual(result["status"], "matched")
    self.assertEqual([row["case"] for row in result["cases"]], ["pay-refund-followup"])
    self.assertEqual(result, catalog(["pay-refund-query", "pay-refund-notify", "pay-refund-query"]))
    self.assertEqual([row["case"] for row in catalog(query="网站扫码登录")["cases"]], ["website-login"])
    both = catalog(["mp-oauth", "mp-js-sdk"])
    self.assertEqual(both["status"], "matched")
    self.assertEqual([row["case"] for row in both["cases"]], ["mp-oauth", "mp-js-sdk"])
    with patch.dict(ALL_CASES):
      del ALL_CASES["mp-js-sdk"]
      partial = catalog(["mp-oauth", "mp-js-sdk"])
      missing = catalog(query="mp-js-sdk")
      self.assertEqual(missing["status"], "no_exercise")
      self.assertEqual(missing["cases"], [])
    self.assertEqual(partial["status"], "partial")
    self.assertEqual([row["hasExercise"] for row in partial["scenarios"]], [True, False])
    self.assertEqual([row["case"] for row in partial["cases"]], ["mp-oauth"])
    with self.assertRaises(ValueError):
      catalog(["mp-oauth", "unknown"])

  def test_exercises_respect_explicit_project_constraints(self):
    for stack, expected in [
        ("Spring Boot 3.2", ["boot3"]), ("JDK 17", ["boot3"]),
        ("Java 1.8 Gradle", ["gradle"]), ("Solon", ["solon"]),
        ("Spring Boot 2 单账号", ["boot2", "boot2-web"]),
        ("Spring Boot 2 多账号", ["multi-tenant"]),
        ("Java 8 Boot 3", []), ("Gradle Spring Boot 3", []),
        ("Spring Boot 4", []), ("Spring Boot 3 多账号", [])]:
      with self.subTest(stack=stack):
        result = catalog(query=stack + " 小程序登录")
        self.assertEqual([row["case"] for row in result["cases"]], expected)
        self.assertEqual(result["status"], "matched" if expected else "no_exercise")
        self.assertEqual(result["scenarios"][0]["hasExercise"], bool(expected))
    self.assertEqual([row["case"] for row in catalog(query="公众号多账号")["cases"]], ["multi-account"])
    self.assertEqual(catalog(query="Spring Boot 2 或 Spring Boot 3 小程序登录")["status"], "clarify")
    self.assertEqual(catalog(query="不用 Gradle 的小程序登录")["status"], "clarify")
    self.assertEqual(catalog(query="Spring Boot 3 微信登录")["status"], "clarify")
    self.assertEqual(catalog(query="Java 8 微信支付 V3 单笔退款查询")["status"], "matched")

  def test_project_catalog_uses_existing_starter_and_rejects_unknown_build(self):
    with tempfile.TemporaryDirectory() as tmp:
      root = Path(tmp) / "shop"
      prepare(root, True, ["multi"])
      cli = [sys.executable, "-B", str(ROOT / "scripts/ai-docs/evaluate.py"), "catalog",
             "--project", str(root), "--scenario", "miniapp-login"]
      result = json.loads(subprocess.check_output(cli))
      self.assertEqual([row["case"] for row in result["cases"]], ["multi"])
      invalid = subprocess.run(cli + ["--build", "missing/pom.xml"], capture_output=True)
      self.assertEqual(invalid.returncode, 2)
      (root / "multi/pom.xml").write_text("<broken>")
      self.assertEqual(json.loads(subprocess.check_output(cli))["status"], "clarify")

  def test_project_catalog_keeps_product_specific_sdk_or_starter(self):
    with tempfile.TemporaryDirectory() as tmp:
      root = Path(tmp) / "shop"
      prepare(root, True, ["java"])
      cli = [sys.executable, "-B", str(ROOT / "scripts/ai-docs/wxjava.py"), "exercises",
             "--project", str(root), "--scenario", "miniapp-login"]

      def select(*options):
        return json.loads(subprocess.check_output(cli + list(options)))

      combined = select("--scenario", "mp-oauth")
      self.assertEqual([row["case"] for row in combined["cases"]], ["java", "miniapp-login-phone", "mp-oauth"])
      self.assertEqual(combined["status"], "matched")
      self.assertEqual(combined["projectArtifacts"], {"miniapp": "weixin-java-miniapp"})
      self.assertEqual(select("--scenario", "multi-tenant")["status"], "partial")
      cp = root / "classpath.txt"
      jars = []
      for artifact in ("weixin-java-miniapp", "wx-java-miniapp-multi-spring-boot-starter",
                       "wx-java-miniapp-spring-boot-starter"):
        jar = root / (artifact + ".jar")
        with ZipFile(jar, "w") as archive:
          archive.writestr(f"META-INF/maven/com.github.binarywang/{artifact}/pom.properties",
                           f"artifactId={artifact}\nversion={catalog()['sdkVersion']}")
        jars.append(jar.name)
        cp.write_text("\n".join(jars))
        result = select("--classpath-file", str(cp))
        if len(jars) == 3:
          self.assertEqual(result["status"], "clarify")
          self.assertEqual(result["cases"], [])
        else:
          self.assertEqual({row["artifact"] for row in result["cases"]}, {artifact})

  def test_exercises_distinguish_declared_resolved_and_training_versions(self):
    with tempfile.TemporaryDirectory() as tmp:
      root = Path(tmp) / "shop"
      prepare(root, True, ["java"])
      pom = root / "java/pom.xml"
      original = pom.read_text()
      current = catalog()["sdkVersion"]
      previous = "4.1.0"
      cli = [sys.executable, "-B", str(ROOT / "scripts/ai-docs/wxjava.py"), "exercises",
             "--project", str(root), "--query", "小程序登录"]

      def run(*args):
        return json.loads(subprocess.check_output(cli + list(args)))

      def paused(result):
        self.assertEqual(result["status"], "clarify")
        self.assertEqual(result["cases"], [])
        self.assertEqual(result["sdkVersion"], current)

      self.assertEqual(run()["projectSdk"], {"source": "declared", "version": current})
      pom.write_text(original.replace(current, previous))
      result = run()
      paused(result)
      self.assertEqual(result["projectSdk"]["version"], previous)
      pom.write_text(original.replace(current, "${unresolved}"))
      paused(run())
      cp = root / "classpath.txt"
      args = ["--classpath-file", str(cp)]
      cp.write_text("missing.jar")
      paused(run(*args))
      for version in (previous, current):
        jar = root / f"weixin-java-miniapp-{version}.jar"
        with ZipFile(jar, "w") as archive:
          archive.writestr("META-INF/maven/com.github.binarywang/weixin-java-miniapp/pom.properties",
                           f"artifactId=weixin-java-miniapp\nversion={version}")
          archive.writestr("example/Service.class", b"")
        cp.write_text(jar.name)
        result = run(*args)
        self.assertEqual(result["projectSdk"], {"source": "classpath", "version": version})
        if version == previous:
          paused(result)
        else:
          self.assertEqual(result["status"], "matched")
      pom.write_text(original.replace("weixin-java-miniapp", "weixin-java-mp"))
      paused(run(*args))
      pom.write_text(original)
      cp.write_text(jar.name + "\nmissing.jar")
      paused(run(*args))
      cp.write_text(jar.name + f"\nweixin-java-miniapp-{previous}.jar")
      paused(run(*args))

  def test_catalog_never_falls_back_to_default_exercises(self):
    for query, status in [("微信登录", "clarify"), ("xyz", "no_match")]:
      result = catalog(query=query)
      self.assertEqual(result["status"], status)
      self.assertEqual(result["cases"], [])
      if status == "clarify":
        self.assertIn("mp-oauth", result["candidates"])
        self.assertTrue(result["question"])


class DiagnosticsTest(unittest.TestCase):
  def setUp(self):
    temp = tempfile.TemporaryDirectory()
    self.addCleanup(temp.cleanup)
    self.root = Path(temp.name) / "cases"
    prepare(self.root, True)

  def test_module_conflicts(self):
    with tempfile.TemporaryDirectory() as tmp:
      root = Path(tmp)
      (root / "pom.xml").write_text("<project/>")
      (root / "application.yml").write_text(
        "wx.mp.app-id: PRIVATE\nwx.mp.appId: OTHER\n---\nwx.mp.app-id: PROFILE\n"
        "wx.ma.apps:\n  - appid: a\n    secret: x\n  - appid: b\n    secret: y\n")
      for name in ("A", "B"):
        (root / (name + ".java")).write_text(
          '@Bean("PRIVATE") WxMpService named() {}\n@Bean public WxMpService wxService() {}')
      findings = diagnose(root)["projects"][0]["findings"]
      self.assertCountEqual([(f["code"], f["line"]) for f in findings],
                            [("duplicate_wx_bean", 2), ("duplicate_wx_property", 2)])
      self.assertNotIn("PRIVATE", str(findings))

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

  def test_web_login_requires_real_wiring_and_passing_candidate_tests(self):
    folder = self.root.parent / "web"
    prepare(folder, True, ["boot2-web"])
    project = folder / "boot2-web"
    bridge = project / JAVA / "wxjava/SessionBridge.java"
    bridge.unlink()
    broken = grade(folder, "boot2-web", os.environ["JAVA_HOME"])
    self.assertTrue(broken["scope"])
    self.assertEqual(broken["configuration"], "pass")
    self.assertEqual(broken["candidateTests"], "pass")
    self.assertEqual(broken["behavior"], "fail")
    self.assertEqual(broken["testCoverage"], "not_run")
    self.assertNotIn("responseChecks", broken)
    self.assertFalse(report([broken], "candidate")["passed"])

    fixed = self.root.parent / "fixed"
    prepare(fixed, True, ["boot2-web"])
    test = fixed / "boot2-web/src/test/java/example/wxjava/MiniappLoginTest.java"
    test.write_text(test.read_text().replace("isBadGateway()", "isForbidden()"))
    bad_test = grade(fixed, "boot2-web", os.environ["JAVA_HOME"])
    self.assertEqual(bad_test["behavior"], "pass")
    self.assertEqual(bad_test["candidateTests"], "fail")
    self.assertEqual(bad_test["diagnostics"][0]["stage"], "candidateTests")
    candidate = report([bad_test], "candidate")
    self.assertFalse(candidate["passed"])
    candidate["trial"] = trial_info("web", "tool", "offline", "first", self.trial_bundle(), ["boot2-web"])
    self.assertEqual(summarize([candidate])["failures"], {"candidateTests": 1})
    del candidate["results"][0]["candidateTests"]
    with self.assertRaises(ValueError):
      summarize([candidate])

  def test_web_login_can_use_starter_web_jackson(self):
    folder = self.root.parent / "jackson"
    prepare(folder, True, ["boot2-web"])
    test = folder / "boot2-web/src/test/java/example/wxjava/MiniappLoginTest.java"
    test.write_text(test.read_text().rstrip()[:-1] + """
  @org.testng.annotations.Test
  public void readJson() throws Exception {
    com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
    com.fasterxml.jackson.databind.JsonNode node = mapper.readTree("{}");
    org.testng.Assert.assertTrue(node.path("code").isMissingNode());
  }
}
""")
    result = grade(folder, "boot2-web", os.environ["JAVA_HOME"])
    self.assertEqual(result["candidateTests"], "pass", result)
    self.assertEqual(report([result], "candidate")["passed"], 1)

  def test_web_login_checks_real_response_assertions(self):
    folder = self.root.parent / "probes"
    prepare(folder, True, ["boot2-web"])
    test = folder / "boot2-web/src/test/java/example/wxjava/MiniappLoginTest.java"
    original = test.read_text()
    cases = [
      ("empty", "package example.wxjava; public class MiniappLoginTest {"
       "@org.testng.annotations.Test public void empty() { String detail = \"private-value\"; }}",
       {"200": "notExercised", "400": "notExercised", "502": "notExercised"}),
      ("successOnly", original.split("  @Test\n  public void rejectWithoutIssuing")[0] + "}\n",
       {"200": "detected", "400": "notExercised", "502": "notExercised"}),
      ("noBadGatewayCheck", original.replace(".andExpect(status().isBadGateway())", ""),
       {"200": "detected", "400": "detected", "502": "notDetected"}),
      ("complete", original, {"200": "detected", "400": "detected", "502": "detected"}),
    ]
    for name, source, expected in cases:
      with self.subTest(name=name):
        if name != "complete":
          self.assertNotEqual(source, original)
        test.write_text(source)
        result = grade(folder, "boot2-web", os.environ["JAVA_HOME"])
        self.assertEqual(test.read_text(), source)
        self.assertEqual(result["candidateTests"], "pass")
        self.assertEqual(result["responseChecks"], expected)
        self.assertEqual(result["testCoverage"], "pass" if name == "complete" else "fail")
        scored = report([result], "candidate")
        self.assertEqual(scored["passed"], int(name == "complete"))
        self.assertEqual(scored["rubricVersion"], 5)
        self.assertNotIn("private-value", json.dumps(scored))
        self.assertFalse(compare_reports(scored, scored)["regressions"])

  def test_web_response_probe_errors_never_count_as_assertions(self):
    def result(code):
      return subprocess.CompletedProcess([], code)

    runs = [result(code) for code in (0, 0, 0, 10, 1, 0)] + [subprocess.TimeoutExpired([], 60)]
    with patch("evaluate.subprocess.run", side_effect=runs):
      checks = response_checks(self.root, ["javac"], Path("bin"), "classes")
    self.assertEqual(checks, dict.fromkeys(("200", "400", "502"), "error"))

  def test_web_rejects_inconsistent_response_results(self):
    checks = dict.fromkeys(("200", "400", "502"), "detected")
    row = dict(case="boot2-web", dependencies=True, scope=True, compile="pass", behavior="pass",
               configuration="pass", candidateTests="pass", testCoverage="pass", responseChecks=checks)
    repair = report([row], "candidate")
    first = report([{**row, "testCoverage": "fail", "responseChecks": {**checks, "502": "notDetected"}}],
                   "candidate")
    first["trial"] = trial_info("web", "tool", "offline", "first", self.trial_bundle(), ["boot2-web"])
    repair["trial"] = {**first["trial"], "attempt": "repair"}
    totals = summarize([first, repair])
    self.assertEqual(totals["rubricVersion"], 5)
    for version in (3, 4):
      old = dict(first, rubricVersion=version)
      self.assertEqual(compare_reports(old, old)["passRateDelta"], 0)
      with self.assertRaisesRegex(ValueError, "评分规则"):
        compare_reports(old, first)
      with self.assertRaisesRegex(ValueError, "评分规则"):
        summarize([old, repair])
    self.assertEqual(totals["failures"], {"testCoverage": 1})
    self.assertEqual(totals["repairs"]["improvements"], 1)
    for invalid in (None, {"200": "detected"}, {**checks, "401": "detected"},
                    {**checks, "502": "unknown"}, {**checks, "400": "notDetected"}):
      with self.assertRaises(ValueError):
        compare_reports(repair, report([{**row, "responseChecks": invalid}], "candidate"))
    for key in ("behavior", "configuration", "testCoverage", "responseChecks"):
      invalid = report([row], "candidate")
      del invalid["results"][0][key]
      with self.assertRaises(ValueError):
        compare_reports(invalid, invalid)
    for version in (None, 2):
      invalid = report([row], "candidate")
      if version is None:
        del invalid["rubricVersion"]
      else:
        invalid["rubricVersion"] = version
      with self.assertRaises(ValueError):
        compare_reports(invalid, invalid)

  def test_web_task_starts_without_solution_and_checks_project_dependencies(self):
    folder = self.root.parent / "web"
    prepare(folder, cases=["boot2-web"])
    project = folder / "boot2-web"
    self.assertEqual({p.relative_to(project) for p in project.rglob("*") if p.is_file()},
                     {Path("TASK.md"), Path("pom.xml"), JAVA / "Sessions.java", JAVA / "ShopApplication.java"})
    self.assertNotIn("wx-java-miniapp", (project / "pom.xml").read_text())
    solved = self.root.parent / "solved"
    prepare(solved, True, ["boot2-web"])
    pom = solved / "boot2-web/pom.xml"
    required = {Path("TASK.md"), Path("pom.xml"), JAVA / "ShopApplication.java", JAVA / "Sessions.java", CONFIG,
                JAVA / "wxjava/MiniappLoginController.java", JAVA / "wxjava/MiniappLoginService.java",
                JAVA / "wxjava/SessionBridge.java", Path("src/test/java/example/wxjava/MiniappLoginTest.java")}
    self.assertEqual({p.relative_to(pom.parent) for p in pom.parent.rglob("*") if p.is_file()}, required)
    self.assertTrue(grade(solved, "boot2-web", None)["scope"])
    extra = pom.parent / "src/test/java/example/starter/WxJavaStarterTest.java"
    extra.parent.mkdir(parents=True, exist_ok=True)
    extra.write_text("package example.starter; class WxJavaStarterTest {}")
    extended = grade(solved, "boot2-web", None)
    self.assertFalse(extended["scope"])
    self.assertEqual(extended["diagnostics"][0]["extraCount"], 1)
    self.assertTrue(grade(solved, "boot2-web", None)["dependencies"])
    pom.write_text(pom.read_text().replace("spring-test", "missing-test"))
    self.assertFalse(grade(solved, "boot2-web", None)["dependencies"])

  def test_web_configuration_rejects_an_unavailable_client(self):
    folder = self.root.parent / "client"
    prepare(folder, True, ["boot2-web"])
    config = folder / "boot2-web" / CONFIG
    config.write_text(config.read_text().replace("=HttpClient", "=HttpComponents"))
    result = grade(folder, "boot2-web", os.environ["JAVA_HOME"])
    self.assertEqual(result["configuration"], "fail")
    self.assertEqual(result["behavior"], "pass")
    self.assertEqual(result["candidateTests"], "pass")
    self.assertFalse(report([result], "candidate")["passed"])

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
    scope, dependency = result["diagnostics"]
    self.assertEqual(scope["stage"], "scope")
    self.assertEqual(scope["modified"], [(JAVA / "Sessions.java").as_posix()])
    self.assertEqual(dependency["stage"], "dependencies")

  def test_missing_sources_are_actionable_without_disclosing_extra_paths(self):
    project = self.root / "java"
    (project / JAVA / "LoginAdapter.java").rename(project / "private-value.java")
    (project / "target").mkdir()
    (project / "target/report.txt").write_text("private-value")
    result = grade(self.root, "java", None)
    self.assertFalse(result["scope"])
    issue, = result["diagnostics"]
    self.assertEqual(issue["missing"], [(JAVA / "LoginAdapter.java").as_posix()])
    self.assertEqual(issue["extraCount"], 1)
    self.assertNotIn("private-value", json.dumps(result))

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
    build.write_text(original.replace("implementation", "constraints { implementation") + "}")
    self.assertFalse(grade(self.root, "gradle", None)["dependencies"])
    boot = 'id("org.springframework.boot") version "3.2.5"'
    build.write_text(original.replace("id 'java'", boot))
    self.assertFalse(grade(self.root, "gradle", None)["dependencies"])
    build.write_text(original.replace("id 'java'", "id 'java'; " + boot + " apply false"))
    self.assertTrue(grade(self.root, "gradle", None)["dependencies"])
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

  def test_only_the_declared_starter_is_available(self):
    folder = self.root.parent / "isolated"
    cases = {
      "boot2": ("LoginAdapter.java", "WxMaMultiProperties"),
      "boot2-web": ("wxjava/MiniappLoginService.java", "WxMaMultiProperties"),
      "multi": ("LoginAdapter.java", "WxMaProperties"),
      "multi-tenant": ("TenantLoginAdapter.java", "WxMaProperties"),
    }
    prepare(folder, True, cases)
    for case, (path, missing_type) in cases.items():
      with self.subTest(case=case):
        source = folder / case / JAVA / path
        statement = f"import com.binarywang.spring.starter.wxjava.miniapp.properties.{missing_type};"
        source.write_text(source.read_text().replace("\n", f"\n{statement}\n", 1))
        row = grade(folder, case, os.environ["JAVA_HOME"])
        self.assertTrue(row["dependencies"] and row["scope"])
        self.assertEqual(row["compile"], "fail")
        self.assertEqual(row["configuration"], "not_run")
        self.assertEqual(row["behavior"], "not_run")
        error, = row["diagnostics"]
        self.assertEqual((error["stage"], error["file"], error["line"]), ("compile", source.name, 2))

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

  def trial_bundle(self):
    path = self.root / "preview.zip"
    with ZipFile(path, "w") as archive:
      archive.writestr("manifest.json", "{}")
      archive.writestr("llms.txt", "test")
      archive.writestr("api/version.txt", "4.8.7.B")
    return path

  def test_summarize_keeps_first_delivery_and_repair_separate(self):
    first = dict(case="java", dependencies=True, scope=True, compile="pass", configuration="not_required",
                 behavior="fail", diagnostics=[{"stage": "behavior", "next": "do-not-emit"}])
    second = dict(first, case="pay-notify", behavior="pass")
    group = trial_info("run-1", "codex-default", "offline", "first", self.trial_bundle(), ["java", "pay-notify"])
    a = {**report([first, second], "candidate"), "trial": group}
    b = {**report([second, dict(first, compile="not_run", behavior="not_run")], "candidate"),
         "trial": dict(group, id="run-2")}
    fixed = {**report([dict(first, behavior="pass"), dict(second, behavior="fail")], "candidate"),
             "trial": dict(group, attempt="repair")}
    result = summarize([fixed, a, b])
    self.assertEqual((result["passed"], result["total"], result["passRate"]), (2, 4, 0.5))
    self.assertEqual(result["byCase"]["java"], {"passed": 0, "total": 2, "passRate": 0})
    self.assertEqual(result["failures"], {"behavior": 1, "not_run": 1})
    repairs = result["repairs"]
    self.assertEqual(repairs["trials"], 1)
    self.assertEqual(repairs["improvements"], 1)
    self.assertEqual(repairs["regressions"], 1)
    self.assertEqual(repairs["stillFailing"], 0)
    self.assertEqual(repairs["pairedFailures"], 1)
    self.assertEqual(repairs["unpairedFailures"], 1)
    self.assertEqual(repairs["recoveryRate"], 1)
    self.assertEqual(repairs["regressionRate"], 1)
    java = repairs["byCase"]["java"]
    self.assertEqual(java["unpairedFailures"], 1)
    self.assertEqual(java["recoveryRate"], 1)
    self.assertIsNone(java["regressionRate"])
    notify = repairs["byCase"]["pay-notify"]
    self.assertIsNone(notify["recoveryRate"])
    self.assertEqual(notify["regressionRate"], 1)
    self.assertNotIn("do-not-emit", json.dumps(result))
    self.assertNotIn(str(self.root), json.dumps(result))
    self.assertEqual(compare_reports(a, fixed)["regressions"], ["pay-notify"])

  def test_trial_interventions_separate_unknown_and_assisted_attempts(self):
    row = dict(case="java", dependencies=True, scope=True, compile="pass", configuration="not_required",
               behavior="pass")
    bundle = self.trial_bundle()

    def attempt(identifier, phase, count, outcome):
      info = trial_info(identifier, "tool", "offline", phase, bundle, ["java", "pay-notify"], count)
      rows = [row, dict(row, case="pay-notify", behavior=outcome)]
      return dict(report(rows, "candidate"), trial=info)

    legacy = attempt("old", "first", None, "pass")
    self.assertNotIn("interventions", legacy["trial"])
    independent = attempt("a", "first", 0, "fail")
    assisted = attempt("b", "first", 2, "pass")
    repaired = attempt("a", "repair", 1, "pass")
    result = summarize([legacy, independent, assisted, repaired])
    self.assertEqual(result["passRate"], 0.833333)
    first = result["interventions"]
    self.assertEqual(first["total"], 2)
    self.assertEqual(first["unrecorded"]["trials"], 1)
    self.assertEqual(first["unassisted"], {"trials": 1, "passed": 1, "total": 2, "passRate": 0.5})
    self.assertEqual(first["assisted"]["passRate"], 1)
    repair = result["repairs"]["interventions"]
    self.assertEqual(repair["total"], 1)
    self.assertIsNone(repair["unassisted"]["passRate"])
    self.assertEqual(repair["assisted"]["trials"], 1)
    self.assertEqual(result["repairs"]["improvements"], 1)
    for invalid in (-1, False, "0", 1.5, None):
      with self.subTest(value=invalid), self.assertRaises(ValueError):
        summarize([dict(legacy, trial=dict(legacy["trial"], interventions=invalid))])

  def test_summarize_repair_denominators_and_absent_pairs(self):
    row = dict(case="java", dependencies=True, scope=True, compile="pass", configuration="not_required")
    group = trial_info("one", "tool", "offline", "first", self.trial_bundle(), ["java"])

    def attempt(identifier, phase, behavior):
      return {**report([dict(row, behavior=behavior)], "candidate"),
              "trial": dict(group, id=identifier, attempt=phase)}

    first = [attempt(str(i), "first", status) for i, status in enumerate(
        ["fail", "fail", "fail", "pass", "pass", "fail"])]
    alone = summarize(first)["repairs"]
    self.assertIsNone(alone["recoveryRate"])
    self.assertIsNone(alone["regressionRate"])
    self.assertEqual(alone["unpairedFailures"], 4)
    self.assertEqual(alone["pairedFailures"], 0)
    paired = [attempt(str(i), "repair", status) for i, status in enumerate(
        ["pass", "fail", "fail", "pass", "fail"])]
    result = summarize(first + paired)
    self.assertEqual(result["passRate"], 0.333333)
    repairs = result["repairs"]
    self.assertEqual(repairs["pairedFailures"], 3)
    self.assertEqual(repairs["unpairedFailures"], 1)
    self.assertEqual(repairs["pairedPasses"], 2)
    self.assertEqual(repairs["stillFailing"], 2)
    self.assertEqual(repairs["recoveryRate"], 0.333333)
    self.assertEqual(repairs["regressionRate"], 0.5)
    self.assertEqual(repairs["byCase"]["java"]["stillFailing"], 2)
    unchanged = summarize([first[0], attempt("0", "repair", "fail")])
    self.assertEqual(unchanged["repairs"]["recoveryRate"], 0)

  def test_summarize_rejects_duplicates_incompatible_trials_and_references(self):
    row = dict(case="java", dependencies=True, scope=True, compile="pass", configuration="not_required",
               behavior="pass")
    with self.assertRaises(ValueError):
      trial_info("first-1", "tool", "offline", "first", self.root / "java/pom.xml", ["java"])
    info = trial_info("first-1", "tool", "offline", "first", self.trial_bundle(), ["java"])
    plain = report([row], "candidate")
    first = dict(plain, trial=info)
    repair = dict(plain, trial=dict(info, attempt="repair"))
    for invalid in ([plain], [dict(first, kind="reference")], [first, first], [repair], [first, repair, repair],
                    [dict(first, passed=0)], [dict(first, total=True)], [dict(first, trial=dict(info, attempt="later"))],
                    [dict(first, trial=dict(info, id="../private"))], [dict(first, trial=dict(info, taskSha256="0" * 64))]):
      with self.assertRaises(ValueError):
        summarize(invalid)
    for change in ({"agent": "other"}, {"network": "online"}, {"bundleSha256": "a" * 64}):
      with self.assertRaises(ValueError):
        summarize([first, dict(first, trial=dict(info, id="two", **change))])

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

  def test_starter_reports_keep_legacy_comparisons_but_do_not_mix_scores(self):
    row = dict(case="multi", dependencies=True, scope=True, compile="pass", behavior="pass", configuration="pass")
    current = report([row], "candidate")
    self.assertEqual(current["rubricVersion"], 4)
    previous = dict(current, rubricVersion=2)
    self.assertEqual(compare_reports(previous, previous)["passRateDelta"], 0)
    with self.assertRaisesRegex(ValueError, "评分规则"):
      compare_reports(previous, current)
    trial = trial_info("run-1", "tool", "offline", "first", self.trial_bundle(), ["multi"])
    previous["trial"] = trial
    current["trial"] = dict(trial, id="run-2")
    self.assertEqual(summarize(iter([previous]))["rubricVersion"], 2)
    with self.assertRaisesRegex(ValueError, "评分规则"):
      summarize(iter([previous, current]))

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

  def assert_optional_exercise(self, case, name, component, hint, mistakes):
    self.assertNotIn(case, CASES)
    trial = self.root.parent / "trial"
    prepare(trial, cases=[case])
    files = {"TASK.md", "pom.xml"}
    if component:
      files.add(component + ".java")
    self.assertEqual({p.name for p in trial.rglob("*") if p.is_file()}, files)
    solved = self.root.parent / "solved"
    prepare(solved, True, [case])
    adapter = solved / case / JAVA / (name + "Adapter.java")
    source = adapter.read_text()
    result = grade(solved, case, os.environ["JAVA_HOME"])
    self.assertEqual(result["behavior"], "pass", result)
    for original, mistake in mistakes:
      with self.subTest(mistake=mistake):
        self.assertIn(original, source)
        adapter.write_text(source.replace(original, mistake))
        result = grade(solved, case, os.environ["JAVA_HOME"])
        self.assertTrue(result["scope"] and result["dependencies"])
        self.assertEqual(result["compile"], "pass", result)
        self.assertEqual(result["behavior"], "fail", result)
        detail, = result["diagnostics"]
        self.assertEqual(detail["stage"], "behavior")
        self.assertIn(hint, detail["next"])
        expected = "BrowserLoginChecks.java" if component == "BrowserSessions" else name + "Acceptance.java"
        self.assertEqual(detail["file"], expected)
        self.assertGreater(detail["line"], 0)

  def test_transfer_requires_approval_and_matching_query(self):
    self.assert_optional_exercise("pay-transfer", "MerchantTransfer", "PayoutLedger", "转账", [
      ("find(merchant, app, local)", 'find("merchant", app, local)'),
      ("find(merchant, app, local)", 'find(merchant, "app", local)'),
      ("find(merchant, app, local)", 'find(merchant, app, "local")'),
      ("{1,32}", "{1,33}"),
      ("order.cents <= 0", "order.cents < 0"),
      ("blank(order.openid)", "false"),
      ("blank(order.scene)", "false"),
      ("blank(order.campaign)", "false"),
      ("blank(order.reason)", "false"),
      ("!ledger.claim(order)", "false"),
      ("!ledger.claim(order)", "!ledger.claim(order) && false"),
      ("setTransferAmount(order.cents)", "setTransferAmount(order.cents * 100)"),
      ("setOpenid(order.openid)", "setOpenid(app)"),
      ("setOutBillNo(order.outBillNo)", "setOutBillNo(local)"),
      ("setTransferSceneId(order.scene)", "setTransferSceneId(local)"),
      ('"活动名称", order.campaign', '"活动名称", order.reason'),
      ("order.outBillNo.equals(result.getOutBillNo()) ? result", "true ? result"),
      ("!ledger.pending(order)", "false"),
      ("getBillsByOutBillNo(order.outBillNo)", "getBillsByOutBillNo(local)"),
      ('"SUCCESS".equals(result.getState())', "true"),
      ("merchant.equals(result.getMchId())", "true"),
      ("app.equals(result.getAppid())", "true"),
      ("order.outBillNo.equals(result.getOutBillNo()) &&", "true &&"),
      ("order.openid.equals(result.getOpenid())", "true"),
      ("Integer.toString(order.cents).equals(result.getTransferAmount())", "true"),
      ("!blank(result.getTransferBillNo())", "true"),
      ("ledger.settle(order, result.getTransferBillNo())", "ledger.settle(order, local)"),
      ("ledger.settle(order, result.getTransferBillNo())", "(ledger.settle(order, result.getTransferBillNo()) || true)"),
    ])

  def test_trade_bill_verifies_before_import(self):
    self.assert_optional_exercise("pay-bill", "TradeBill", "BillImports", "账单", [
      ("merchant.trim()", "merchant"),
      ("date == null", "false"),
      ("date.toString()", "date.plusDays(1).toString()"),
      ('setBillType("ALL")', 'setBillType("SUCCESS")'),
      ('setBillType("ALL");', 'setBillType("ALL"); request.setTarType("GZIP");'),
      ("bill.getDownloadUrl().trim()", "bill.getDownloadUrl()"),
      ('!"SHA1".equalsIgnoreCase(bill.getHashType())', "false"),
      ("[0-9a-fA-F]{40}", ".{40}"),
      ("downloadBill(bill.getDownloadUrl())", 'downloadBill("https://example.org/stale")'),
      ("digest.update(buffer, 0, count)", "digest.update(buffer)"),
      ("out.write(buffer, 0, count)", "out.write(buffer)"),
      ("Files.size(file) > 0", "true"),
      ("bill.getHashValue().equalsIgnoreCase(hex.toString())", "true"),
      ("equalsIgnoreCase(hex.toString())", "equals(hex.toString())"),
      ("importOnce(merchant, date", 'importOnce("merchant", date'),
      ('date, "ALL", file', 'date, "SUCCESS", file'),
      ("Files.deleteIfExists(file)", "{}"),
      ("if (in == null)", "if (false)"),
    ])

  def test_shared_redis_isolation(self):
    self.assert_optional_exercise("shared-redis", "SharedTokens", "MpAccount", "Redis", [
      ("redis == null", "false"),
      ("account == null", "false"),
      ("blank(account.redisPrefix)", "false"),
      ("blank(account.appId)", "false"),
      ("blank(account.secret)", "false"),
      ("value.trim()", "value"),
      ("redis, account.redisPrefix", 'redis, "wx:prod"'),
      ("redis, account.redisPrefix", 'redis, account.redisPrefix + ":" + account.appId'),
      ("config.setAppId(account.appId);", ""),
      ("config.setAppId(account.appId);", 'config.setAppId("north");'),
      ("config.setSecret(account.secret);", ""),
      ("config.setSecret(account.secret);", "config.setSecret(account.appId);"),
      ("mp.setWxMpConfigStorage(config);", "config.getAccessToken(); mp.setWxMpConfigStorage(config);"),
      ("mp.setWxMpConfigStorage(config);", "mp.setWxMpConfigStorage(config); mp.setWxMpConfigStorage(config);"),
    ])

  def test_mp_proxy_before_client_initialization(self):
    self.assert_optional_exercise("http-proxy", "MpProxy", "ProxySettings", "代理", [
      ("config.getAppId().trim()", "config.getAppId()"),
      ("proxy.host.trim()", "proxy.host"),
      ("host.length() > 253", "false"),
      ("host.length() > 253", "host.length() >= 253"),
      ("port < 1", "port < 0"),
      ("port > 65535", "port > 65536"),
      ("port > 65535", "port >= 65535"),
      ('split("[.]", -1)', 'split("[.]")'),
      ("label.length() > 63", "false"),
      ('label.startsWith("-")', "false"),
      ('label.endsWith("-")', "false"),
      ("[A-Za-z0-9-]+", "[A-Za-z0-9_-]+"),
      ("config.setHttpProxyHost(host);", "config.setHttpProxyHost(proxy.host);"),
      ("config.setHttpProxyPort(port);", "config.setHttpProxyPort(8080);"),
      ("config.setHttpProxyPort(port);", "config.setHttpProxyPort(port); config.setHttpProxyPassword(null);"),
      ("mp.setWxMpConfigStorage(config);", ""),
      ("mp.setWxMpConfigStorage(config);", "mp.setWxMpConfigStorage(config); mp.setWxMpConfigStorage(config);"),
      ("config.setHttpProxyHost(host);", "mp.setWxMpConfigStorage(config); config.setHttpProxyHost(host);"),
    ])

  def test_platform_auth_consumes_state_before_exchange(self):
    self.assert_optional_exercise("open-authorize", "PlatformAuth", "TenantApprovals", "授权", [
      ("blank(component)", "false"),
      ("blank(tenant)", "false"),
      ("blank(open.getWxOpenConfigStorage().getComponentVerifyTicket())", "false"),
      ("getPreAuthUrl(callback)", 'getPreAuthUrl(callback + "&extra=1")'),
      ("blank(state)", "false"),
      ("blank(code)", "false"),
      ("consume(component, tenant, state)", 'consume("platform", tenant, state)'),
      ("consume(component, tenant, state)", 'consume(component, "north", state)'),
      ("consume(component, tenant, state)", "consume(component, tenant, code)"),
      ("getQueryAuth(code)", "getQueryAuth(state)"),
      ("blank(info.getAuthorizerAppid())", "false"),
      ("id <= 0", "id < 0"),
      ("id <= 0", "id == 0"),
      ("scopes.contains(claim.requiredScope)", "!scopes.isEmpty()"),
      ("scopes.contains(claim.requiredScope)", "scopes.contains(17)"),
      ("approvals.bind(claim, info.getAuthorizerAppid(), scopes)", "approvals.bind(claim, component, scopes)"),
      ("getAuthorizerAppid(), scopes)", "getAuthorizerAppid(), java.util.Collections.singleton(claim.requiredScope))"),
      ("getAuthorizerAppid(), scopes);", "getAuthorizerAppid(), scopes) || true;"),
    ])

  def test_delegated_code_scopes_cache(self):
    self.assert_optional_exercise("open-miniapp", "DelegatedCode", "CodeGrants", "小程序码", [
      ("blank(component)", "false"),
      ("blank(tenant)", "false"),
      ("blank(link)", "false"),
      ("resolve(component, tenant, link)", 'resolve("platform", tenant, link)'),
      ("resolve(component, tenant, link)", 'resolve(component, "north", link)'),
      ("resolve(component, tenant, link)", 'resolve(component, tenant, "link")'),
      ("blank(route.appId)", "false"),
      ("{1,32}", "{1,33}"),
      ("{1,32}", "{1,31}"),
      ("!page.matches", "false && !page.matches"),
      ("if (cached != null)", "if (false)"),
      ("getWxMaServiceByAppid(route.appId)", 'getWxMaServiceByAppid("first")'),
      ("scene, page, true", "page, scene, true"),
      ("scene, page, true", "scene, page, false"),
      ('"release"', '"trial"'),
      ("430, true", "280, true"),
      ("430, true", "430, false"),
      ("null, false", "null, true"),
      ("image.length == 0", "false"),
      ("!grants.publish(route, image)", "!grants.publish(route, image) && false"),
      ("publish(route, image)", "publish(route, new byte[]{0})"),
    ])

  def test_delegated_menu_rechecks_access(self):
    self.assert_optional_exercise("open-mp", "DelegatedMenu", "MenuAccess", "菜单", [
      ("blank(component)", "false"),
      ("blank(tenant)", "false"),
      ("find(component, tenant)", 'find("platform", tenant)'),
      ("find(component, tenant)", 'find(component, "north")'),
      ("!grant.active", "false"),
      ("!grant.canReadMenu", "false"),
      ("blank(grant.appId)", "false"),
      ("getWxMpServiceByAppid(grant.appId)", "getWxMpServiceByAppid(tenant)"),
      ("getWxMpServiceByAppid(grant.appId)", 'getWxMpServiceByAppid("first")'),
      ("!access.isCurrent(grant)", "false"),
      ("!access.isCurrent(grant)", "menu != null && !access.isCurrent(grant)"),
      ("!access.isCurrent(grant)", "!access.isCurrent(access.find(component, tenant))"),
      ("return menu;", "return menu == null ? new WxMpMenu() : menu;"),
      ("return menu;", "menu.setConditionalMenu(null); return menu;"),
      ("throw new SecurityException();", "return null;"),
    ])

  def test_page_sign_preserves_original_url(self):
    self.assert_optional_exercise("mp-js-sdk", "PageSign", "PageConfig", "签名", [
      ("PageConfig.hostFor(appId)", '"example.org"'),
      ('!"https".equalsIgnoreCase(uri.getScheme())', "false"),
      ("host.equalsIgnoreCase(uri.getHost())", "host.equals(uri.getHost())"),
      ("!hostWithPort(host, uri.getPort()).equalsIgnoreCase(uri.getRawAuthority())", "false"),
      ('port == 443 ? host + ":443"', 'port > 0 ? host + ":" + port'),
      ("pageUrl.indexOf", "pageUrl.lastIndexOf"),
      ("createJsapiSignature(url)", "createJsapiSignature(pageUrl)"),
      ("createJsapiSignature(url)", 'createJsapiSignature(url.replace("+", " "))'),
      ("createJsapiSignature(url)", "createJsapiSignature(URI.create(url).normalize().toString())"),
      ("!appId.equals(result.getAppId())", "false"),
      ("!url.equals(result.getUrl())", "false"),
      ("result.getTimestamp() <= 0", "result.getTimestamp() < 0"),
      ("blank(result.getNonceStr())", "false"),
      ("blank(result.getSignature())", "false"),
      ("result.getTimestamp(),", "result.getTimestamp() * 1000,"),
      ("result.getNonceStr(),", "result.getSignature(),"),
    ])

  def test_store_product_compares_sku_prices(self):
    self.assert_optional_exercise("store-product", "ShopProduct", "CatalogItems", "商品", [
      ("blank(appId)", "false"),
      ("blank(operator)", "false"),
      ("blank(localId)", "false"),
      ("find(operator, appId", 'find("admin", appId'),
      ("find(operator, appId", 'find(operator, "north"'),
      ("appId, localId);", 'appId, "local");'),
      ("[1-9][0-9]*", "[0-9]+"),
      ("blank(item.skuId)", "false"),
      ("item.productId, 3", "item.productId, 1"),
      ("item.productId, 3", "String.valueOf(Long.parseLong(item.productId)), 3"),
      ("!response.isSuccess()", "false"),
      ("response.getEditProduct()", "response.getProduct()"),
      ("!item.productId.equals(product.getProductId())", "false"),
      ("sku.getSkuId()", "sku.getOutSkuId()"),
      ("sku.getSalePrice()", "sku.getMarketPrice()"),
      ("result != null || ", ""),
      ("price < 1", "price < 0"),
      ("price > 10000000", "price >= 10000000"),
      ("draft - online", "online - draft"),
      ("draft - online", "(draft - online) / 100"),
    ])

  def test_store_after_sale_checks_identity_and_status(self):
    self.assert_optional_exercise("store-after-sale", "SaleReview", "Cases", "售后", [
      ("blank(localId)", "false"),
      ("find(operator, appId", 'find("admin", appId'),
      ("find(operator, appId", 'find(operator, "shop"'),
      ("appId, localId);", 'appId, "a");'),
      ("blank(entry.orderId)", "false"),
      ("get(entry.afterSaleId)", "get(entry.orderId)"),
      ("response != null && ", ""),
      ("response.isSuccess()", "true"),
      ("info == null || ", ""),
      ("!entry.afterSaleId.equals(info.getAfterSaleOrderId())", "false"),
      ("!entry.orderId.equals(info.getOrderId())", "false"),
      ("info.getUpdateTime() <= 0", "false"),
      ("<= entry.updatedAt", "< entry.updatedAt"),
      ("info.getUpdateTime()", "info.getCreateTime()"),
      ("t.getKey()", "t.name()"),
      ("s.getKey().equals(", "s.getKey().equalsIgnoreCase("),
      ("!knownType || !knownStatus", "!knownType && !knownStatus"),
      ("cases.review(entry, info.getUpdateTime());", ""),
      ("info.getType(), info.getStatus()", "info.getStatus(), info.getType()"),
      ("return cases.save(entry, info.getType(), info.getStatus(), info.getUpdateTime());",
       "cases.save(entry, info.getType(), info.getStatus(), info.getUpdateTime()); return true;")])

  def test_store_delivery_checks_inventory_and_one_time_reservation(self):
    self.assert_optional_exercise("store-delivery", "Dispatch", "Shipments", "发货", [
      ("blank(batchId)", "false"),
      ("load(operator, appId", 'load("staff", appId'),
      ("load(operator, appId", 'load(operator, "shop"'),
      ("appId, batchId);", 'appId, "batch");'),
      ("!waybills.add(Arrays.asList(box.carrier, box.waybill))", "false"),
      ("line.count <= 0", "line.count < 0"),
      ("total > batch.remaining", "line.count > batch.remaining"),
      ("total > batch.remaining", "(int) total > batch.remaining"),
      ("total > batch.remaining", "total >= batch.remaining"),
      ("getOrder(batch.storeOrderId, true)", "getOrder(batch.storeOrderId)"),
      ("response.isSuccess()", "true"),
      ("!batch.storeOrderId.equals(order.getOrderId())", "false"),
      ("Integer.valueOf(21)", "Integer.valueOf(30)"),
      ("!Integer.valueOf(0).equals(order.getAfterSaleDetail().getOnAfterSaleOrderCnt())", "false"),
      ("!store.reserve(batch)", "false"),
      ("setDeliverType(1)", "setDeliverType(3)"),
      ("setDeliveryId(box.carrier)", "setDeliveryId(box.waybill)"),
      ("setWaybillId(box.waybill)", "setWaybillId(box.carrier)"),
      ("setSkuId(line.sku)", "setSkuId(line.product)"),
      ("setProductCnt(line.count)", "setProductCnt(1)"),
      ("deliveryOrder(batch.storeOrderId, packages)", "deliveryOrder(batchId, packages)"),
      ("result == null || ", ""),
      ("result.getErrCode() == WxStoreBaseResponse.INTERNAL_ERROR_CODE", "false"),
      ("result.isSuccess()", "true"),
      ("WxErrorException | RuntimeException", "WxErrorException"),
      ("throw e;", "return false;")])

  def test_store_order_requires_authorized_fresh_snapshot(self):
    self.assert_optional_exercise("store-order", "ShopOrder", "Snapshots", "小店", [
      ("blank(operator)", "false"),
      ("authorize(operator, appId", 'authorize("admin", appId'),
      ("authorize(operator, appId", 'authorize(operator, "north"'),
      ("appId, localId);", 'appId, "local");'),
      ("blank(grant.storeOrderId)", "false"),
      ("getOrder(grant.storeOrderId, true)", "getOrder(localId, true)"),
      ("getOrder(grant.storeOrderId, true)", "getOrder(String.valueOf(Long.parseLong(grant.storeOrderId)), true)"),
      ("getOrder(grant.storeOrderId, true)", "getOrder(grant.storeOrderId)"),
      ("response == null || ", ""),
      ("!response.isSuccess()", "false"),
      ("order == null || ", ""),
      ("!grant.storeOrderId.equals(order.getOrderId())", "false"),
      ("order.getStatus() == null", "false"),
      ("status.getKey() == order.getStatus()", "true"),
      ("order.getUpdateTime() == null", "false"),
      ("order.getUpdateTime() <= 0", "false"),
      ("<= grant.updatedAt", "< grant.updatedAt"),
      ("order.getUpdateTime()", "order.getCreateTime()"),
      ("return store.saveIfNewer(grant, order.getStatus(), order.getUpdateTime());",
       "store.saveIfNewer(grant, order.getStatus(), order.getUpdateTime()); return true;")])

  def test_cp_robot_requires_authorized_route_and_single_attempt(self):
    self.assert_optional_exercise("cp-robot", "GroupNotice", "GroupOutbox", "群机器人", [
      ("blank(groupId)", "false"),
      ("claim(operator, corpId", 'claim("admin", corpId'),
      ("claim(operator, corpId", 'claim(operator, "north"'),
      ("corpId, groupId, eventId);", 'corpId, "ops", eventId);'),
      ("groupId, eventId);", 'groupId, "event");'),
      ("blank(notice.webhook)", "false"),
      ("blank(notice.text)", "false"),
      ("notice.text.getBytes(StandardCharsets.UTF_8).length", "notice.text.length()"),
      ("> notice.maxBytes", ">= notice.maxBytes"),
      ("sendText(notice.webhook, notice.text", "sendText(notice.text"),
      ("sendText(notice.webhook,", "sendText(groupId,"),
      ("notice.text, null, null", "notice.text.trim(), null, null"),
      ("notice.text, null, null", 'notice.text, java.util.Collections.singletonList("@all"), null'),
      ("notice.text, null, null", 'notice.text, null, java.util.Collections.singletonList("@all")'),
      ("WxErrorException | RuntimeException", "WxErrorException"),
      ("Outcome.UNKNOWN", "Outcome.INVALID"),
      ("throw e;", "return false;"),
      ("throw e;", "wx.getGroupRobotService().sendText(notice.webhook, notice.text, null, null); throw e;"),
      ("    try {", "    System.out.println(notice.webhook); try {"),
      ("    try {", "    System.err.println(notice.text); try {")])

  def test_cp_customers_keeps_shared_and_invisible_relationships(self):
    self.assert_optional_exercise("cp-customers", "CustomerLinks", "Relations", "客户联系", [
      ("blank(userId)", "false"),
      ("authorize(operator, corpId", 'authorize("admin", corpId'),
      ("authorize(operator, corpId", 'authorize(operator, "north"'),
      ("corpId, userId);", 'corpId, "alice");'),
      ("listExternalContacts(userId)", "listExternalContacts(operator)"),
      ("customers == null", "false"),
      ("blank(externalUserId)", "false"),
      ("Set<String> ids = new HashSet<>()", "List<String> ids = new java.util.ArrayList<>()"),
      ("ids.add(externalUserId)", "ids.add(externalUserId.toLowerCase())"),
      ("ids.isEmpty() || ", ""),
      ("store.merge(grant, ids)", "(store.merge(grant, ids) || true)"),
      ("blank(eventId)", "false"),
      ("confirmed(operator, corpId", 'confirmed("admin", corpId'),
      ("confirmed(operator, corpId", 'confirmed(operator, "north"'),
      ("!blank(event.userId)", "true"),
      ("!blank(event.externalUserId)", "true"),
      ("event.userId, event.externalUserId", "event.externalUserId, event.userId"),
      ("store.remove(event, corpId, event.userId, event.externalUserId)",
       "(store.remove(event, corpId, event.userId, event.externalUserId) || true)")])

  def test_cp_directory_validates_scoped_trees_before_merge(self):
    self.assert_optional_exercise("cp-directory", "Directory", "Departments", "部门", [
      ("blank(operator)", "false"),
      ("scope(operator, corpId)", 'scope("admin", corpId)'),
      ("scope(operator, corpId)", 'scope(operator, "corp")'),
      ("scope.roots.isEmpty()", "false"),
      ("root <= 0", "root < 0"),
      ("Set<Long> roots = new LinkedHashSet<>()", "List<Long> roots = new java.util.ArrayList<>()"),
      ("list(root)", "list(null)"),
      ("list(root)", "list((long) root.intValue())"),
      ("departments == null", "false"),
      ("dept.getId() <= 0", "dept.getId() < 0"),
      ("dept.getParentId() < 0", "false"),
      ("blank(dept.getName())", "false"),
      ("dept.getParentId(), dept.getName()", "dept.getParentId(), dept.getName().trim()"),
      ("old.parentId != row.parentId", "false"),
      ("!old.name.equals(row.name)", "false"),
      ("!part.containsKey(root)", "false"),
      ("!valid(part, root)", "false"),
      ("valid(all, null) && ", ""),
      ("store.merge(scope, all.values())", "(store.merge(scope, all.values()) || true)")])

  def test_mp_menu_requires_approval_backup_and_readback(self):
    self.assert_optional_exercise("mp-menu", "MenuRelease", "MenuChanges", "菜单", [
      ("return wx.getMenuService().menuGet();", "wx.getMenuService().menuDelete(); return wx.getMenuService().menuGet();"),
      ("blank(changeId)", "false"),
      ("claim(operator, appId", 'claim("admin", appId'),
      ("claim(operator, appId", 'claim(operator, "app"'),
      ("appId, changeId);", 'appId, "change");'),
      ("previous == null ? null : previous.toJson()", "null"),
      ("previous == null ? null : previous.toJson()", "previous.toJson()"),
      ("previous.toJson()", "previous.getMenu().toString()"),
      ("WxMenu.fromJson(change.approvedJson)", "WxMenu.fromJson(previous.toJson())"),
      ("menuCreate(approved)", "menuCreate(approved.toJson())"),
      ("wx.getMenuService().menuCreate(approved);", "if (wx.getMenuService().menuCreate(approved) == null) return false;"),
      ("WxMpMenu actual = preview(wx);", "WxMpMenu actual = previous;"),
      ("actual != null && ", ""),
      ("actual.getMenu() != null", "true"),
      ("approved.getButtons().equals(actual.getMenu().getButtons())",
       "approved.getButtons().size() == actual.getMenu().getButtons().size()"),
      ("approved.getButtons().equals(actual.getMenu().getButtons())",
       "approved.getButtons().containsAll(actual.getMenu().getButtons())"),
      ("approved.getButtons().equals(actual.getMenu().getButtons())",
       "approved.getButtons().get(0).equals(actual.getMenu().getButtons().get(0))")])

  def test_mp_tags_confirms_only_successful_batches(self):
    self.assert_optional_exercise("mp-tags", "Tagging", "TagJobs", "标签", [
      ("blank(operator)", "false"),
      ("load(operator, appId", 'load("operator", appId'),
      ("load(operator, appId", 'load(operator, "app"'),
      ("appId, jobId);", 'appId, "job");'),
      ("job.tagId <= 0", "job.tagId < 0"),
      ("job.pending == null", "false"),
      ("member == null || ", ""),
      ("!appId.equals(member.appId)", "false"),
      ("blank(member.openId)", "false"),
      ("new LinkedHashSet<>()", "new java.util.TreeSet<>()"),
      ("unique.add(member.openId)", "unique.add(member.openId.toLowerCase())"),
      ("Set<String> unique = new LinkedHashSet<>()", "List<String> unique = new ArrayList<>()"),
      ("Math.min(job.batchSize,", "Math.min(2,"),
      ("batchTagging(job.tagId,", "batchTagging((long) job.tagId.intValue(),"),
      ("batchTagging(job.tagId,", "batchUntagging(job.tagId,"),
      ("jobs.confirm(job, batch);", "jobs.confirm(job, openIds);"),
      ("jobs.confirm(job, batch);", ""),
      ("if (!wx.getUserTagService()", "if (wx.getUserTagService()"),
      ("return true;", "return !openIds.isEmpty();")])

  def test_miniapp_logistics_requires_parcel_ownership_and_matching_path(self):
    self.assert_optional_exercise("miniapp-logistics", "Tracking", "Parcels", "包裹", [
      ("blank(parcelId)", "false"),
      ("find(appId, session", 'find("app", session'),
      ("find(appId, session", 'find(appId, "session"'),
      ("session, orderId, parcelId);", 'session, "local", parcelId);'),
      ("orderId, parcelId);", 'orderId, "a");'),
      ("blank(shipment.openId)", "false"),
      ("orderId(shipment.expressOrderId)", "orderId(orderId)"),
      ("openid(shipment.openId)", "openid(session)"),
      ("deliveryId(shipment.deliveryId)", 'deliveryId("SF")'),
      ("waybillId(shipment.waybillId)", "waybillId(parcelId)"),
      ("path == null || ", ""),
      ("!shipment.openId.equals(path.getOpenid())", "false"),
      ("!shipment.deliveryId.equals(path.getDeliveryId())", "false"),
      ("!shipment.waybillId.equals(path.getWaybillId())", "false"),
      ("path.getPathItemList() != null", "true"),
      ("item == null || ", ""),
      ("item.getActionTime() == null", "false"),
      ("item.getActionType() == null", "false"),
      ("new Event(item.getActionTime(),", "new Event(item.getActionTime().intValue(),"),
      ("return events;", "java.util.Collections.reverse(events); return events;")])

  def test_miniapp_content_requires_explicit_pass_on_current_revision(self):
    self.assert_optional_exercise("miniapp-content", "Moderation", "Drafts", "文本审核", [
      ("blank(session)", "false"),
      ("load(appId, session", 'load("app", session'),
      ("load(appId, session", 'load(appId, "session"'),
      ("session, draftId);", 'session, "draft");'),
      ("blank(draft.text)", "false"),
      ("draft.scene != 2", "draft.scene != 3"),
      ('version("2")', 'version("1")'),
      ("openid(draft.openId)", "openid(session)"),
      ("scene(draft.scene)", "scene(1)"),
      ("content(draft.text)", "content(draft.text.trim())"),
      ("response == null || ", ""),
      ("response.getErrcode() == null || ", ""),
      ("response.getErrcode() != 0", "false"),
      ("response.getResult() == null", "false"),
      ('"pass".equals(suggest)', '"pass".equalsIgnoreCase(suggest)'),
      ('"pass".equals(suggest)', '!"risky".equals(suggest)'),
      ("return drafts.apply(draft, Decision.PUBLISHED);", "drafts.apply(draft, Decision.PUBLISHED); return true;"),
      ("Decision.REVIEW", "Decision.PUBLISHED"),
      ("Decision.REJECTED", "Decision.REVIEW")])

  def test_miniapp_code_checks_authorization_cache_and_request(self):
    self.assert_optional_exercise("miniapp-code", "MiniCode", "CodeStore", "小程序码", [
      ("blank(linkId)", "false"),
      ("resolve(user, appId", 'resolve("user", appId'),
      ("appId, linkId)", 'appId, "link")'),
      ("{1,32}", "{1,33}"),
      ("{1,32}", "{1,31}"),
      ("[A-Za-z0-9_-]{1,32}", ".{1,32}"),
      ("[A-Za-z0-9_-]+(?:/[A-Za-z0-9_-]+)*", ".+"),
      ('store.get(appId, "release"', 'store.get(appId, "trial"'),
      ('store.put(appId, "release"', 'store.put("north", "release"'),
      ("link.page, link.scene", "link.scene, link.page"),
      ('link.scene, link.page, true, "release"', 'link.scene, link.page, true, "trial"'),
      ('link.page, true, "release"', 'link.page, false, "release"'),
      ("link.scene, link.page, true", "link.page, link.scene, true"),
      ("430, true", "280, true"),
      ("430, true", "430, false"),
      ("null, false);", "null, true);"),
      ("image == null || ", ""),
      (" || image.length == 0", ""),
      ("return cached;", "return null;")])

  def test_website_requires_qr_connect_and_bound_state(self):
    self.assert_optional_exercise("website-login", "WebsiteLogin", "BrowserSessions", "网站", [
      ("wx.buildQrConnectUrl", "wx.getOAuth2Service().buildAuthorizationUrl"),
      ('"snsapi_login"', '"snsapi_base"'),
      ("grant.callback", 'grant.callback.replace("%", "%25")'),
      ("grant.state", '"fixed"'),
      ("return wx.buildQrConnectUrl", 'wx.switchover("mp"); return wx.buildQrConnectUrl'),
      ("blank(code)", "false"),
      ("consume(appId, browser", 'consume("first", browser'),
      ("consume(appId, browser", 'consume(appId, "browser"'),
      ("!sessions.consume(appId, browser, state)", "false"),
      ("|| !sessions.consume(appId, browser, state)) {\n      return false;\n    }",
       ") { return false; }\n    sessions.consume(appId, browser, state);"),
      ("getAccessToken(code)", "getAccessToken(state)"),
      ("token != null && ", ""),
      ("!blank(token.getOpenId())", "true"),
      ("token.getOpenId()", "token.getUnionId()"),
      ("sessions.signIn(browser, appId, token.getOpenId())",
       "(sessions.signIn(browser, appId, token.getOpenId()) || true)")])

  def test_mp_oauth_requires_bound_state_and_openid(self):
    self.assert_optional_exercise("mp-oauth", "MpLogin", "BrowserSessions", "公众号", [
      ('"snsapi_base"', '"snsapi_userinfo"'),
      ("grant.callback", 'grant.callback + "&extra=1"'),
      ("grant.state", '"fixed"'),
      ("begin(appId, browser)", 'begin(appId, "browser")'),
      ("blank(code)", "false"),
      ("consume(appId, browser", 'consume("first", browser'),
      ("consume(appId, browser", 'consume(appId, "browser"'),
      ("!sessions.consume(appId, browser, state)", "false"),
      ("!sessions.consume(appId, browser, state)",
       "wx.getOAuth2Service().getAccessToken(code) == null || !sessions.consume(appId, browser, state)"),
      ("getAccessToken(code)", "getAccessToken(state)"),
      ("token != null && ", ""),
      ("!blank(token.getOpenId())", "true"),
      ("token.getOpenId()", "token.getUnionId()"),
      ("signIn(browser, appId", "signIn(appId, browser"),
      ("sessions.signIn(browser, appId, token.getOpenId())",
       "(sessions.signIn(browser, appId, token.getOpenId()) || true)")])

  def test_cp_message_requires_authorized_single_recipient_and_delivery_checks(self):
    self.assert_optional_exercise("cp-message", "WorkMessage", "Deliveries", "企业", [
      ("agentId <= 0", "agentId < 0"),
      ("claim(operator, corpId", 'claim("operator", corpId'),
      ("claim(operator, corpId", 'claim(operator, "corp"'),
      ("agentId, eventId);", 'agentId, "event");'),
      ('event.userId.contains("|")', "false"),
      ('"@all".equalsIgnoreCase(event.userId)', '"@all".equals(event.userId)'),
      ("agentId(agentId)", "agentId(agentId.intValue())"),
      ("toUser(event.userId)", "toUser(operator)"),
      ("content(event.text)", "content(event.text.trim())"),
      ("WxCpMessageSendResult result;", 'message.setToParty("1"); WxCpMessageSendResult result;'),
      ("result.getErrCode() == 0", "true"),
      ("blank(result.getInvalidUser())", "true"),
      ("blank(result.getInvalidParty())", "true"),
      ("blank(result.getInvalidTag())", "true"),
      ("blank(result.getUnlicensedUser())", "true"),
      ("Outcome.UNKNOWN", "Outcome.REJECTED"),
      ("throw e;", "return false;"),
      ("throw e;", "wx.getMessageService().send(message); throw e;")])

  def test_multi_tenant_login_requires_account_selection_and_cleanup(self):
    self.assert_optional_exercise("multi-tenant", "TenantLogin", "TenantSessions", "租户", [
      ("blank(tenant) || blank(code)", "blank(tenant)"),
      ("getWxMaService(tenant)", 'getWxMaService("north")'),
      ("throw new IllegalArgumentException(\"未知租户\");", 'ma = tenants.getWxMaService("north");'),
      ("blank(appId)", "false"),
      ("WxMaJscode2SessionResult session =", "WxMaConfigHolder.remove(); WxMaJscode2SessionResult session ="),
      ("ma.getUserService().getSessionInfo(code);", "ma.getUserService().getSessionInfo(code);\n"
                                                  "      ma.getUserService().getSessionInfo(code);"),
      ("blank(openId)", "openId == null"),
      ("sessions.issue(tenant, appId, openId)", "sessions.issue(appId, tenant, openId)"),
      ("sessions.issue(tenant, appId, openId)", "sessions.issue(tenant, appId, code)"),
      ("blank(token)", "false"),
      ("WxMaConfigHolder.remove();", ""),
      ("return token;", "return openId;"),
    ])

  def test_multi_tenant_login_checks_actual_starter_binding(self):
    case = "multi-tenant"
    solved = self.root.parent / "solved"
    prepare(solved, True, [case])
    config = solved / case / CONFIG
    config.write_text(config.read_text().replace("WX_SOUTH_APP_ID", "WX_NORTH_APP_ID"))
    result = grade(solved, case, os.environ["JAVA_HOME"])
    self.assertEqual(result["behavior"], "pass", result)
    self.assertEqual(result["configuration"], "fail", result)
    self.assertEqual(report([result], "candidate")["passed"], 0)
    self.assertNotIn("WX_NORTH_APP_ID", json.dumps(result))

  def test_native_checkout_returns_only_the_qr_link_without_credit_or_retry(self):
    self.assert_optional_exercise("pay-native", "NativeCheckout", "Order", "Native", [
        ("TradeTypeEnum.NATIVE", "TradeTypeEnum.H5"),
        ("amount.setTotal(order.cents)", "amount.setTotal(order.cents / 100)"),
        ("request.setMchid(order.merchant)", "request.setMchid(order.appId)"),
        ("request.setAmount(amount);", "request.setAmount(amount); request.setPayer(new WxPayUnifiedOrderV3Request.Payer());"),
        ('!"https".equalsIgnoreCase(callback.getScheme())', "false"),
        ("if (blank(codeUrl))", "if (codeUrl == null)"),
        ("return codeUrl;", "order.credit(codeUrl); return codeUrl;"),
        ("return codeUrl;", "return order.notifyUrl;"),
        ("String codeUrl =", "pay.createOrderV3(TradeTypeEnum.NATIVE, request); String codeUrl =")])

  def test_wap_payment_uses_trusted_address_and_validates_redirect(self):
    self.assert_optional_exercise("pay-h5", "WapCheckout", "Order", "H5", [
        ("TradeTypeEnum.H5", "TradeTypeEnum.NATIVE"),
        ("address.getHostAddress()", '"192.0.2.1"'),
        ("address.isAnyLocalAddress()", "false"),
        ('h5.setType("Wap")', 'h5.setType("Android")'),
        ("request.setSceneInfo(scene);", ""),
        ("amount.setTotal(order.cents)", "amount.setTotal(order.cents / 100)"),
        ("!validUrl(order.notifyUrl)", "false"),
        ("!validUrl(link)", "link == null"),
        ("return link;", "order.credit(link); return link;"),
        ("String link =", "pay.createOrderV3(TradeTypeEnum.H5, request); String link =")])

  def test_app_checkout_diagnostics_identify_only_known_launch_fields(self):
    solved = self.root.parent / "app"
    prepare(solved, True, ["pay-app"])
    adapter = solved / "pay-app" / JAVA / "AppCheckoutAdapter.java"
    source = adapter.read_text()
    source = source.replace("new LinkedHashMap<>()", "new java.util.TreeMap<>(String.CASE_INSENSITIVE_ORDER)")
    for key, getter in (("appid", "getAppid"), ("partnerid", "getPartnerId"), ("prepayid", "getPrepayId"),
                        ("package", "getPackageValue"), ("noncestr", "getNoncestr"),
                        ("timestamp", "getTimestamp"), ("sign", "getSign")):
      with self.subTest(key=key):
        wrong = "partnerId" if key == "partnerid" else "private-key"
        adapter.write_text(source.replace(f'fields.put("{key}"', f'fields.put("{wrong}"'))
        result = grade(solved, "pay-app", os.environ["JAVA_HOME"])
        self.assertEqual(result["behavior"], "fail", result)
        issue, = result["diagnostics"]
        self.assertIn(f'"{key}"', issue["next"])
        self.assertIn(getter + "()", issue["next"])
        self.assertNotIn("private-key", json.dumps(result))

  def test_app_launch_hint_ignores_unrecognized_errors(self):
    generic = diagnostic("behavior", "AppCheckout", "")
    header = 'Exception in thread "main" java.lang.AssertionError: APP_FIELD_'
    frame = "\n\tat example.AppCheckoutAcceptance.checkFields(AppCheckoutAcceptance.java:73)"
    for text in ("unknown", "partnerid extra"):
      issue = diagnostic("behavior", "AppCheckout", header + text + frame)
      self.assertEqual(issue["next"], generic["next"])
    other = "\n\tat example.AppCheckoutAdapter.create(AppCheckoutAdapter.java:10)"
    self.assertEqual(diagnostic("behavior", "AppCheckout", header + "partnerid" + other), generic)
    self.assertEqual(diagnostic("behavior", "WapCheckout", header + "partnerid" + frame),
                     diagnostic("behavior", "WapCheckout", ""))

  def test_app_checkout_checks_mobile_fields_and_order_ownership(self):
    self.assert_optional_exercise("pay-app", "AppCheckout", "Order", "APP", [
        ("TradeTypeEnum.APP", "TradeTypeEnum.JSAPI"),
        ("amount.setTotal(order.cents)", "amount.setTotal(order.cents / 100)"),
        ("request.setAmount(amount);", "request.setAmount(amount); request.setPayer(new WxPayUnifiedOrderV3Request.Payer());"),
        ("!validUrl(order.notifyUrl)", "false"),
        ("!order.appId.equals(result.getAppid())", "false"),
        ("!order.merchant.equals(result.getPartnerId())", "false"),
        ('!"Sign=WXPay".equals(result.getPackageValue())', "false"),
        ("blank(result.getSign())", "false"),
        ('fields.put("partnerid"', 'fields.put("partnerId"'),
        ('fields.put("package"', 'fields.put("packageValue"'),
        ('fields.put("timestamp", result.getTimestamp())', 'fields.put("timestamp", result.getNoncestr())'),
        ("return fields;", 'fields.put("extra", order.orderNo); return fields;'),
        ("return fields;", "order.credit(result.getPrepayId()); return fields;"),
        ("AppResult result =", "pay.createOrderV3(TradeTypeEnum.APP, request); AppResult result =")])

  def test_profit_sharing_query_is_read_only(self):
    self.assertEqual([row["case"] for row in catalog(query="微信支付查询分账结果")["cases"]],
                     ["pay-profit-sharing-query"])
    self.assert_optional_exercise("pay-profit-sharing-query", "SharingQuery", None, "分账", [
        ("profitSharingQueryV3(sharingNo, transactionId)", "profitSharingQueryV3(transactionId, sharingNo)"),
        ("!transactionId.equals(row.getTransactionId())", "false"),
        ("!orderId.equals(row.getOrderId())", "false"),
        ("return state;", 'return "FINISHED";'),
        ("return state;", "pay.getProfitSharingService().profitSharingQueryV3(sharingNo, transactionId); return state;")])

  def test_payment_order_query_is_read_only(self):
    self.assert_optional_exercise("pay-order-query", "OrderQuery", "Order", "查单", [
        ("queryOrderV3(null, order.orderNo)", "queryOrderV3(order.orderNo, null)"),
        ("amount.getTotal()", "amount.getPayerTotal()"),
        ("order.merchant.equals(row.getMchid())", "true"),
        ("return state;", "order.credit(row.getTransactionId()); return state;")])

  def test_miniapp_identity_checks_login_and_phone_authorization_separately(self):
    self.assert_optional_exercise("miniapp-login-phone", "Identity", "Bindings", "手机号", [
        ("accounts.issue(appId, identity.getOpenid())", "accounts.issue(appId, code)"),
        ("accounts.openId(session, appId)", 'accounts.openId(session, "north")'),
        ("getPhoneNumber(phoneCode, openId)", "getPhoneNumber(phoneCode)"),
        ("getPhoneNumber(phoneCode, openId)", "getPhoneNumber(session, openId)"),
        ("phone.getPurePhoneNumber()", "phone.getPhoneNumber()"),
        ('!number.matches("[0-9]+")', "number.isEmpty()"),
        ("return accounts.bind(session, appId, openId, country, number);",
         "accounts.bind(session, appId, openId, country, number); return true;")])

  def test_cp_oauth_binds_one_time_state_and_checks_membership(self):
    self.assert_optional_exercise("cp-oauth", "WorkLogin", "WorkSessions", "企业", [
        ("buildAuthorizationUrl(grant.callback, grant.state)", "buildAuthorizationUrl(grant.callback, browser)"),
        ("sessions.consume(corp, agent, browser, state)", "sessions.consume(corp, 7L, browser, state)"),
        ("sessions.consume(corp, agent, browser, state)", 'sessions.consume("north", agent, browser, state)'),
        ("sessions.consume(corp, agent, browser, state)", 'sessions.consume(corp, agent, "first", state)'),
        ("sessions.consume(corp, agent, browser, state)", "true"),
        ("getUserInfo(code)", "getUserInfo(state)"),
        ("member == null || blank(member.getUserId())", "blank(member.getUserId())"),
        ("member.getUserId()", "member.getOpenId()"),
        ("return sessions.signIn(browser, corp, agent, member.getUserId());",
         "sessions.signIn(browser, corp, agent, member.getUserId()); return true;")])

  def test_mp_subscription_requires_valid_fields_before_reserving_grant(self):
    self.assert_optional_exercise("mp-subscribe", "MpSubscribe", "SubscriptionQueue", "订阅额度", [
        ("queue.find(operator,", 'queue.find("operator",'),
        ("!appId.equals(event.appId)", "false"),
        ("event.title.length() > 20", "event.title.length() >= 20"),
        ("if (!appId.equals", "if (blank(event.title)) queue.reserve(event); if (!appId.equals"),
        ("if (!queue.reserve(event))", "if (!queue.reserve(event) && false)"),
        ("if (!queue.reserve(event))", "if (!queue.reserve(event) || !queue.reserve(event))"),
        (".toUser(event.openId)", ".toUser(operator)"),
        ('"thing1"', '"thing2"'),
        ("messageId = wx.getSubscribeMsgService().send(message);",
         'messageId = String.valueOf(wx.getSubscribeMsgService().sendOnce(message));'),
        ("if (blank(messageId))", "if (messageId == null)"),
        ("Outcome.ACCEPTED, messageId", "Outcome.ACCEPTED, eventId"),
        ("Outcome.UNKNOWN, null", "Outcome.ACCEPTED, null"),
        ("throw e;", "return false;"),
        ("queue.record(event, Outcome.ACCEPTED, messageId);",
         "try { queue.record(event, Outcome.ACCEPTED, messageId); }"
         " catch (RuntimeException e) { wx.getSubscribeMsgService().send(message); throw e; }")])

  def test_encrypted_mp_reply_requires_verified_account_and_idempotent_delivery(self):
    self.assert_optional_exercise("mp-message-encrypted", "SecureMessage", "SecureInbox", "加密", [
        ('!"aes".equals(type)', "false"),
        ("!in.getToUser().equals(inbox.account)", "false"),
        ("config, timestamp, nonce, msgSignature", "config, timestamp, nonce, nonce"),
        ("toEncryptedXml(config)", "toXml()"),
        ("replyOnce(in.getMsgId(),", "replyOnce(in.getMsgId().intValue(),"),
        ("in.getFromUser(), in.getCreateTime()", "in.getFromUser(), 1L"),
        ('"subscribe".equals(in.getEvent())', 'true')])

  def test_mp_template_preserves_acceptance_id_and_unresolved_claims(self):
    self.assert_optional_exercise("mp-template", "MpTemplate", "TemplateOutbox", "受理消息 ID", [
        ("claim(operator,", 'claim("operator",'),
        ("!appId.equals(event.appId)", "false"),
        ("event.title.length() > 20", "event.title.length() >= 20"),
        ('.toUser(event.openId)', '.toUser(operator)'),
        ('"thing1"', '"thing2"'),
        ("blank(messageId)", "messageId == null"),
        ("Outcome.ACCEPTED, messageId", "Outcome.ACCEPTED, Long.toString(Long.parseLong(messageId))"),
        ("Outcome.UNKNOWN, null", "Outcome.ACCEPTED, null"),
        ("throw e;", "return false;"),
        ("outbox.record(event, Outcome.ACCEPTED, messageId);",
         "try { outbox.record(event, Outcome.ACCEPTED, messageId); }"
         " catch (RuntimeException e) { wx.getTemplateMsgService().sendTemplateMsg(message); throw e; }")])

  def test_subscribe_requires_a_valid_claim_and_records_delivery_outcome(self):
    self.assert_optional_exercise("miniapp-subscribe", "Subscribe", "Notifications", "订阅", [
        ("claimIfPending(operator,", 'claimIfPending("operator",'),
        ("!appId.equals(event.appId)", "false"),
        ("event.title.length() > 20", "event.title.length() >= 20"),
        (".toUser(event.openId)", ".toUser(operator)"),
        ('"thing1"', '"thing2"'),
        ("wx.getSubscribeService().sendSubscribeMsg(message);",
         "for (int i = 0; i < 2; i++) wx.getSubscribeService().sendSubscribeMsg(message);"),
        ("Outcome.UNKNOWN", "Outcome.ACCEPTED")])

  def test_notification_diagnostics_only_use_known_checks(self):
    header = 'Exception in thread "main" java.lang.AssertionError: NOTIFY_'
    frame = "\n\tat example.NotificationChecks.reject(NotificationChecks.java:55)"
    for check, hint in (("TIMESTAMP", "setTimeStamp"), ("NONCE", "setNonce"),
                        ("SIGNATURE", "setSignature"), ("SERIAL", "setSerial"),
                        ("HEADER", "SignatureHeader"), ("BODY", "原始正文")):
      error = header + check + frame + "\nprivate-value"
      for name in ("Notify", "RefundFollowup"):
        result = diagnostic("behavior", name, error)
        self.assertIn(hint, result["next"])
        self.assertNotIn("private-value", str(result))
      self.assertEqual(diagnostic("behavior", "Refund", error), diagnostic("behavior", "Refund", ""))
    generic = diagnostic("behavior", "Notify", frame)["next"]
    for message in (header + "UNKNOWN" + frame, header + "NONCE" + frame.replace("reject", "other"),
                    "NOTIFY_NONCE" + frame, header + "NONCE private-value" + frame):
      self.assertEqual(diagnostic("behavior", "Notify", message)["next"], generic)

  def test_notifications_check_every_delivery_at_the_sdk_boundary(self):
    for case, name, mistakes in (
        ("pay-notify", "Notify", [
          ("return order.credit(tx);", "pay.closeOrderV3(order.orderNo); return order.credit(tx);", "额外"),
          ("header.setSerial(serial);", "header.setSerial(order.transaction() == null ? serial : nonce);",
           "Wechatpay-Serial"),
          ("parseOrderNotifyV3Result(raw,", "parseOrderNotifyV3Result(raw.trim(),", "原始正文")]),
        ("pay-refund-followup", "RefundFollowup", [
          ("return refund.confirm();", "pay.parseRefundNotifyV3Result(raw, header); return refund.confirm();",
           "重复调用"),
          ("header.setNonce(nonce);", "header.setNonce(refund.confirmed() ? serial : nonce);", "Wechatpay-Nonce"),
          ("require(refundId, refund.refundNo, raw,",
           "if (refund.confirmed()) return false; require(refundId, refund.refundNo, raw,", "未调用")])):
      adapter = self.root / case / JAVA / (name + "Adapter.java")
      source = adapter.read_text()
      reference = grade(self.root, case, os.environ["JAVA_HOME"])
      self.assertEqual(reference["behavior"], "pass", reference)
      for correct, broken, hint in mistakes:
        with self.subTest(case=case, change=broken):
          self.assertIn(correct, source)
          adapter.write_text(source.replace(correct, broken, 1))
          result = grade(self.root, case, os.environ["JAVA_HOME"])
          self.assertEqual(result["compile"], "pass", result)
          self.assertEqual(result["behavior"], "fail", result)
          detail, = result["diagnostics"]
          self.assertEqual(detail["file"], "NotificationChecks.java")
          self.assertIn(hint, detail["next"])
          self.assertNotIn("mock-signature", str(detail))

  def test_refund_callback_grading_uses_serialized_request(self):
    case = "pay-refund"
    adapter = self.root / case / JAVA / "RefundAdapter.java"
    original = adapter.read_text()
    for override, expected in (("", "pass"), ("pay.getConfig().getRefundNotifyUrl()", "pass"),
                               ("pay.getConfig().getNotifyUrl()", "fail"),
                               ("pay.getConfig().getRefundNotifyUrl() == null ? pay.getConfig().getNotifyUrl()"
                                " : pay.getConfig().getRefundNotifyUrl()", "fail")):
      with self.subTest(override=override):
        if override:
          adapter.write_text(original.replace("request.setAmount(amount);",
                                              f"request.setAmount(amount); request.setNotifyUrl({override});"))
        result = grade(self.root, case, os.environ["JAVA_HOME"])
        self.assertEqual(result["compile"], "pass", result)
        self.assertEqual(result["behavior"], expected, result)
        if expected == "fail":
          detail, = result["diagnostics"]
          self.assertIn("getRefundNotifyUrl", detail["next"])
          self.assertNotIn("example.invalid", str(detail))

  def test_refund_grading_rejects_retries_and_query_writes(self):
    case = "pay-refund"
    adapter = self.root / case / JAVA / "RefundAdapter.java"
    original = adapter.read_text()
    submit = "return pay.refundV3(request);"
    query = "WxPayRefundQueryV3Result result = pay.refundQueryV3(refund.refundNo);"
    for source, replacement in (
        (submit, "try { " + submit + " } catch (WxPayException e) { " + submit + " }"),
        (submit, "try { " + submit + " } catch (WxPayException e) { refund.confirm(); throw e; }"),
        (query, "apply(pay, refund); " + query),
        (query, "pay.refundQueryV3(refund.refundNo); " + query),
        (query, "WxPayRefundQueryV3Result result; try { result = pay.refundQueryV3(refund.refundNo); }"
                " catch (WxPayException e) { result = pay.refundQueryV3(refund.refundNo); }"),
        ('throw new IllegalArgumentException("退款单不匹配");',
         'pay.closeOrderV3(refund.orderNo); throw new IllegalArgumentException("退款单不匹配");')):
      with self.subTest(replacement=replacement):
        self.assertIn(source, original)
        adapter.write_text(original.replace(source, replacement, 1))
        result = grade(self.root, case, os.environ["JAVA_HOME"])
        self.assertEqual(result["compile"], "pass", result)
        self.assertEqual(result["behavior"], "fail", result)
        detail, = result["diagnostics"]
        self.assertIn("refundQueryV3", detail["next"])

  def test_business_exercises_reject_compilable_mistakes(self):
    mistakes = [
      ("pay-jsapi", "Checkout", "amount.setTotal(order.cents)", "amount.setTotal(order.cents / 100)"),
      ("pay-notify", "Notify", "order.credit(tx)", "true"),
      ("pay-refund", "Refund", "return false;", "return refund.confirm();"),
      ("pay-refund-followup", "RefundFollowup", "require(refundId, refund.refundNo);", ""),
      ("pay-refund-followup", "RefundFollowup", 'throw new IllegalArgumentException("查询结果不符");',
       'pay.closeOrderV3(refund.orderNo); throw new IllegalArgumentException("查询结果不符");'),
      ("pay-refund-followup", "RefundFollowup", "String status = row.getStatus();",
       'if ("UNKNOWN".equals(row.getStatus())) pay.refundQueryV3(refund.refundNo); String status = row.getStatus();'),
      ("pay-refund-followup", "RefundFollowup", "return refund.confirm();",
       "pay.closeOrderV3(refund.orderNo); return refund.confirm();"),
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
