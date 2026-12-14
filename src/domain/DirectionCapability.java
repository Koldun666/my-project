package domain;

import java.util.Set;

public class DirectionCapability implements Capability {
    @Override public String key() { return "open_close"; }
    @Override public void validate(String value) {
        if (!Set.of("OPEN", "CLOSE", "STOP").contains(value))
            throw new IllegalArgumentException("Направление");
    }
}