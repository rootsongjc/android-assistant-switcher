#!/bin/bash
set -eu
cd "$(dirname "$0")"
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
javac --release 11 -encoding UTF-8 -d "$out" Switch.java Test.java
java -ea -cp "$out" io.github.rootsongjc.aitoggle.Test
