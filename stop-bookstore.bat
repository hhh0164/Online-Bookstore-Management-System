@echo off
setlocal
powershell -NoProfile -File "%~dp0scripts\start-bookstore.ps1" -Stop
if errorlevel 1 pause
endlocal
