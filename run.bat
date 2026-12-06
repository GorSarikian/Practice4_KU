@echo off
setlocal
cd /d "%~dp0"
set "JDK=%JAVA_HOME%"
if not exist "%JDK%\bin\javac.exe" set "JDK=%USERPROFILE%\.jdks\openjdk-27"
if exist "%JDK%\bin\javac.exe" set "PATH=%JDK%\bin;%PATH%"
if not exist build mkdir build
javac --release 17 -encoding UTF-8 -d build src\*.java tests\*.java
if errorlevel 1 exit /b 1
if /i "%~1"=="build" exit /b 0
if /i "%~1"=="test" goto test
if /i "%~1"=="asm" goto asm
if /i "%~1"=="vm" goto vm
echo Usage: run.bat build ^| test ^| asm input.asm output.bin [--test] ^| vm input.bin dump.xml first last
exit /b 1
:test
java -cp build Tests
exit /b %errorlevel%
:asm
if not "%~5"=="" exit /b 1
java -cp build Assembler "%~2" "%~3" %4
exit /b %errorlevel%
:vm
if not "%~6"=="" exit /b 1
java -cp build Interpreter "%~2" "%~3" "%~4" "%~5"
exit /b %errorlevel%
