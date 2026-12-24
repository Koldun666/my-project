package domain;

public class TemperatureCapability implements Capability {
    @Override public String key() { return "temperature"; }
    @Override public void validate(String value) {
        int v = Integer.parseInt(value);
        if (v < 5 || v > 35) throw new IllegalArgumentException("Диапазон: 5–35");
    }
}