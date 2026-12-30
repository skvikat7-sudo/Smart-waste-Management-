package waste.controller;

import java.util.Locale;
import waste.model.*;
import waste.exception.InvalidWasteException;

public class WasteController {
    public static WasteResult process(int id, String category, double weight)
            throws InvalidWasteException {
        if (id <= 0)
            throw new InvalidWasteException("Batch ID must be positive.");
        if (!Double.isFinite(weight))
            throw new InvalidWasteException("Waste weight must be a finite number.");
        if (weight <= 0)
            throw new InvalidWasteException("Waste weight must be positive.");
        if (weight > 1000)
            throw new InvalidWasteException("Waste weight must not exceed 1,000 kg.");

        String type = category == null ? "" : category.trim().toUpperCase(Locale.ROOT);
        WasteProcessor processor;
        switch (type) {
            case "BIODEGRADABLE": processor = new BiodegradableWaste(weight); break;
            case "RECYCLABLE": processor = new RecyclableWaste(weight); break;
            case "ELECTRONIC": processor = new ElectronicWaste(weight); break;
            default: throw new InvalidWasteException("Invalid waste category.");
        }
        // Interface reference invokes the selected class at runtime.
        return new WasteResult(id, type, processor.processWaste(),
            processor.getClass().getSimpleName(), weight, processor.getRecoverableWeight());
    }
}
