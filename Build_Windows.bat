@echo off
cd /d "%~dp0"
if not exist build\classes mkdir build\classes
javac -encoding UTF-8 -source 8 -target 8 -d build\classes -sourcepath src src\waste\controller\WasteApp.java
if errorlevel 1 (pause & exit /b 1)
jar cfe Smart_Waste_Segregation_System.jar waste.controller.WasteApp -C build\classes .
if errorlevel 1 (pause & exit /b 1)
echo Build completed.
pause
