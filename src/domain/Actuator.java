package domain;

import java.util.*;

public abstract class Actuator implements Cloneable, Searchable {
    private final String id, type, manufacturer, room, gatewayId;
    private final Protocol protocol;
    private DeviceState state = new DeviceState();
    private final Map<String, Capability> capabilities = new LinkedHashMap<>();

    protected Actuator(String id, String type, String manufacturer,
                       Protocol protocol, String room, String gatewayId) {
        this.id = required(id); this.type = required(type);
        this.manufacturer = required(manufacturer);
        this.protocol = Objects.requireNonNull(protocol);
        this.room = required(room); this.gatewayId = required(gatewayId);
    }

    protected void registerCapability(Capability c) {
        capabilities.put(c.key(), c);
    }

    private static String required(String s) {
        if (s == null || s.isBlank()) throw new IllegalArgumentException("Пустое поле");
        return s;
    }

    public String getId() { return id; }
    public String getType() { return type; }
    public String getManufacturer() { return manufacturer; }
    public Protocol getProtocol() { return protocol; }
    public String getRoom() { return room; }
    public String getGatewayId() { return gatewayId; }

    public abstract String describe();

    public boolean isCapabilitySupported(String c) {
        return c != null && capabilities.containsKey(c);
    }

    protected String baseDescription() {
        return id + " [" + type + "] " + manufacturer + ", " + protocol
                + ", " + room + ", шлюз " + gatewayId;
    }

    public String getInfo() { return describe(); }

    public void validateState(String key, String value) {
        Capability cap = capabilities.get(key);
        if (cap == null) throw new IllegalArgumentException("Нет возможности: " + key);
        Objects.requireNonNull(value);
        cap.validate(value);
    }

    public void setDesiredState(String key, String value) {
        validateState(key, value); state.setDesired(key, value);
    }
    public void setReportedState(String key, String value) {
        validateState(key, value); state.setReported(key, value);
    }

    public Map<String, String> getDesired() { return state.getDesired(); }
    public Map<String, String> getReported() { return state.getReported(); }
    public DeviceState getState() { return state.copy(); }

    protected void initState(String key, String value) {
        setDesiredState(key, value); setReportedState(key, value);
    }

    @Override public boolean matches(String keyword) {
        return describe().toLowerCase(Locale.ROOT).contains(keyword.toLowerCase(Locale.ROOT));
    }

    @Override public Actuator clone() {
        try {
            Actuator copy = (Actuator) super.clone();
            copy.state = state.copy();
            return copy;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }

    @Override public boolean equals(Object obj) {
        return obj instanceof Actuator && id.equals(((Actuator)obj).id);
    }
    @Override public int hashCode() { return id.hashCode(); }
    @Override public String toString() { return getInfo(); }
}