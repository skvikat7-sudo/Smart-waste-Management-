# Smart Waste Segregation System | Problem 19

B25CS35 Programming with Java, semester III, section A  
S.K. Vikat (1DB25CS139) and Pavithra S (1DB25CS118)

## Run the submission

Extract the [submission ZIP](https://github.com/skvikat7-sudo/Smart-waste-Management-/archive/refs/heads/syllabus-submission.zip) and double-click **Run_Windows.bat**. Java 8 or newer is required.

Type one batch on one line and press Enter.

    101 RECYCLABLE 100

Expected output

    Processing Method: Recycling
    Recoverable Weight: 80.00 kg
    Residual Weight: 20.00 kg

Run it again with the invalid batch.

    101 ELECTRONIC -10

Expected output

    InvalidWasteException: Waste weight must be positive.

The Windows launcher passes the input to Java as three command-line arguments. In a terminal, pass all three values after the JAR name.

    java -jar Smart_Waste_Segregation_System.jar 101 RECYCLABLE 100
    java -jar Smart_Waste_Segregation_System.jar 101 ELECTRONIC -10

## Viva guide

Open [WasteApp.java](src/waste/controller/WasteApp.java). The input array holds "101", "RECYCLABLE" and "100". Java converts the ID and weight to numbers, checks their limits and creates a RecyclableWaste object. The processor returns the method name and 80 kg. Subtraction gives 20 kg of residual waste.

| Notes | What to point to |
|---|---|
| Module 1, pp. 15-23, 41-46 | Private fields, constructors, this, methods, static and final. |
| Module 2, pp. 20-27 | InvalidWasteException extends Exception. Java selects the implementation of the interface methods at runtime. |
| Module 3, pp. 2-7, 18-24 | Three packages, imports, one [WasteProcessor](src/waste/model/WasteProcessor.java) interface and three implementations. |
| Module 4, pp. 8-13, 16-19, 25 | Command-line arguments, number conversion, multiple catch clauses, throw and [InvalidWasteException](src/waste/exception/InvalidWasteException.java). |

Module 5 covers generics and collections. Processing one batch requires neither.

Module 4, page 11 uses Integer.parseInt. The program also calls Double.parseDouble for decimal weights, Double.isNaN to reject NaN, equalsIgnoreCase for category comparison and printf to print two decimal places. The slides cover these concepts without showing every helper method individually.

## Business rules

| Category | Method | Recovery |
|---|---|---:|
| [BIODEGRADABLE](src/waste/model/BiodegradableWaste.java) | Composting | 60% |
| [RECYCLABLE](src/waste/model/RecyclableWaste.java) | Recycling | 80% |
| [ELECTRONIC](src/waste/model/ElectronicWaste.java) | Material recovery | 40% |

Batch IDs must be positive integers. Weight must be greater than zero and at most 1,000 kg. The recovery rates are assumptions for this exercise.

[Project report](Smart_Waste_Segregation_System_Report.pdf) · [Test results](docs/Test_Results.txt)

The six Java files in src comprise the whole program. Rebuild with a JDK using Build_Windows.bat on Windows or bash build.sh on macOS or Linux.
