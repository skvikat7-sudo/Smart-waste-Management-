@echo off
setlocal EnableDelayedExpansion
cd /d "%~dp0"
where java >nul 2>nul || (echo Java 8 or newer is required. & pause & exit /b 1)
set "batch="
echo Example: 101 RECYCLABLE 100
set /p "batch=Enter batch ID, category and weight in kg: "
java -Duser.language=en -Duser.country=US -jar Smart_Waste_Segregation_System.jar !batch!
pause
