# Smart Waste Segregation System — Problem 19

**B25CS35 Programming with Java** | Don Bosco Institute of Technology

- S.K. Vikat — 1DB25CS139
- Pavithra S — 1DB25CS118

## Quick start
1. Download the [project ZIP](https://github.com/skvikat7-sudo/Smart-waste-Management-/archive/refs/heads/main.zip) and extract it.
2. Open the extracted folder and double-click `Run_Windows.bat`. The standalone Java app opens with batch 101 already processed.
3. Enter the batch ID and weight, select a category, and click **Process batch** or press Enter in a field. For the invalid case, use 101, Electronic and -10.
4. To demonstrate console output, double-click `Run_Console.bat` and enter one line containing the ID, category and weight.

![Desktop view after processing 100 kg of recyclable waste](previews/Valid_Recyclable.png)

[Project report](Smart_Waste_Segregation_System_Report.pdf) · [Java controller](src/waste/controller/WasteController.java)

Java 8 or newer is required. The supplied JAR is not a bundled Java runtime.
On macOS / Linux / Windows terminal:
```
java -jar Smart_Waste_Segregation_System.jar
java -jar Smart_Waste_Segregation_System.jar --console
```
For console mode, enter a single line, e.g. `101 RECYCLABLE 100`. Use `--console` in headless environments.

## Build and test
Use the included build scripts with a JDK (javac and jar on PATH). The prebuilt JAR has Java 8-targeted bytecode and was executed using Java 21. Automated verification: `python tests/test_console.py` (Python 3 only needed for the test runner, not the application). See docs/Test_Results.txt for captured results.

## Requirements and calculation
| Category | Method | Recovery |
|---|---|---:|
| BIODEGRADABLE | Composting | 60% |
| RECYCLABLE | Recycling | 80% |
| ELECTRONIC | Material recovery | 40% |

Recovery = total weight × assumed rate. Residual = total − recovery.
Batch ID is a positive integer, weight is finite and must be greater than zero and at most 1,000 kg. Unknown categories and malformed input are rejected. Rates are exercise assumptions, not real-world operational guarantees.

## Simple project structure
- `waste.model`: interface and three concrete processor classes.
- `waste.exception`: checked InvalidWasteException.
- `waste.controller`: validation, runtime dispatch, result formatting and console entry point.
- `waste.ui`: Swing controls and Java2D rendering. Glass samples a cached landscape and bends it along the rim. Only the GitHub button opens a browser.
- `previews/`: run `java -Djava.awt.headless=true -cp Smart_Waste_Segregation_System.jar tests/DesktopPreview.java` with JDK 11+ to verify and regenerate four desktop captures.
- `build/make_report.py`: run with Python 3 and ReportLab to rebuild the PDF from the previews, college emblems and Java sources.
- `tests/`: repeatable console verification.
- `docs/`: test transcript, rubric, viva and documentation.
- `resources/fonts/`: IBM Plex Sans under the included SIL Open Font License.

No network, database, hardware, paid dependencies or admin permission is required once Java is available.

## Required test cases
```
101 RECYCLABLE 100
Processing Method: Recycling
Recoverable Weight: 80.00 kg
Residual Weight: 20.00 kg
```
```
101 ELECTRONIC -10
InvalidWasteException: Waste weight must be positive.
```
