package waste.model;

public class RecyclableWaste implements WasteProcessor {
    private final double weight;

    public RecyclableWaste(double weight) {
        this.weight = weight;
    }

    @Override
    public String processWaste() {
        return "Recycling";
    }

    @Override
    public double getRecoverableWeight() {
        return weight * 0.80;
    }
}
