package domain;

import java.util.*;

public final class DeviceState {
    private Map<String, String> desired = new LinkedHashMap<>();
    private Map<String, String> reported = new LinkedHashMap<>();

    public void setDesired(String key, String value) {
        desired.put(Objects.requireNonNull(key), Objects.requireNonNull(value));
    }
    public void setReported(String key, String value) {
        reported.put(Objects.requireNonNull(key), Objects.requireNonNull(value));
    }
    public Map<String, String> getDesired() { return Map.copyOf(desired); }
    public Map<String, String> getReported() { return Map.copyOf(reported); }
    public boolean isInSync() { return desired.equals(reported); }
    public DeviceState copy() {
        DeviceState copy = new DeviceState();
        copy.desired.putAll(desired);
        copy.reported.putAll(reported);
        return copy;
    }
    @Override public String toString() {
        return "desired=" + desired + ", reported=" + reported;
    }
}
