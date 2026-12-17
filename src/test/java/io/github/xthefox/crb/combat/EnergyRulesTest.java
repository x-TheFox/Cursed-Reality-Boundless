package io.github.xthefox.crb.combat;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EnergyRulesTest {
    private static int gain(int cap, int sneak, long time) {
        return EnergyRules.gainThisTick(new EnergyRules.Context(cap, false, false, false, false,
                false, false, false, false, sneak, time));
    }

    @Test void passiveClockAndThreshold() {
        assertEquals(0, gain(300, 0, 20));
        assertEquals(2, gain(300, 0, 60));
        assertEquals(1, gain(240, 0, 120));
        assertEquals(42, gain(10000, 0, 60));
        assertEquals(100, gain(10001, 0, 60));
    }

    @Test void crouchChargeScalesWithCapAndStacksWithPassive() {
        assertEquals(1, gain(149, 5, 1));
        assertEquals(2, gain(150, 5, 1));
        assertEquals(3, gain(250, 5, 1));
        assertEquals(5, gain(500, 5, 1));
        assertEquals(8, gain(1000, 5, 1));
        assertEquals(0, gain(1000, 4, 1));
        assertEquals(13, gain(1000, 5, 60));
        assertEquals(25, EnergyRules.gainThisTick(new EnergyRules.Context(1000, false, true, false, false,
                false, true, true, true, 5, 60)));
    }

    @Test void sixEyesSettlesNetLossOnly() {
        assertEquals(300, EnergyRules.settle(300, 281, true));
        assertEquals(299, EnergyRules.settle(300, 280, true));
        assertEquals(296, EnergyRules.settle(300, 220, true));
        assertEquals(220, EnergyRules.settle(300, 220, false));
        assertEquals(310, EnergyRules.settle(300, 310, true));
    }

    @Test void restrictions() {
        for (int i = 0; i < 4; i++) {
            assertEquals(0, EnergyRules.gainThisTick(new EnergyRules.Context(300, i == 0, false,
                    i == 1, i == 2, i == 3, true, false, false, 10, 60)));
        }
    }
}
