package waste.controller;

import java.util.Locale;

// Immutable result shared by the console and desktop interface.
public final class WasteResult {
    public final int batchId;
    public final String category, method, processorClass;
    public final double total, recoverable, residual;

    public WasteResult(int id, String category, String method, String processorClass,
                       double total, double recoverable) {
        this.batchId = id;
        this.category = category;
        this.method = method;
        this.processorClass = processorClass;
        this.total = total;
        this.recoverable = recoverable;
        this.residual = total - recoverable;
    }

    public String format() {
        return String.format(Locale.ROOT,
            "Processing Method: %s%nRecoverable Weight: %.2f kg%nResidual Weight: %.2f kg",
            method, recoverable, residual);
    }
}
