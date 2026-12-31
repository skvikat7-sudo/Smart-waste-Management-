# Smart Waste Segregation System — Problem 19

**B25CS35 Programming with Java** | Don Bosco Institute of Technology

- S.K. Vikat — 1DB25CS139
- Pavithra S — 1DB25CS118

## Quick start
1. Extract the entire ZIP.
2. Double-click `Run_Windows.bat` to open the Apple-style Liquid Glass Lab UI.
3. Use `Run_Console.bat` when demonstrating the Java console output.
3. Enter one line containing batch ID, category and weight.
4. For the required console demo, double-click `Run_Console.bat`.

Java 8 or newer is required. The supplied JAR is not a bundled Java runtime.
On macOS / Linux / Windows terminal:
```
java -jar Smart_Waste_Segregation_System.jar
java -jar Smart_Waste_Segregation_System.jar --console
```
For console mode, enter a single line, e.g. `101 RECYCLABLE 100`. In headless environments the JAR uses console mode automatically.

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
 - `waste.ui`: glassmorphism presentation layer only; it calls the same controller.
 - `previews/`: optional demonstration images.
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
