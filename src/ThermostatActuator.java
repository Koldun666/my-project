import java.util.*;

class ThermostatActuator extends Actuator {
    public ThermostatActuator(String id, String room, int target, int current) {
        super(id, "thermostat", "Climate", Protocol.THREAD_MATTER, room, "hub-1");
        setDesiredState("temperature", String.valueOf(target));
        setReportedState("temperature", String.valueOf(current));
        initState("mode", "HEAT");
    }
    public int getTargetTemperature() { return Integer.parseInt(getDesired().get("temperature")); }
    public int getCurrentTemperature() { return Integer.parseInt(getReported().get("temperature")); }
    public String getMode() { return getDesired().get("mode"); }
    public void setTargetTemperature(int t) { setDesiredState("temperature", String.valueOf(t)); }
    public void reportCurrentTemperature(int t) { setReportedState("temperature", String.valueOf(t)); }
    public void setMode(String mode) { setDesiredState("mode", mode); }
    @Override public boolean isCapabilitySupported(String c) {
        return c != null && Set.of("temperature", "mode").contains(c);
    }
    @Override public String describe() {
        return baseDescription() + ", цель " + getTargetTemperature()
                + " °C, факт " + getCurrentTemperature() + " °C, " + getMode();
    }
    @Override public String getInfo() { return describe(); }
}
