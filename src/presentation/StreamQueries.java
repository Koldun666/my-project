package presentation;

import domain.*;

import java.util.*;
import java.util.stream.*;

public class StreamQueries {

    public static void runAll(List<Actuator> devices) {
        System.out.println("\n=== ЛР5 ч.2: Stream API ===");

        query1_DevicesPerRoom(devices);
        query2_AverageBrightness(devices);
        query3_UnsyncedDevices(devices);
        query4_LockCapable(devices);
        query5_AverageLockBattery(devices);
        query6_UniqueRooms(devices);
        query7_AllCapabilities(devices);
        query8_TotalLockBattery(devices);
        query9_PartitionBySync(devices);
        query10_AllSyncedInRoom(devices, "Кухня");
    }

    private static void query1_DevicesPerRoom(List<Actuator> devices) {
        System.out.println("\n1) Устройств по комнатам (топ комнат):");
        Map<String, Long> counts = devices.stream()
                .collect(Collectors.groupingBy(Actuator::getRoom, Collectors.counting()));
        counts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .forEach(e -> System.out.println("   " + e.getKey() + ": " + e.getValue()));
    }

    private static void query2_AverageBrightness(List<Actuator> devices) {
        OptionalDouble avg = devices.stream()
                .filter(a -> a.isCapabilitySupported("brightness"))
                .mapToInt(a -> Integer.parseInt(a.getDesired().get("brightness")))
                .average();
        System.out.println("\n2) Средняя яркость ламп: "
                + avg.stream().mapToObj(v -> String.format("%.1f%%", v)).findFirst().orElse("нет ламп"));
    }

    private static void query3_UnsyncedDevices(List<Actuator> devices) {
        System.out.println("\n3) Несинхронизированные устройства:");
        devices.stream()
                .filter(a -> !a.getState().isInSync())
                .sorted(Comparator.comparing(Actuator::getId))
                .forEach(a -> System.out.println("   " + a.getId() + " — " + a.getRoom()));
    }

    private static void query4_LockCapable(List<Actuator> devices) {
        System.out.println("\n4) Устройства с поддержкой 'lock':");
        devices.stream()
                .filter(a -> a.isCapabilitySupported("lock"))
                .map(Actuator::getId)
                .sorted()
                .forEach(id -> System.out.println("   " + id));
    }

    private static void query5_AverageLockBattery(List<Actuator> devices) {
        OptionalDouble avg = devices.stream()
                .filter(a -> a instanceof BatteryReporter)
                .mapToInt(a -> ((BatteryReporter) a).getBattery())
                .average();
        System.out.println("\n5) Средний заряд замков: "
                + avg.stream().mapToObj(v -> String.format("%.1f%%", v)).findFirst().orElse("нет замков"));
    }

    private static void query6_UniqueRooms(List<Actuator> devices) {
        System.out.println("\n6) Уникальные комнаты (по алфавиту):");
        devices.stream()
                .map(Actuator::getRoom)
                .distinct()
                .sorted()
                .forEach(r -> System.out.println("   " + r));
    }

    private static void query7_AllCapabilities(List<Actuator> devices) {
        System.out.println("\n7) Все используемые возможности (flatMap):");
        devices.stream()
                .flatMap(a -> a.getDesired().keySet().stream())
                .distinct()
                .sorted()
                .forEach(c -> System.out.println("   " + c));
    }

    private static void query8_TotalLockBattery(List<Actuator> devices) {
        int total = devices.stream()
                .filter(a -> a instanceof BatteryReporter)
                .mapToInt(a -> ((BatteryReporter) a).getBattery())
                .sum();
        System.out.println("\n8) Суммарный заряд замков: " + total + "%");
    }

    private static void query9_PartitionBySync(List<Actuator> devices) {
        Map<Boolean, List<Actuator>> parts = devices.stream()
                .collect(Collectors.partitioningBy(a -> a.getState().isInSync()));
        System.out.println("\n9) Синхронизированные: " + parts.get(true).size()
                + ", несинхронизированные: " + parts.get(false).size());
    }

    private static void query10_AllSyncedInRoom(List<Actuator> devices, String room) {
        boolean all = devices.stream()
                .filter(a -> a.getRoom().equals(room))
                .allMatch(a -> a.getState().isInSync());
        System.out.println("\n10) Все ли устройства в комнате '" + room + "' синхронизированы: " + all);
    }
}