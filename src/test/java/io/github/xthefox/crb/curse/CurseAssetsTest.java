package io.github.xthefox.crb.curse;

import com.google.gson.Gson;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class CurseAssetsTest {
    @Test void allReferencedModelsTexturesAndClipsShip() throws Exception {
        var gson = new Gson();
        try (var input = getClass().getResourceAsStream("/data/crb/curses.json")) {
            var defs = JsonParser.parseReader(new InputStreamReader(input, StandardCharsets.UTF_8)).getAsJsonObject();
            assertEquals(25, defs.size());
            for (var row : defs.entrySet()) {
                var spec = gson.fromJson(row.getValue(), Curses.Spec.class);
                assertNotNull(getClass().getResource(path(spec.model())), row.getKey());
                assertFalse(spec.textures().isEmpty());
                for (String texture : spec.textures()) assertNotNull(getClass().getResource(path(texture)), texture);
                if (spec.animation().isBlank()) continue;
                try (var file = getClass().getResourceAsStream(path(spec.animation()))) {
                    var clips = JsonParser.parseReader(new InputStreamReader(file, StandardCharsets.UTF_8))
                            .getAsJsonObject().getAsJsonObject("animations");
                    for (var clip : new String[]{spec.idle(), spec.walk(), spec.sprint()})
                        if (!clip.isBlank()) assertTrue(clips.has(clip), row.getKey() + " " + clip);
                }
            }
        }
    }

    @Test void fractionalWeightUsesTheRemainingPlacementChance() {
        var spawn = new io.github.xthefox.crb.encounter.EncounterSpawns.Rule("test", 1.5, false, 0, 7);
        assertTrue(spawn.accepts(7, true, .7499));
        assertFalse(spawn.accepts(7, true, .75));
        assertFalse(spawn.accepts(7, false, 0));
    }

    private static String path(String key) {
        assertTrue(key.startsWith("crb:"));
        return "/assets/crb/" + key.substring(4);
    }
}
