#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/../.."
modules=(spring-boot-starters/wx-java-{mp,miniapp,pay,cp,open,store,miniapp-multi,mp-multi}-spring-boot-starter
         solon-plugins/wx-java-{miniapp,mp}-multi-solon-plugin
         weixin-java-{qidian,aispeech,channel})
projects=$(IFS=,; echo "${modules[*]}")
"${MVN:-./mvnw}" -B -ntp -pl "$projects" -am -DskipTests package \
  org.apache.maven.plugins:maven-dependency-plugin:3.6.1:build-classpath \
  -Dmdep.outputFile=target/ai-classpath.txt
python3 -B scripts/ai-docs/check.py "$@"
python3 -B scripts/ai-docs/check_templates.py
python3 -B scripts/ai-docs/test_tools.py
python3 -B scripts/ai-docs/test_diagnostics.py
python3 -B scripts/ai-docs/test_integration.py
python3 -B scripts/ai-docs/test_business.py
python3 -B scripts/ai-docs/test_call_paths.py
python3 -B scripts/ai-docs/test_compiled_injection.py
