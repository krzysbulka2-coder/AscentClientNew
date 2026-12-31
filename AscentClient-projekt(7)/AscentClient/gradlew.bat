@echo off
setlocal
set APP_HOME=%~dp0
set DIST=gradle-8.12-bin
set BASE=%GRADLE_USER_HOME%\wrapper\dists\%DIST%
if "%GRADLE_USER_HOME%"=="" set BASE=%USERPROFILE%\.gradle\wrapper\dists\%DIST%
if not exist "%BASE%\%DIST%\lib\gradle-launcher-8.12.jar" (
  mkdir "%BASE%" 2>nul
  powershell -Command "Invoke-WebRequest -Uri 'https://services.gradle.org/distributions/%DIST%.zip' -OutFile '%BASE%\%DIST%.zip'; Expand-Archive -Path '%BASE%\%DIST%.zip' -DestinationPath '%BASE%' -Force"
)
set CLASSPATH=
for %%i in ("%BASE%\%DIST%\lib\*.jar") do call set CLASSPATH=%%CLASSPATH%%;%%i
java -Xmx1g -classpath "%CLASSPATH%" org.gradle.launcher.GradleMain %*
