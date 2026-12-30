#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
mkdir -p build/classes
find src -name '*.java' > build/sources.txt
javac -encoding UTF-8 -source 8 -target 8 -d build/classes @build/sources.txt
cp -R resources/. build/classes/
jar cfe Smart_Waste_Segregation_System.jar waste.controller.WasteApp -C build/classes .
