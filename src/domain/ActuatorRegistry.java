package domain;

import java.util.*;
import java.util.stream.Collectors;

public final class ActuatorRegistry implements Iterable<Actuator> {
    private final ActuatorRepository repository;

    public ActuatorRegistry(ActuatorRepository repository) {
        this.repository = Objects.requireNonNull(repository);
    }

    public boolean add(Actuator a) { return repository.add(a); }

    public List<Actuator> search(String query) {
        List<Actuator> result = new ArrayList<>();
        for (Actuator a : repository.findAll())
            if (a.matches(query)) result.add(a);
        return result;
    }

    public List<Actuator> sorted() {
        return repository.findAll().stream()
                .sorted(Comparator.comparing(Actuator::getRoom).thenComparing(Actuator::getId))
                .collect(Collectors.toList());
    }

    public double averageBattery() {
        return repository.findAll().stream()
                .filter(a -> a instanceof BatteryReporter)
                .mapToInt(a -> ((BatteryReporter) a).getBattery())
                .average().orElse(0);
    }

    public int removeByRoom(String room) { return repository.removeByRoom(room); }
    public List<Actuator> snapshot() { return repository.findAll(); }

    @Override public Iterator<Actuator> iterator() {
        return Collections.unmodifiableList(repository.findAll()).iterator();
    }

    public void print() {
        List<Actuator> all = repository.findAll();
        System.out.println("List: " + all);
        System.out.println("Set: " + new LinkedHashSet<>(all));
        Map<String, Actuator> m = new LinkedHashMap<>();
        for (Actuator a : all) m.put(a.getId(), a);
        System.out.println("Map: " + m);
    }
}