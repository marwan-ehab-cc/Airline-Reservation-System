@echo off
cd /d "%~dp0tar"
call mvnw.cmd compile javafx:run
if errorlevel 1 pause
