package domain;

import java.util.List;
import java.util.Optional;

public interface ActuatorRepository {
    boolean add(Actuator a);
    List<Actuator> findAll();
    Optional<Actuator> findById(String id);
    int removeByRoom(String room);
}