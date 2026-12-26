@echo off
setlocal
cd /d "%~dp0"
if defined JAVA_HOME set "PATH=%JAVA_HOME%\bin;%PATH%"
where javac >nul 2>nul || (echo JDK 17 or newer required for a source build. & exit /b 1)
if not exist lib mkdir lib
if not exist lib\h2-2.3.232.jar (
  curl.exe -fLsS "https://repo.maven.apache.org/maven2/com/h2database/h2/2.3.232/h2-2.3.232.jar" -o lib\h2-2.3.232.jar || exit /b 1
)
powershell.exe -NoProfile -Command "if ([BitConverter]::ToString([Security.Cryptography.SHA256]::Create().ComputeHash([IO.File]::ReadAllBytes('lib/h2-2.3.232.jar'))).Replace('-','') -ne '8DAE62D22DB8982C3DCB3826EDB9C727C5D302063A67EEF7D63D82DE401F07D3') {exit 1}" || exit /b 1
for %%F in (schema.sql demo.sql index.html app.js style.css) do if not exist "src\main\resources\%%F" (
  echo Missing src\main\resources\%%F. Extract the full project before building.
  exit /b 1
)
if not exist out mkdir out
if exist "out\holm\domain\controller\FlightPlanRequest.class" del /q "out\holm\domain\controller\FlightPlanRequest.class"
javac -encoding UTF-8 --release 17 -d out src/main/java/holm/*.java src/main/java/holm/view/*.java src/main/java/holm/domain/controller/*.java src/main/java/holm/domain/entity/*.java src/main/java/holm/dataaccess/*.java src/test/java/holm/dataaccess/*.java || exit /b 1
>out\MANIFEST.MF echo Main-Class: holm.Main
>>out\MANIFEST.MF echo Class-Path: lib/h2-2.3.232.jar
jar --create --file HOLM.jar --manifest out\MANIFEST.MF -C out holm -C src\main\resources . || exit /b 1
exit /b 0
