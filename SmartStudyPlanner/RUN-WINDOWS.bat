@echo off
cd /d "%~dp0"
echo Starting Smart Study Planner...
javac --add-modules jdk.httpserver -d . src\SmartStudyPlanner.java
if errorlevel 1 (
  echo.
  echo Compilation failed. Please check that JDK 17 or newer is installed.
  pause
  exit /b
)
java --add-modules jdk.httpserver -cp . SmartStudyPlanner
pause
