@echo off
chcp 65001 >nul
cd /d "%~dp0"
where codex >nul 2>&1 || (echo Codex CLI not found. See README.txt & pause & exit /b 1)
Daylog.exe daily
pause
