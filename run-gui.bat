@echo off
setlocal enabledelayedexpansion
cd /d "%~dp0"

if not exist out mkdir out
if exist sources.txt del sources.txt

rem javac argument files treat backslashes as escapes, so paths are written with forward slashes.
for /r src\main\java %%f in (*.java) do (
  set "sourcePath=%%f"
  set "sourcePath=!sourcePath:\=/!"
  echo "!sourcePath!">>sources.txt
)

javac -encoding UTF-8 -d out @sources.txt
if errorlevel 1 (
  del sources.txt 2>nul
  echo.
  echo Compilation failed. Check that JDK 17 or later is installed and on PATH.
  pause
  exit /b 1
)
del sources.txt 2>nul
java -cp out com.lecturesystem.gui.SwingApplication
