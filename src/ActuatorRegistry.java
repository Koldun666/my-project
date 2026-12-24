import java.util.*;

final class ActuatorRegistry implements Iterable<Actuator> {
    private final List<Actuator> list = new ArrayList<>();
    private final Set<Actuator> set = new LinkedHashSet<>();
    private final Map<String, Actuator> map = new LinkedHashMap<>();
    public boolean add(Actuator a) {
        if (map.containsKey(a.getId())) return false;
        list.add(a); set.add(a); map.put(a.getId(), a); return true;
    }
    public List<Actuator> search(String query) {
        List<Actuator> result = new ArrayList<>();
        for (Actuator a : list) if (a.matches(query)) result.add(a);
        return result;
    }
    public List<Actuator> sorted() {
        List<Actuator> result = new ArrayList<>(list);
        result.sort(Comparator.comparing(Actuator::getRoom).thenComparing(Actuator::getId));
        return result;
    }
    public double averageBattery() {
        int sum = 0, n = 0;
        for (Actuator a : list) if (a instanceof LockActuator) {
            sum += ((LockActuator)a).getBattery(); n++;
        }
        return n == 0 ? 0 : (double)sum/n;
    }
    public int removeByRoom(String room) {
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
    public void print() {
        System.out.println("List: " + list);
        System.out.println("Set: " + set);
        System.out.println("Map: " + map);
    }
    public boolean consistent() {
        return list.size() == set.size() && set.size() == map.size()
                && set.containsAll(list) && map.values().containsAll(list);
    }
    public Iterator<Actuator> iterator() {
        return Collections.unmodifiableList(list).iterator();
    }
    public List<Actuator> snapshot() { return List.copyOf(list); }
}
