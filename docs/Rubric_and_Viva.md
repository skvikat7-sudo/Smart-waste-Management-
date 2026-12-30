# Rubric and viva preparation

| Criterion | Marks | Demonstration |
|---|---:|---|
| Business logic | 3 | All rates, recovery and residual; 1,000 kg max |
| Java/OOP concepts | 4 | Interface, three implementing classes, encapsulation, runtime polymorphism |
| Packages/modularity | 2 | Model, exception, controller, UI |
| Exception handling | 2 | Checked InvalidWasteException, malformed input handling |
| Mandatory test cases | 3 | Both specified cases matched exactly |
| Code readability | 1 | Clear names, modular methods, concise core |
| Project report | 10 | Report, workflow, UML, actual GUI renders, tests |
| Total | 25 | Assessment by course faculty |

## Key viva questions
1. **Why an interface?** It specifies a common contract which all three processing implementations must follow.
2. **Where is polymorphism?** The controller declares a WasteProcessor reference and assigns an instance of the selected class. Java invokes its overridden method at runtime.
3. **What is encapsulation?** Each processor keeps its weight private and exposes behavior through methods.
4. **What is a checked exception?** InvalidWasteException extends Exception, so code calling a method that throws it must catch or declare it.
5. **Why add packages?** They separate the model, validation, UI and exception responsibilities.
6. **How is residual weight found?** Subtract recoverable weight from total weight.
7. **What if the weight is 1000?** The upper bound is inclusive; it is valid.
8. **Why share the controller?** Console and Swing execute identical business rules, avoiding inconsistent duplicate logic.
9. **What is method overriding?** Each concrete processor defines the methods declared by WasteProcessor.
10. **Are these real recovery rates?** No, they are assumptions specified in the exercise.
11. **Does this physically sort waste?** No; it is a software simulation of classification and material recovery.
12. **Can you add a waste type?** Implement WasteProcessor in a new class and add its selection to the controller.

## Live demo sequence
- Process recyclable 100 kg: Recycling, 80.00 kg recovery and 20.00 kg residual.
- Process biodegradable 250 kg: Composting, 150.00 kg recovery and 100.00 kg residual.
- Process electronic 50 kg: Material recovery, 20.00 kg recovery and 30.00 kg residual.
- Enter -10 kg: exception, no stale result.
- Open Java execution details to show the runtime processor class.
- Switch to console and run both mandatory test cases.
