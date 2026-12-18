package io.github.xthefox.crb.progression;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ProgressionTest {
    @Test void requiredMatchesIteratedScoreboardToLevel1000() {
        int needed = 30;
        for (int level = 1; level <= 1000; level++) {
            assertEquals(needed, Progression.required(level), "level " + level);
            needed += 2;
            if (level >= 50) needed++;
            if (level >= 100) needed++;
            if (level >= 150) needed++;
            if (level >= 200) needed++;
            if (level >= 250) needed++;
        }
        assertEquals(Integer.MAX_VALUE, Progression.required(Integer.MAX_VALUE));
    }
}
