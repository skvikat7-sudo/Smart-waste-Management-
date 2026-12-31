package waste.model;

public class BiodegradableWaste implements WasteProcessor {
    private final double weight;

    public BiodegradableWaste(double weight) {
        this.weight = weight;
    }

    public String processWaste() {
        return "Composting";
    }

    public double getRecoverableWeight() {
        return weight * 0.60;
    }
}
