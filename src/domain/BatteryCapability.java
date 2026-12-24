package domain;

public class BatteryCapability implements Capability {
    @Override public String key() { return "battery"; }
    @Override public void validate(String value) {
        int v = Integer.parseInt(value);
        if (v < 0 || v > 100) throw new IllegalArgumentException("Диапазон: 0–100");
    }
}