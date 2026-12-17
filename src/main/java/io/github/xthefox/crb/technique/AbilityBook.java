package io.github.xthefox.crb.technique;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.github.xthefox.crb.CRB;
import io.github.xthefox.crb.ability.Ability;
import io.github.xthefox.crb.ability.Tri;
import io.github.xthefox.crb.ability.Variant;
import io.github.xthefox.crb.core.CRBRegistries;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** The immutable 1.82 input table is shared by client previews and server validation. */
public final class AbilityBook {
    private static final Map<String, Chapter> BOOK = read();

    private AbilityBook() {}

    public record Chapter(List<Ability> keys, Ability domain) {
        public Chapter { keys = List.copyOf(keys); }

        public Ability item(String id) {
            if (domain != null && domain.id().equals(id)) return domain;
            return keys.stream().filter(a -> a.id().equals(id)).findFirst().orElseThrow();
        }
    }

    public static Map<String, Chapter> chapters() {
        return BOOK;
    }

    static void install() {
        BOOK.forEach((id, chapter) -> {
            var key = CRB.id(id);
            if (!CRBRegistries.TECHNIQUES.containsKey(key)) throw new IllegalStateException("Unknown technique " + key);
            var technique = CRBRegistries.technique(key);
            for (var ability : chapter.keys()) {
                if (ability.unlockForm() > technique.maxForms()) throw new IllegalStateException("Locked forever " + ability.id());
            }
            if (chapter.domain() != null && chapter.domain().unlockForm() > technique.maxForms()) {
                throw new IllegalStateException("Domain locked forever " + id);
            }
            technique.define(chapter.keys(), chapter.domain());
        });
    }

    private static Map<String, Chapter> read() {
        Map<String, Chapter> book = new LinkedHashMap<>();
        try (var input = Objects.requireNonNull(AbilityBook.class.getResourceAsStream("/data/crb/ability_book.json"),
                "Missing ability book. Run tools/jja/abilities.py before packaging.")) {
            var root = JsonParser.parseReader(new InputStreamReader(input, StandardCharsets.UTF_8)).getAsJsonObject();
            root.entrySet().forEach(entry -> {
                List<Ability> keys = new ArrayList<>();
                Ability domain = null;
                for (var group : entry.getValue().getAsJsonArray()) {
                    var g = group.getAsJsonObject();
                    List<Variant> variants = new ArrayList<>();
                    for (var row : g.getAsJsonArray("variants")) variants.add(parse(row.getAsJsonObject()));
                    String id = g.get("item").getAsString();
                    var icon = CRB.id("textures/" + g.get("icon").getAsString() + ".png");
                    var ability = new Ability(id, variants.getFirst().nameKey(), g.get("unlock").getAsInt(), variants, icon);
                    if (g.get("domain").getAsBoolean()) {
                        if (domain != null) throw new IllegalArgumentException("Duplicate domain for " + entry.getKey());
                        domain = ability;
                    } else keys.add(ability);
                }
                book.put(entry.getKey(), new Chapter(keys, domain));
            });
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return Collections.unmodifiableMap(book);
    }

    private static Variant parse(JsonObject row) {
        String move = row.get("move").getAsString();
        String input = row.get("input").getAsString();
        var gates = new ArrayList<String>();
        for (var test : row.getAsJsonArray("gates")) {
            String gate = test.getAsString();
            gates.add(gate.equals("sixeyes") ? "crb:six_eyes" : gate);
        }
        return Variant.builder(row.get("form").getAsString(), move)
                .name("ability.crb.pack." + move.replace('/', '.'))
                .sneak(signal(input, 0)).airborne(signal(input, 1)).lookDown(signal(input, 2))
                .lookUp(signal(input, 3)).sprint(signal(input, 4)).back(signal(input, 5)).jumpHeld(signal(input, 6))
                .duration(row.get("duration").getAsInt()).energy(row.get("cost").getAsInt())
                .energyRequired(row.get("threshold").getAsInt())
                .cooldown(row.get("cooldown").getAsString(), row.get("ticks").getAsInt())
                .requires(gates.toArray(String[]::new)).build();
    }

    private static Tri signal(String input, int index) {
        return switch (input.charAt(index)) {
            case '-' -> Tri.ANY;
            case '1' -> Tri.YES;
            case '0' -> Tri.NO;
            default -> throw new IllegalArgumentException("Invalid input " + input);
        };
    }
}
