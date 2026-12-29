"""Compile exported application sources and run their HTTP tests against local Starter classpaths."""
import argparse
import os
from pathlib import Path
import re
import subprocess
import tempfile

from acceptance import metrics
from evaluate import WEB_CLASSPATH, web_fixture
from local_sdk import LocalSdk
from plan import plan
from templates import SINGLE_ACCOUNT_TEMPLATES, TEMPLATES, compose, export_template, template
from wxjava import ROOT


def paths(module):
  target = ROOT / module / "target"
  return [str(target / "classes"), *(target / "ai-classpath.txt").read_text().strip().split(os.pathsep)]


def complete_jackson_classpath(dependencies, cache, maven, pom, spring_version):
  """Add the checker-only core companion when a Starter supplies databind without core."""
  names = [Path(path).name for entry in dependencies for path in entry.split(os.pathsep)]
  if any(name.startswith("jackson-core-") and name.endswith(".jar") for name in names):
    return dependencies
  versions = {match[1] for name in names
              if (match := re.fullmatch(r"jackson-databind-(.+)\.jar", name))}
  if not versions:
    return dependencies
  version, = versions
  core = cache / f"jackson-core-{version}.jar"
  if not core.is_file():
    subprocess.run([maven, "-B", "-ntp", "-f", pom, "-Dspring.version=" + spring_version,
                    "org.apache.maven.plugins:maven-dependency-plugin:3.6.1:copy",
                    "-Dartifact=com.fasterxml.jackson.core:jackson-core:" + version,
                    "-DoutputDirectory=" + str(cache)], check=True)
  if not core.is_file():
    raise ValueError(f"Missing checker Jackson core: {core}")
  return [*dependencies, str(core)]


def run_tests(folder, dependencies, reports=False):
  classes = folder / "classes"
  classes.mkdir()
  cp = os.pathsep.join([str(classes), *dependencies])
  sources = sorted(folder.rglob("*.java"))
  tests = ["example.wxjava." + p.stem for p in sources if p.name.endswith("Test.java")]
  subprocess.run(["javac", "-encoding", "UTF-8", "-proc:none", "-Xlint:deprecation", "-Werror",
                  "-cp", cp, "-d", classes, *sources], check=True)
  listener = ["-listener", "org.testng.reporters.JUnitReportReporter", "-d", folder / "target"] if reports else []
  subprocess.run(["java", "-cp", cp, "org.testng.TestNG", "-usedefaultlisteners", "false",
                  *listener, "-testclass", ",".join(tests)], check=True)


def check_combined(folder, scenarios, web, tests, maven, pom, spring_version):
  """Exercise the combined export and review the actual test reports in a temporary application."""
  result = compose(ROOT, scenarios)
  export_template(result, folder)
  version = (ROOT / "target/ai-reference/version.txt").read_text().strip()
  jars = [web, *tests]
  dependencies = []
  for starter in result["starters"] + result.get("sdks", []):
    module = "spring-boot-starters/" + starter if starter in result["starters"] else starter
    jar = ROOT / module / "target" / f"{starter}-{version}.jar"
    jars.extend([str(jar), *paths(module)[1:]])
    dependencies.append(f"<dependency><groupId>com.github.binarywang</groupId><artifactId>{starter}</artifactId>"
                        f"<version>{version}</version></dependency>")
  (folder / "pom.xml").write_text("<project><modelVersion>4.0.0</modelVersion><groupId>example</groupId>"
                                  "<artifactId>demo</artifactId><version>1</version><dependencies>"
                                  + "".join(dependencies) + "</dependencies></project>")
  cp = folder / "classpath.txt"
  jars = complete_jackson_classpath(jars, folder.parent / "jackson", maven, pom, spring_version)
  cp.write_text(os.pathsep.join(dict.fromkeys(jars)))
  run_tests(folder, [cp.read_text()], reports=True)
  (folder / "target/junitreports").rename(folder / "target/surefire-reports")
  sdk = LocalSdk(cp)
  for scenario in scenarios:
    step, = plan(ROOT, folder, sdk, scenario, {}, review=True)["steps"]
    data = metrics(step)
    evidence = data["evidence"]
    if (any(data["gaps"].values()) or evidence["passedMethods"] < 2 or
        not any(count for key, count in evidence.items() if key.startswith("assertion."))):
      raise ValueError(f"{scenario} 组合接入审查未通过 {data}")
  print(f"{len(scenarios)} combined template reviews OK", flush=True)


def check(scenarios):
  maven = os.getenv("MVN") or str(ROOT / "mvnw")
  pom = ROOT / "scripts/ai-docs/template-check/pom.xml"
  tests = [p for p in paths("weixin-java-mp") if Path(p).name.startswith(("testng-", "jcommander-"))]
  with tempfile.TemporaryDirectory() as tmp:
    stage = Path(tmp)
    web = {}
    for scenario in scenarios:
      result = template(ROOT, scenario)
      folder = stage / scenario
      export_template(result, folder)
      # The native website client uses the MP web test classpath here. check_standalone checks the SDK alone.
      artifact = "wx-java-mp-spring-boot-starter" if scenario == "website-login" else result["starter"]
      starter = paths("spring-boot-starters/" + artifact)
      version, = [match[1] for path in starter
                  if (match := re.fullmatch(r"spring-test-(.+)\.jar", Path(path).name))]
      if version not in web:
        output = stage / ("web-" + version + ".txt")
        subprocess.run([maven, "-B", "-ntp", "-f", pom, "-Dspring.version=" + version,
                        "org.apache.maven.plugins:maven-dependency-plugin:3.6.1:build-classpath",
                        "-Dmdep.outputFile=" + str(output)], check=True)
        web[version] = output.read_text().strip()
      dependencies = complete_jackson_classpath([web[version], *starter, *tests],
                                                stage / "jackson", maven, pom, version)
      run_tests(folder, dependencies)
      if scenario == "miniapp-login":
        # Resolve the trusted blank application's Web and test dependencies, never a candidate POM.
        host = stage / "pom.xml"
        host.write_text(web_fixture(False)[Path("pom.xml")], encoding="utf-8")
        output = stage / "boot2-web.txt"
        subprocess.run([maven, "-B", "-ntp", "-f", host,
                        "org.apache.maven.plugins:maven-dependency-plugin:3.6.1:build-classpath",
                        "-Dmdep.outputFile=" + str(output)], check=True)
        WEB_CLASSPATH.write_text(output.read_text().strip(), encoding="utf-8")
      print(scenario, "MockMvc OK", flush=True)
    if len(scenarios) > 1:
      (spring_version, classpath), = web.items()
      groups = ([SINGLE_ACCOUNT_TEMPLATES, ["multi-tenant", "miniapp-phone", "mp-message"]]
                if scenarios == TEMPLATES else [list(scenarios)])
      for index, selection in enumerate(groups):
        check_combined(stage / f"combined-{index}", selection, classpath, tests, maven, pom, spring_version)


if __name__ == "__main__":
  parser = argparse.ArgumentParser()
  parser.add_argument("--case", choices=TEMPLATES, action="append")
  check(parser.parse_args().case or TEMPLATES)
