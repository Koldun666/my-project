package domain;

public interface BatteryReporter {
    int getBattery();
    void reportBattery(int value);
}