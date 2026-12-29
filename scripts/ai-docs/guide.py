"""Stateless, one-question-at-a-time integration decisions."""
import json


def guide(root, topic, answers):
  directory = root / "docs/ai/decisions"
  topics = {p.stem: p for p in directory.glob("*.json")}
  if topic not in topics:
    raise ValueError("可用主题 " + ", ".join(sorted(topics)))
  tree = json.loads(topics[topic].read_text(encoding="utf-8"))
  if answers.keys() - tree["steps"].keys():
    raise ValueError("存在未知问题 ID")
  step = tree["start"]
  seen = set()
  result = {"topic": topic, "scenarios": [], "notes": []}
  while step:
    if step in seen:
      raise ValueError("决策路径循环")
    seen.add(step)
    node = tree["steps"][step]
    options = dict(node["options"])
    for previous, extra in node.get("optionsAfter", {}).items():
      if previous in seen:
        options.update(extra)
    if step not in answers:
      return {**result, "status": "question", "id": step, "question": node["question"],
              "choices": {key: row[0] for key, row in options.items()}}
    selected = options.get(answers[step])
    if not selected:
      raise ValueError(f"{step} 的答案无效")
    following = tree.get("next", {}).get(step)
    for target in selected[1:] + tree.get("append", {}).get(step, []):
      if target.startswith("@"):
        following = target[1:]
      elif target.startswith("!"):
        result["notes"].append(target[1:])
      else:
        result["scenarios"].append(target)
    step = following
  if answers.keys() - seen:
    raise ValueError("存在不属于本分支的答案")
  result["status"] = "review" if result["notes"] else "ready"
  return result
