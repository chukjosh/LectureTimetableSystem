#!/bin/sh
# Builds LectureTimetableSystem.jar so the program can be started by double-clicking it.
set -e
cd "$(dirname "$0")"
rm -rf out
mkdir -p out
javac -encoding UTF-8 --release 17 -d out $(find src/main/java -name '*.java')
jar cfe LectureTimetableSystem.jar com.lecturesystem.gui.SwingApplication -C out .
echo "Created LectureTimetableSystem.jar. Double-click it, or run: java -jar LectureTimetableSystem.jar"
