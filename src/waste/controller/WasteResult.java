package waste.controller;

import java.util.Locale;

// This class is intentionally small. The problem only needs three output values.
public class WasteResult {
    private final String method;
    private final double recoverable;
    private final double residual;

    public WasteResult(String method, double total, double recoverable) {
        this.method = method;
        this.recoverable = recoverable;
        this.residual = total - recoverable;
    }

    public String getMethod() { return method; }
    public double getRecoverable() { return recoverable; }
    public double getResidual() { return residual; }

    public String format() {
        return String.format(Locale.ROOT,
                "Processing Method: %s%nRecoverable Weight: %.2f kg%nResidual Weight: %.2f kg",
                method, recoverable, residual);
    }
}
