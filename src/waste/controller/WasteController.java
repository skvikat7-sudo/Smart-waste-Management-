package waste.controller;

import waste.exception.InvalidWasteException;
import waste.model.*;
import java.util.Locale;

public class WasteController {
    public static WasteResult process(int id, String category, double weight)
            throws InvalidWasteException {
        if (id <= 0)
            throw new InvalidWasteException("Batch ID must be positive.");
        if (Double.isNaN(weight) || Double.isInfinite(weight))
            throw new InvalidWasteException("Waste weight must be a valid number.");
        if (weight <= 0)
            throw new InvalidWasteException("Waste weight must be positive.");
        if (weight > 1000)
            throw new InvalidWasteException("Waste weight must not exceed 1,000 kg.");

        String type = category.toUpperCase(Locale.ROOT);
        WasteProcessor processor;
        switch (type) {
            case "BIODEGRADABLE": processor = new BiodegradableWaste(weight); break;
            case "RECYCLABLE": processor = new RecyclableWaste(weight); break;
            case "ELECTRONIC": processor = new ElectronicWaste(weight); break;
            default: throw new InvalidWasteException("Invalid waste category.");
        }
        return new WasteResult(processor.processWaste(), weight,
                processor.getRecoverableWeight());
    }
}
