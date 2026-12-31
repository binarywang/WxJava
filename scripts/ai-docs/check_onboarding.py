"""Fast offline checks for agent onboarding, independent of the Maven reactor build."""
import os
from pathlib import Path
import unittest


CHECKS = (
  ("需求与指南", "test_tools.GuideToolsTest.test_quickstart_topics_follow_linked_scenarios"),
  ("项目级 Skill", "test_tools.GuideToolsTest.test_quickstart_project_skill_paths"),
  ("技术栈", "test_integration.IntegrationTests.test_project_stack"),
  ("补丁应用", "test_integration.IntegrationTests.test_project_patch"),
  ("冲突诊断", "test_diagnostics.DiagnosticsTest.test_module_conflicts"),
  ("验收缺项", "test_integration.IntegrationTests.test_acceptance_gate"),
  ("错误码与 SDK", "test_tools.GuideToolsTest.test_error_guides_match_sdk"),
  ("登录与收退款", "test_integration.IntegrationTests.test_checkout_with_refund_notifications"),
  ("升级建议", "test_tools.GuideToolsTest.test_upgrade_hints"),
)


def main():
  rows = ["## WxJava 接入检查", "", "| 检查项 | 结果 |", "|---|---|"]
  failures = 0
  for label, name in CHECKS:
    suite = unittest.defaultTestLoader.loadTestsFromName(name)
    result = unittest.TextTestRunner(verbosity=2).run(suite)
    passed = result.wasSuccessful() and result.testsRun == 1 and not result.skipped
    if not passed:
      failures += 1
    rows.append(f"| {label} | {'通过' if passed else '未通过'} |")
  rows.extend(["", f"共 {len(CHECKS)} 项，未通过 {failures} 项。", ""])
  report = "\n".join(rows)
  print(report)
  if os.environ.get("GITHUB_STEP_SUMMARY"):
    with Path(os.environ["GITHUB_STEP_SUMMARY"]).open("a", encoding="utf-8") as stream:
      stream.write(report)
  return int(bool(failures))


if __name__ == "__main__":
  raise SystemExit(main())
