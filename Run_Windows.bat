@echo off
cd /d "%~dp0"
where java >nul 2>nul || (echo Java is required. Install Java 8 or later, or use your installed Java executable. & pause & exit /b 1)
if exist "%~dp0Smart_Waste_Segregation_System.jar" (
  start "" javaw -jar "%~dp0Smart_Waste_Segregation_System.jar"
) else (
  echo Extract the whole ZIP before launching the application.
  pause
)
