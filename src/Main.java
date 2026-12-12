import java.util.*;

public class Main {

    static void check(boolean ok, String name) {
        if (!ok) throw new AssertionError(name);
        System.out.println("PASS: " + name);
    }

    static void rejects(Runnable command, String name) {
        try { command.run(); } catch (IllegalArgumentException ex) {
            System.out.println("PASS: " + name + " (" + ex.getMessage() + ")");
            return;
        }
        throw new AssertionError(name);
    }

    public static void main(String[] args) {
        LightActuator light = new LightActuator("L1", "Кухня", 50, 4000);
        CurtainActuator curtain = new CurtainActuator("C1", "Гостиная", 30);
        ThermostatActuator thermo = new ThermostatActuator("T1", "Кухня", 22, 20);
        LockActuator lock = new LockActuator("K1", "Прихожая", true, 80);

        List<Actuator> all = List.of(light, curtain, thermo, lock);
        for (Actuator a : all) System.out.println(a.getInfo());

        check(all.stream().allMatch(a -> a.describe().equals(a.toString())), "Полиморфное описание");
        check(light.isCapabilitySupported("brightness") && !light.isCapabilitySupported("lock"), "Возможности");

        light.setBrightness(100);
        light.setColorTemperature(6500);
        light.setOn(false);

        curtain.setPosition(70);
        curtain.setDirection("OPEN");

        thermo.setTargetTemperature(25);
        thermo.setMode("COOL");
        thermo.reportCurrentTemperature(21);

        lock.setLocked(false);
        lock.reportBattery(15);

        check(light.getBrightness() == 100 && !light.isOn(), "Управление светом");
        check(curtain.getPosition() == 70 && curtain.getDirection().equals("OPEN"), "Управление шторами");
        check(thermo.getCurrentTemperature() == 21 && thermo.getTargetTemperature() == 25, "Термостат");
        check(!lock.isLocked() && lock.getBattery() == 15, "Замок");

        rejects(() -> light.setBrightness(101), "Яркость вне диапазона");
        rejects(() -> curtain.setPosition(-1), "Позиция вне диапазона");
        rejects(() -> thermo.setTargetTemperature(99), "Температура вне диапазона");
        rejects(() -> lock.reportBattery(-1), "Заряд вне диапазона");
        rejects(() -> light.setDesiredState("lock", "true"), "Чужая возможность");
        check(light.getBrightness() == 100 && curtain.getPosition() == 70, "Некорректная команда не меняет состояние");

        LightActuator clone = (LightActuator) light.clone();
        clone.setBrightness(20);
        check(light.getBrightness() == 100 && clone.getBrightness() == 20, "Независимая копия");
        check(light.equals(clone) && light.hashCode() == clone.hashCode(), "equals/hashCode по ID");
        check(((Searchable) light).matches("кухня"), "Поиск через интерфейс");

        check(!thermo.getState().isInSync(), "Термостат ещё не достиг цели");
        thermo.reportCurrentTemperature(25);
        thermo.setReportedState("mode", "COOL");
        check(thermo.getState().isInSync(), "Термостат: desired = reported");
        check(!light.getState().isInSync(), "Свет ожидает подтверждения");

        for (Map.Entry<String, String> entry : light.getDesired().entrySet())
            light.setReportedState(entry.getKey(), entry.getValue());
        check(light.getState().isInSync(), "Свет: синхронизация после подтверждения");

        DeviceState state = light.getState();
        state.setDesired("brightness", "1");
        check(light.getBrightness() == 100, "Защитная копия DeviceState");
        check(!state.isInSync(), "Отдельная модель состояния");

        InMemoryActuatorRepository repo = new InMemoryActuatorRepository();
        ActuatorRegistry registry = new ActuatorRegistry(repo);
        for (Actuator a : all) registry.add(a);

        check(!registry.add(clone) && repo.consistent(), "Уникальность ID и три коллекции");
        registry.print();
        check(registry.search("кухня").size() == 2, "Поиск по комнате");
        System.out.println("Сортировка: " + registry.sorted());
        check(registry.averageBattery() == 15, "Средний заряд замков");

        List<Actuator> data = registry.snapshot();
        System.out.println("Группировка по комнате: " + data.stream()
                .collect(java.util.stream.Collectors.groupingBy(Actuator::getRoom,
                        TreeMap::new, java.util.stream.Collectors.counting())));

        System.out.println("Несинхронизированные: " + data.stream()
                .filter(a -> !a.getState().isInSync()).map(Actuator::getId).sorted().toList());

        System.out.println("Поддерживают lock: " + data.stream()
                .filter(a -> a.isCapabilitySupported("lock")).map(Actuator::getId).toList());

        StreamQueries.runAll(registry.snapshot());

        check(registry.removeByRoom("Кухня") == 2 && repo.consistent(), "Удаление по условию");
        check(registry.snapshot().size() == 2, "Итоговый размер");
    }
}