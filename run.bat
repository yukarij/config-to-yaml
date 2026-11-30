@echo off
setlocal
cd /d "%~dp0"
call mvn -q -DskipTests package 1>&2
if errorlevel 1 exit /b 1
java -jar target\config-to-yaml.jar %*
exit /b %errorlevel%
