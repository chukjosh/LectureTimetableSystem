#!/usr/bin/env sh
set -eu
cd "$(dirname "$0")"
mkdir -p out
find src/main/java -name '*.java' > sources.txt
if ! javac -encoding UTF-8 -d out @sources.txt; then
  rm -f sources.txt
  echo "Compilation failed. Check that JDK 17 or later is installed and on PATH." >&2
  exit 1
fi
rm -f sources.txt
exec java -cp out com.lecturesystem.gui.SwingApplication
