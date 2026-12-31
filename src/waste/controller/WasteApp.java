package waste.controller;

import waste.model.*;
import waste.exception.InvalidWasteException;

public class WasteApp {
    public static void main(String[] args) {
        try {
            if (args.length != 3)
                throw new InvalidWasteException("Enter batch ID, category and weight.");

            int id = Integer.parseInt(args[0]);
            String category = args[1];
            double weight = Double.parseDouble(args[2]);

            if (id <= 0)
                throw new InvalidWasteException("Batch ID must be positive.");
            if (weight <= 0)
                throw new InvalidWasteException("Waste weight must be positive.");
            if (weight > 1000)
                throw new InvalidWasteException("Waste weight must not exceed 1,000 kg.");
            if (Double.isNaN(weight))
                throw new InvalidWasteException("Waste weight must be a valid number.");

            WasteProcessor processor;
            if ("BIODEGRADABLE".equalsIgnoreCase(category))
                processor = new BiodegradableWaste(weight);
            else if ("RECYCLABLE".equalsIgnoreCase(category))
                processor = new RecyclableWaste(weight);
            else if ("ELECTRONIC".equalsIgnoreCase(category))
                processor = new ElectronicWaste(weight);
            else
                throw new InvalidWasteException("Invalid waste category.");

            double recovered = processor.getRecoverableWeight();
            double residual = weight - recovered;

            System.out.println("Processing Method: " + processor.processWaste());
            System.out.printf("Recoverable Weight: %.2f kg%n", recovered);
            System.out.printf("Residual Weight: %.2f kg%n", residual);
        } catch (InvalidWasteException e) {
            System.out.println("InvalidWasteException: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println("InvalidWasteException: Enter a valid batch ID, category and weight.");
        }
    }
}
