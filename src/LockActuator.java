import java.util.*;

class LockActuator extends Actuator {
    public LockActuator(String id, String room, boolean locked, int battery) {
        super(id, "lock", "Secure", Protocol.ZWAVE, room, "hub-1");
        initState("lock", String.valueOf(locked));
        initState("battery", String.valueOf(battery));
    }
    public boolean isLocked() { return Boolean.parseBoolean(getDesired().get("lock")); }
    public int getBattery() { return Integer.parseInt(getReported().get("battery")); }
    public void setLocked(boolean locked) { setDesiredState("lock", String.valueOf(locked)); }
    public void reportBattery(int value) {
        checkRange(value, 0, 100);
        // Battery is telemetry, not a user command.
        setReportedState("battery", String.valueOf(value));
        setDesiredState("battery", String.valueOf(value));
    }
    @Override public boolean isCapabilitySupported(String c) {
        return c != null && Set.of("lock", "battery").contains(c);
    }
    @Override public String describe() {
        return baseDescription() + ", " + (isLocked() ? "закрыт" : "открыт")
                + ", батарея " + getBattery() + "%";
    }
    @Override public String getInfo() { return describe(); }
}
