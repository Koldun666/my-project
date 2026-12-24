package domain;

public class LockActuator extends Actuator implements BatteryReporter {
    public LockActuator(String id, String room, boolean locked, int battery) {
        super(id, "lock", "Secure", Protocol.ZWAVE, room, "hub-1");
        registerCapability(new BooleanCapability("lock"));
        registerCapability(new BatteryCapability());
        initState("lock", String.valueOf(locked));
        initState("battery", String.valueOf(battery));
    }
    public boolean isLocked() { return Boolean.parseBoolean(getDesired().get("lock")); }
    @Override public int getBattery() { return Integer.parseInt(getReported().get("battery")); }
    public void setLocked(boolean locked) { setDesiredState("lock", String.valueOf(locked)); }
    @Override public void reportBattery(int value) {
        setReportedState("battery", String.valueOf(value));
        setDesiredState("battery", String.valueOf(value));
    }
    @Override public String describe() {
        return baseDescription() + ", " + (isLocked() ? "закрыт" : "открыт")
                + ", батарея " + getBattery() + "%";
    }
}