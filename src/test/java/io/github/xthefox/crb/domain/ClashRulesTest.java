package io.github.xthefox.crb.domain;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ClashRulesTest {
    @Test void resistanceIsBoundedAndCrouchRequiresSustainedInput() {
        assertEquals(95, ClashRules.step(100, 100, 3.99, 100, 2));
        assertEquals(96, ClashRules.step(95, 100, 0, 101, 0));
        assertEquals(96, ClashRules.step(96, 100, 0, 105, 0));
        assertEquals(97, ClashRules.step(96, 100, 0, 106, 0));
        assertEquals(100, ClashRules.step(100, 100, -20, 106, 0));
        assertEquals(0, ClashRules.step(1, 100, 1, 100, 1));
    }

    @Test void everyProjectionAndSceneShips() {
        assertEquals(17, DomainSpec.ALL.size());
        DomainSpec.ALL.forEach((key, spec) -> {
            assertTrue(spec.resistance() > 0 && spec.introTicks() >= 0 && spec.lifetime() > 0, key);
            for (String file : new String[] {spec.model(), spec.texture(), spec.file()})
                if (!file.isBlank()) assertNotNull(getClass().getResource("/assets/crb/" + file.substring(4)), file);
            if (!spec.brief()) assertNotNull(getClass().getResource("/assets/crb/move_scripts/" + spec.scene() + ".json"), key);
        });
    }
}
