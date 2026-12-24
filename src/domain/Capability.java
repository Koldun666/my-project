package domain;

public interface Capability {
    String key();
    void validate(String value);
}