#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
if command -v javac >/dev/null 2>&1; then
  compiler=(javac --release 21)
else
  compiler=(java -m jdk.compiler/com.sun.tools.javac.Main -source 21 -target 21)
fi
rm -rf build
mkdir -p build/{domain,application,adapter,bootstrap,tests}
"${compiler[@]}" -d build/domain $(find src/main/java/reference/fx/domain -name '*.java')
"${compiler[@]}" -cp build/domain -d build/application $(find src/main/java/reference/fx/application -name '*.java')
"${compiler[@]}" -cp build/domain:build/application -d build/adapter $(find src/main/java/reference/fx/adapter -name '*.java')
"${compiler[@]}" -cp build/domain:build/application:build/adapter -d build/bootstrap $(find src/main/java/reference/fx/bootstrap -name '*.java')
"${compiler[@]}" -cp build/domain:build/application:build/adapter -d build/tests $(find src/test -name '*.java')
echo "Architecture compile boundary checks passed"
java -cp build/domain:build/application:build/adapter:build/tests reference.fx.BookingTests
java -cp build/domain:build/application:build/adapter:build/bootstrap reference.fx.bootstrap.Demo
