@echo off
cd /d "%~dp0"
echo Starting Smart Study Planner...
javac --add-modules jdk.httpserver -d . src\StudyPlanner.java
if errorlevel 1 (echo Install JDK 17 or newer, then try again.&pause&exit /b)
java --add-modules jdk.httpserver -cp . StudyPlanner
pause
