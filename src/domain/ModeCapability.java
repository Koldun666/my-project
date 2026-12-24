package domain;

import java.util.Set;

public class ModeCapability implements Capability {
    @Override public String key() { return "mode"; }
    @Override public void validate(String value) {
        if (!Set.of("HEAT", "COOL", "OFF").contains(value))
            throw new IllegalArgumentException("Режим");
    }
}
