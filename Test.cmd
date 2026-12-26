@echo off
setlocal
cd /d "%~dp0"
set "JAVA=java"
if exist "runtime\bin\java.exe" (
  set "JAVA=runtime\bin\java.exe"
  set "HOLM_URL="
  set "HOLM_USER="
  set "HOLM_PASSWORD="
) else (
  if defined JAVA_HOME set "PATH=%JAVA_HOME%\bin;%PATH%"
  call Build.cmd
  if errorlevel 1 goto failed
)
if not exist "HOLM.jar" goto incomplete
if not exist "lib\h2-2.3.232.jar" goto incomplete
"%JAVA%" -cp "HOLM.jar" holm.dataaccess.IntegrationTest
if errorlevel 1 goto failed
if not defined HOLM_CI pause
exit /b 0
:incomplete
echo Extract the entire ZIP. Keep HOLM.jar and the lib and runtime folders together.
:failed
echo Check the message above. Use a writable folder and close other HOLM servers.
if not defined HOLM_CI pause
exit /b 1
