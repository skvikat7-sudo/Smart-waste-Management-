package waste.model;

public class ElectronicWaste implements WasteProcessor {
    private final double weight;

    public ElectronicWaste(double weight) {
        this.weight = weight;
    }

    public String processWaste() {
        return "Material recovery";
    }

    public double getRecoverableWeight() {
        return weight * 0.40;
    }
}
