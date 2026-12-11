@echo off
setlocal
powershell -NoProfile -File "%~dp0scripts\start-bookstore.ps1" %*
if errorlevel 1 pause
endlocal
