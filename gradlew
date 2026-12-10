#!/bin/sh
set -eu
cd "$(dirname "$0")"
jar=gradle/wrapper/gradle-wrapper.jar
if [ ! -f "$jar" ]; then
    temp=$(mktemp)
    trap 'rm -f "$temp"' EXIT
    curl -fsSL https://raw.githubusercontent.com/gradle/gradle/v8.7.0/gradle/wrapper/gradle-wrapper.jar -o "$temp"
    expected=cb0da6751c2b753a16ac168bb354870ebb1e162e9083f116729cec9c781156b8
    if command -v sha256sum >/dev/null; then actual=$(sha256sum "$temp" | cut -d' ' -f1); else actual=$(shasum -a 256 "$temp" | cut -d' ' -f1); fi
    [ "$actual" = "$expected" ] || exit 1
    cp "$temp" "$jar"
fi
exec "${JAVA_HOME:+$JAVA_HOME/bin/}java" -classpath "$jar" org.gradle.wrapper.GradleWrapperMain "$@"