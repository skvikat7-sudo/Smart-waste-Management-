@echo off
cd /d "%~dp0"
where java >nul 2>nul || (echo Java is required. Install Java 8 or later, or use your installed Java executable. & pause & exit /b 1)
java -jar Smart_Waste_Segregation_System.jar
if errorlevel 1 pause
