@echo off
setlocal
cd /d "%~dp0"
if not exist out mkdir out
javac -encoding UTF-8 -d out -sourcepath src src\com\biosphere\core\BioSphereApp.java
if errorlevel 1 (
  echo Compilation failed. Check that the JDK is installed.
  pause
  exit /b 1
)
java -cp out com.biosphere.core.BioSphereApp %*
