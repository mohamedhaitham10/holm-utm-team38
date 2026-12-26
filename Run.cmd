@echo off
setlocal
cd /d "%~dp0"
if defined JAVA_HOME set "PATH=%JAVA_HOME%\bin;%PATH%"
if exist "runtime\bin\java.exe" (
  set "HOLM_URL="
  set "HOLM_USER="
  set "HOLM_PASSWORD="
  "runtime\bin\java.exe" -Dbrowse=true -cp "out;src\main\resources;lib\*" holm.Main
) else (
  call Build.cmd
  if errorlevel 1 goto failed
  java -Dbrowse=true -cp "out;src\main\resources;lib\*" holm.Main
)
if not errorlevel 1 exit /b 0
:failed
echo Check that port 8738 is free and the project is extracted to a writable folder.
pause
exit /b 1
