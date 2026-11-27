@echo off
setlocal enabledelayedexpansion
cd /d "%~dp0"

if exist out rmdir /s /q out
mkdir out
if exist sources.txt del sources.txt

rem javac argument files treat backslashes as escapes, so paths are written with forward slashes.
for /r src\main\java %%f in (*.java) do (
  set "sourcePath=%%f"
  set "sourcePath=!sourcePath:\=/!"
  echo "!sourcePath!">>sources.txt
)

javac -encoding UTF-8 --release 17 -d out @sources.txt
if errorlevel 1 (
  del sources.txt 2>nul
  echo.
  echo Compilation failed. Check that JDK 17 or later is installed and on PATH.
  pause
  exit /b 1
)
del sources.txt 2>nul

jar cfe LectureTimetableSystem.jar com.lecturesystem.gui.SwingApplication -C out .
if errorlevel 1 (
  echo Could not create the jar file.
  pause
  exit /b 1
)
echo.
echo Created LectureTimetableSystem.jar. Double-click it to start the application.
pause
