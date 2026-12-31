# Simple viva preparation

## Marking rubric

| Criterion | Marks | What to show |
|---|---:|---|
| Business logic | 3 | Correct recovery and residual formulas |
| Java/OOP concepts | 4 | Interface, implementation, overriding, polymorphism |
| Packages/modularity | 2 | Model, controller and exception packages |
| Exception handling | 2 | InvalidWasteException |
| Mandatory test cases | 3 | Both given inputs work exactly |
| Code readability | 1 | Short, clear classes |
| Project report | 10 | Requirements, algorithm, diagram, output and source |
| Total | 25 | |

## Explain the project in one sentence

The program reads a waste category and weight, selects the correct processor, calculates recovered and leftover weight, and rejects invalid input.

## Explain each file

- WasteProcessor.java: common interface with two required methods.
- BiodegradableWaste.java: returns Composting and 60% recovery.
- RecyclableWaste.java: returns Recycling and 80% recovery.
- ElectronicWaste.java: returns Material recovery and 40% recovery.
- InvalidWasteException.java: stores an invalid-input message.
- WasteController.java: validates input and selects the processor.
- WasteResult.java: calculates residual weight and formats output.
- WasteApp.java: reads input and prints the result.

## Easy viva answers

1. Why use an interface?  
   All waste processors need the same two methods, so the interface gives them one common structure.

2. Where is polymorphism?  
   The variable type is WasteProcessor, but it can store any of the three processor objects. The correct overridden method runs automatically.

3. What is the formula?  
   Recoverable weight is total weight multiplied by the category percentage. Residual weight is total minus recoverable.

4. Why is weight private?  
   It demonstrates encapsulation. The class controls its own data.

5. Why use a custom exception?  
   Invalid input needs a clear, project-specific error message.

6. What happens for 101 RECYCLABLE 100?  
   The program selects RecyclableWaste, calculates 80 kg recovered and 20 kg residual.

7. What happens for 101 ELECTRONIC -10?  
   The program rejects the negative weight and throws InvalidWasteException.

8. Is this a real waste machine?  
   No. It is a Java simulation of the classification and calculation process.

## Demo inputs

    101 RECYCLABLE 100
    101 ELECTRONIC -10
    102 BIODEGRADABLE 250
    103 ELECTRONIC 50
