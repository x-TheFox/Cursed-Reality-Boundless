package io.github.xthefox.crb.progression;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import static org.junit.jupiter.api.Assertions.*;

class HuntTableTest {
    private JsonObject resource(String path) throws Exception {
        try (var input = getClass().getResourceAsStream(path)) {
            return JsonParser.parseReader(new InputStreamReader(input, StandardCharsets.UTF_8)).getAsJsonObject();
        }
    }

    @Test void everyOfferedHuntHasTargetsAndLocalizedInstructions() throws Exception {
        var table = resource("/data/crb/missions.json");
        var strings = resource("/assets/crb/lang/en_us.json");
        var definitions = table.getAsJsonObject("hunts");
        var offered = new HashSet<String>();
        int[] counts = {4, 6, 6, 5, 6};
        for (int grade = 1; grade <= 5; grade++) {
            var pool = table.getAsJsonObject("rolls").getAsJsonArray(Integer.toString(grade));
            assertEquals(counts[grade - 1], pool.size());
            pool.forEach(t -> offered.add(t.getAsString()));
        }
        assertEquals(definitions.keySet(), offered);
        assertEquals(9, offered.size());
        var grades = new HashSet<String>();
        resource("/data/crb/curses.json").entrySet().forEach(e -> {
            if (e.getValue().getAsJsonObject().has("spawn"))
                grades.add(e.getValue().getAsJsonObject().get("credit").getAsString());
        });
        for (String tag : offered) {
            String key = tag.substring("killquest_".length()).replace("1curse_", "1curses_");
            assertTrue(strings.has("jja.text." + key + ".show_mission"), key);
            var hunt = definitions.getAsJsonObject(tag);
            assertTrue(hunt.get("target").getAsInt() > 0);
            assertTrue(hunt.get("xp").getAsInt() > 0);
            assertTrue(hunt.getAsJsonObject("ranges").keySet().stream().anyMatch(grades::contains), tag);
        }
    }
}
