package infrastructure;

import domain.Actuator;
import domain.ActuatorRepository;

import java.util.*;

public class InMemoryActuatorRepository implements ActuatorRepository {
    private final List<Actuator> list = new ArrayList<>();
    private final Set<Actuator> set = new LinkedHashSet<>();
    private final Map<String, Actuator> map = new LinkedHashMap<>();

    @Override public boolean add(Actuator a) {
        if (map.containsKey(a.getId())) return false;
        list.add(a); set.add(a); map.put(a.getId(), a);
        return true;
    }
    @Override public List<Actuator> findAll() { return List.copyOf(list); }
    @Override public Optional<Actuator> findById(String id) { return Optional.ofNullable(map.get(id)); }
    @Override public int removeByRoom(String room) {
        int count = 0;
        Iterator<Actuator> it = list.iterator();
        while (it.hasNext()) {
            Actuator a = it.next();
            if (a.getRoom().equals(room)) {
                it.remove(); set.remove(a); map.remove(a.getId()); count++;
            }
        }
        return count;
    }
    public boolean consistent() {
        return list.size() == set.size() && set.size() == map.size()
                && set.containsAll(list) && map.values().containsAll(list);
    }
}