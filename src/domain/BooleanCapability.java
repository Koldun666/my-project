package domain;

public class BooleanCapability implements Capability {
    private final String key;
    public BooleanCapability(String key) { this.key = key; }
    @Override public String key() { return key; }
    @Override public void validate(String value) {
        if (!"true".equals(value) && !"false".equals(value))
            throw new IllegalArgumentException("Требуется true или false");
    }
}