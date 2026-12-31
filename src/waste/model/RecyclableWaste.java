package waste.model;

public class RecyclableWaste implements WasteProcessor {
    private final double weight;

    public RecyclableWaste(double weight) {
        this.weight = weight;
    }

    public String processWaste() {
        return "Recycling";
    }

    public double getRecoverableWeight() {
        return weight * 0.80;
    }
}
