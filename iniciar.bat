@echo off
chcp 65001 >nul
cd /d "%~dp0"
if not exist "db.properties" (
  echo Copie db.properties.example para db.properties e configure seu MySQL.
  pause
  exit /b 1
)
java -jar "executavel\cenaflix-podcasts-3.0.0.jar" "db.properties"
if errorlevel 1 pause
