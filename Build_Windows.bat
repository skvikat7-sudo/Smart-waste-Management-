@echo off
cd /d "%~dp0"
where javac >nul 2>nul || (echo Install a Java JDK or use the supplied JAR. & pause & exit /b 1)
if not exist build\desktop mkdir build\desktop
(for /r src %%f in (*.java) do @echo "%%f") > build\sources.txt
javac -encoding UTF-8 -source 8 -target 8 -d build\desktop @build\sources.txt
if errorlevel 1 (pause & exit /b 1)
jar cfe Smart_Waste_Segregation_System.jar waste.controller.WasteApp -C build\desktop .
if errorlevel 1 (pause & exit /b 1)
echo Build completed.
pause
