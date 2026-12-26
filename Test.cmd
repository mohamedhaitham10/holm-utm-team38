@echo off
setlocal
cd /d "%~dp0"
if defined JAVA_HOME set "PATH=%JAVA_HOME%\bin;%PATH%"
if exist runtime\bin\java.exe (
  runtime\bin\java.exe -cp "out;src\main\resources;lib\*" holm.dataaccess.IntegrationTest
) else (
  call Build.cmd
  if errorlevel 1 exit /b 1
  java -cp "out;src\main\resources;lib\*" holm.dataaccess.IntegrationTest
)
if not defined HOLM_CI pause
