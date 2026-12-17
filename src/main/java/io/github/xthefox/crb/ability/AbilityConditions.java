package io.github.xthefox.crb.ability;

import io.github.xthefox.crb.data.SorcererData;
import io.github.xthefox.crb.progression.Traits;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Validated profile selectors shared by key previews and authoritative selection. */
public final class AbilityConditions {
    private static final Map<String, Range> RANGES = new ConcurrentHashMap<>();

    private AbilityConditions() {}

    public static boolean test(String gate, SorcererData data, Player player) {
        if (gate.startsWith("!")) return !test(gate.substring(1), data, player);
        int split = gate.indexOf('=');
        if (split > 0) {
            var range = RANGES.computeIfAbsent(gate, Range::parse);
            int value = switch (range.key()) {
                case "strength" -> data.strength();
                case "agility" -> data.agility();
                case "endurance" -> data.endurance();
                case "finger" -> data.fingers();
                case "health_percent" -> player == null ? 100 :
                        (int) Math.ceil(100f * player.getHealth() / Math.max(1, player.getMaxHealth()));
                case "body_transformation" -> data.has(Traits.HEIAN_ERA) ? 1 : data.counter(range.key());
                case "blackflashlearn" -> data.has(Traits.BLACK_FLASH_MASTERY) ? 1 : data.counter(range.key());
                case "painkiller" -> data.cooldown("painkiller");
                default -> data.counter(range.key());
            };
            return value >= range.low() && value <= range.high();
        }
        return switch (gate) {
            case "domainactive" -> data.cooldown("domain") > 0;
            case "domainamplification" -> data.cooldown("amplification") > 0;
            case "cannot" -> data.cooldown("near_domain") > 0;
            case "cantdomain" -> data.cooldown("domain") > 0 || data.cooldown("burnout") > 0;
            case "nocts" -> data.cooldown("nocts") > 0 || data.cooldown("burnout") > 0;
            case "fugaready" -> data.counter("fuga") >= 500;
            case "calamity" -> data.level() >= 600 || trait(gate, data);
            case "instant_body", "mythicalbeastamber", "burnt_leg" -> data.cooldown(gate) > 0;
            default -> trait(gate, data);
        };
    }

    private static boolean trait(String key, SorcererData data) {
        var id = ResourceLocation.tryParse(key.contains(":") ? key : "crb:" + key);
        return id != null && data.has(id);
    }

    private record Range(String key, int low, int high) {
        private static Range parse(String gate) {
            int split = gate.indexOf('=');
            String value = gate.substring(split + 1);
            int bound = value.indexOf("..");
            int min = bound == 0 ? Integer.MIN_VALUE : Integer.parseInt(bound < 0 ? value : value.substring(0, bound));
            int max = bound < 0 ? min : bound + 2 == value.length() ? Integer.MAX_VALUE
                    : Integer.parseInt(value.substring(bound + 2));
            return new Range(gate.substring(0, split), min, max);
        }
    }
}
