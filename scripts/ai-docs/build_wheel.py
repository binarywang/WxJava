"""Build a self-contained WxJava data wheel from the verified documentation bundle."""
import argparse
import json
from pathlib import Path
import subprocess
import sys
import tempfile
from zipfile import ZipFile

from bundle import ROOT, bundle


def build(tag=None, directory=ROOT / "target"):
  with tempfile.TemporaryDirectory() as tmp:
    stage = Path(tmp)
    package = stage / "wxjava_tools"
    scripts = package / "scripts/ai_docs"
    scripts.mkdir(parents=True)
    for folder in (package, package / "scripts", scripts):
      (folder / "__init__.py").touch()
    with ZipFile(bundle(tag, stage)) as archive:
      meta = json.loads(archive.read("manifest.json"))
      for item in archive.namelist():
        if item == "scripts/ai-docs/standalone-pom.xml" or (item.startswith("scripts/ai-docs/") and item.endswith(".py")):
          (scripts / Path(item).name).write_bytes(archive.read(item))
        elif item.startswith(("api/", "docs/ai/")) or item == "manifest.json":
          archive.extract(item, package)
      (stage / "LICENSE").write_bytes(archive.read("LICENSE"))
    version = meta["version"]
    if version.endswith(".B"):
      version = version[:-2] + "b0+" + meta["commit"][:10]
    requirements = (ROOT / "scripts/ai-docs/mcp-requirements.txt").read_text().splitlines()
    metadata = dict(name="wxjava-mcp", version=version, python_requires=">=3.10",
                    description="Local WxJava API, configuration and integration guide MCP server",
                    url="https://github.com/binarywang/WxJava", install_requires=requirements,
                    packages=["wxjava_tools", "wxjava_tools.scripts", "wxjava_tools.scripts.ai_docs"],
                    package_data={"wxjava_tools": ["api/**/*", "docs/ai/**/*", "manifest.json"],
                                  "wxjava_tools.scripts.ai_docs": ["standalone-pom.xml"]},
                    entry_points={"console_scripts": ["wxjava-mcp=wxjava_tools.scripts.ai_docs.wxjava_mcp:main"]})
    (stage / "setup.py").write_text("from setuptools import setup\nsetup(**" + repr(metadata) + ")\n")
    subprocess.run([sys.executable, "-m", "pip", "wheel", "--no-index", "--no-build-isolation",
                    "--no-deps", "-w", directory.resolve(), "."], cwd=stage, check=True)


if __name__ == "__main__":
  parser = argparse.ArgumentParser()
  parser.add_argument("--tag")
  build(parser.parse_args().tag or None)
