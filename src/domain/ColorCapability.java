package domain;

public class ColorCapability implements Capability {
    @Override public String key() { return "color"; }
    @Override public void validate(String value) {
        int v = Integer.parseInt(value);
        if (v < 2700 || v > 6500) throw new IllegalArgumentException("Диапазон: 2700–6500");
    }
}