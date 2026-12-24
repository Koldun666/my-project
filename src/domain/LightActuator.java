package domain;

public class LightActuator extends Actuator {
    public LightActuator(String id, String room, int brightness, int temperature) {
        super(id, "light", "SmartLight", Protocol.ZIGBEE, room, "hub-1");
        registerCapability(new BrightnessCapability());
        registerCapability(new ColorCapability());
        registerCapability(new BooleanCapability("on_off"));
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
    @Override public String describe() {
        return baseDescription() + ", яркость " + getBrightness() + "%, "
                + getColorTemperature() + " K, включён: " + isOn();
    }
}