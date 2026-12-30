from pathlib import Path
import subprocess
import sys

jar = Path(__file__).resolve().parents[1] / "Smart_Waste_Segregation_System.jar"
def valid(method, recovered, residual):
    return f"Processing Method: {method}\nRecoverable Weight: {recovered:.2f} kg\nResidual Weight: {residual:.2f} kg"
def invalid(msg):
    return "InvalidWasteException: " + msg
cases = [
    ("Required valid", "101 RECYCLABLE 100", valid("Recycling", 80, 20)),
    ("Required invalid", "101 ELECTRONIC -10", invalid("Waste weight must be positive.")),
    ("Biodegradable", "102 BIODEGRADABLE 250", valid("Composting", 150, 100)),
    ("Electronic", "103 ELECTRONIC 50", valid("Material recovery", 20, 30)),
    ("Maximum weight", "104 RECYCLABLE 1000", valid("Recycling", 800, 200)),
    ("Above maximum", "105 RECYCLABLE 1000.01", invalid("Waste weight must not exceed 1,000 kg.")),
    ("Zero weight", "106 BIODEGRADABLE 0", invalid("Waste weight must be positive.")),
    ("Zero ID", "0 BIODEGRADABLE 10", invalid("Batch ID must be positive.")),
    ("Negative ID", "-1 RECYCLABLE 10", invalid("Batch ID must be positive.")),
    ("Unknown category", "107 PLASTIC 10", invalid("Invalid waste category.")),
    ("Malformed input", "108 ELECTRONIC abc", invalid("Enter a valid batch ID, category and weight.")),
    ("Nonfinite weight", "109 ELECTRONIC NaN", invalid("Waste weight must be a finite number.")),
    ("Decimal weight", "110 biodegradable 12.5", valid("Composting", 7.5, 5)),
]
failed = 0
for name, data, expected in cases:
    p = subprocess.run(["java", "-jar", str(jar), "--console"], input=data+"\n", capture_output=True, text=True)
    actual = p.stdout.strip()
    ok = p.returncode == 0 and actual == expected
    failed += not ok
    print(f"{name}: {'PASS' if ok else 'FAIL'}\nInput: {data}\n{actual}\n")
    if not ok: print("Expected:", expected, "\nError:", p.stderr)
print(f"{len(cases)-failed}/{len(cases)} tests passed.")
sys.exit(int(failed > 0))
