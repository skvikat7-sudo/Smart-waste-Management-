@echo off
cd /d "%~dp0"
where java >nul 2>nul || (echo Java is required. & pause & exit /b 1)
echo Enter batch ID, waste category and weight in kg:
java -jar Smart_Waste_Segregation_System.jar --console
pause
