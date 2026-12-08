import java.util.*;

class LightActuator extends Actuator {
    public LightActuator(String id, String room, int brightness, int temperature) {
        super(id, "light", "SmartLight", Protocol.ZIGBEE, room, "hub-1");
        initState("brightness", String.valueOf(brightness));
        initState("color", String.valueOf(temperature));
        initState("on_off", "true");
    }
    public int getBrightness() { return Integer.parseInt(getDesired().get("brightness")); }
    public int getColorTemperature() { return Integer.parseInt(getDesired().get("color")); }
    public boolean isOn() { return Boolean.parseBoolean(getDesired().get("on_off")); }
    public void setBrightness(int value) { setDesiredState("brightness", String.valueOf(value)); }
    public void setColorTemperature(int value) { setDesiredState("color", String.valueOf(value)); }
    public void setOn(boolean on) { setDesiredState("on_off", String.valueOf(on)); }
    @Override public boolean isCapabilitySupported(String c) {
        return c != null && Set.of("brightness", "color", "on_off").contains(c);
    }
    @Override public String describe() {
        return baseDescription() + ", яркость " + getBrightness() + "%, "
                + getColorTemperature() + " K, включён: " + isOn();
    }
    @Override public String getInfo() { return describe(); }
}
