package domain;

public class CurtainActuator extends Actuator {
    public CurtainActuator(String id, String room, int position) {
        super(id, "curtain", "WindowTech", Protocol.WIFI, room, "hub-1");
        registerCapability(new PositionCapability());
        registerCapability(new DirectionCapability());
        initState("position", String.valueOf(position));
        initState("open_close", "STOP");
    }
    public int getPosition() { return Integer.parseInt(getDesired().get("position")); }
    public String getDirection() { return getDesired().get("open_close"); }
    public void setPosition(int value) { setDesiredState("position", String.valueOf(value)); }
    public void setDirection(String direction) { setDesiredState("open_close", direction); }
    @Override public String describe() {
        return baseDescription() + ", позиция " + getPosition() + "%, " + getDirection();
    }
}