@echo off
cd /d "%~dp0"
where javac >nul 2>nul || (echo Install a Java JDK or use the supplied JAR. & pause & exit /b 1)
if not exist build\classes mkdir build\classes
(for /r src %%f in (*.java) do @echo "%%f") > build\sources.txt
javac -encoding UTF-8 -source 8 -target 8 -d build\classes @build\sources.txt
if errorlevel 1 (pause & exit /b 1)
xcopy /E /I /Y resources build\classes >nul
jar cfe Smart_Waste_Segregation_System.jar waste.controller.WasteApp -C build\classes .
if errorlevel 1 (pause & exit /b 1)
echo Build completed.
pause
