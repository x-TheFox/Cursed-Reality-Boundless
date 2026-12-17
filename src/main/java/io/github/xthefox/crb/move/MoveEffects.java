package io.github.xthefox.crb.move;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.github.xthefox.crb.CRB;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Gameplay status effects from JJA move timelines ({@code effect @s slowness 1 2 true} during a
 * charge, levitation during aerial moves...), applied by the server on the same ticks.
 * Data: {@code data/crb/move_effects.json}, written by {@code tools/jja/timelines.py}.
 */
public final class MoveEffects implements ResourceManagerReloadListener {
    public static final MoveEffects INSTANCE = new MoveEffects();
    private static final ResourceLocation FILE = CRB.id("move_effects.json");

    /** {@code clear}: Bedrock's 0-second effect removes it ({@code effect @s levitation 0 20}); a null effect clears all. */
    record Effect(int lo, int hi, Holder<MobEffect> effect, int ticks, int amplifier, boolean clear, String audience,
                  List<String> cond, List<String> audienceCond) {}

    private Map<ResourceLocation, List<Effect>> effects = Map.of();

    private MoveEffects() {}

    @Override
    public void onResourceManagerReload(ResourceManager rm) {
        Map<ResourceLocation, List<Effect>> loaded = new HashMap<>();
        rm.getResource(FILE).ifPresent(r -> {
            try (var reader = new InputStreamReader(r.open(), StandardCharsets.UTF_8)) {
                for (var e : JsonParser.parseReader(reader).getAsJsonObject().entrySet()) {
                    List<Effect> list = new ArrayList<>();
                    for (JsonElement el : e.getValue().getAsJsonArray()) {
                        JsonObject o = el.getAsJsonObject();
                        String id = o.get("effect").getAsString();
                        boolean clear = o.has("clear") && o.get("clear").getAsBoolean();
                        var holder = id.equals("*") ? java.util.Optional.<Holder.Reference<MobEffect>>empty()
                                : BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.withDefaultNamespace(id));
                        if (holder.isEmpty() && !id.equals("*")) continue;
                        list.add(new Effect(o.get("lo").getAsInt(), o.get("hi").getAsInt(), holder.map(x -> (Holder<MobEffect>) x).orElse(null),
                                Math.max(1, (o.has("seconds") ? o.get("seconds").getAsInt() : 1) * 20),
                                o.has("amplifier") ? o.get("amplifier").getAsInt() : 0, clear,
                                o.has("audience") ? o.get("audience").getAsString() : "self",
                                strings(o.getAsJsonArray("cond")), strings(o.getAsJsonArray("audience_cond"))));
                    }
                    if (!list.isEmpty()) loaded.put(ResourceLocation.parse(e.getKey()), List.copyOf(list));
                }
            } catch (Exception ex) {
                CRB.LOG.error("Failed to read {}", FILE, ex);
            }
        });
        effects = Map.copyOf(loaded);
    }

    private static List<String> strings(JsonArray a) {
        if (a == null) return List.of();
        List<String> out = new ArrayList<>();
        a.forEach(x -> out.add(x.getAsString()));
        return out;
    }

    void apply(MoveInstance m) {
        List<Effect> list = effects.get(m.moveId());
        if (list == null) return;
        LivingEntity caster = m.caster();
        int v = m.counter();
        for (Effect e : list) {
            if (v < e.lo() || v > e.hi()) continue;
            if (!CueConditions.test(e.cond(), m.condTags(), m.condScores())) continue;
            for (LivingEntity target : audience(m, e)) {
                if (!e.audienceCond().isEmpty() && !CueConditions.test(e.audienceCond(), JjaTags.of(target), Map.of())) continue;
                if (e.clear()) {
                    if (e.effect() == null) target.removeAllEffects();
                    else target.removeEffect(e.effect());
                    continue;
                }
                target.addEffect(new MobEffectInstance(e.effect(), e.ticks(), e.amplifier(), false, false, true), caster);
            }
        }
    }

    /** Only confirmed participants can receive scene effects. Gameplay areas remain server queries. */
    private static List<? extends LivingEntity> audience(MoveInstance move, Effect effect) {
        var caster = move.caster();
        String audience = effect.audience();
        if (audience.equals("self")) return List.of(caster);
        boolean world = audience.equals("all");
        if (!world && !audience.startsWith("radius:")) return List.of();
        double radius = world ? Double.POSITIVE_INFINITY : Double.parseDouble(audience.substring(7));
        boolean personal = world || MobEffects.BLINDNESS.equals(effect.effect())
                || MobEffects.DARKNESS.equals(effect.effect()) || MobEffects.INVISIBILITY.equals(effect.effect())
                || (effect.effect() == null && !move.moveId().getPath().startsWith("small_cts/painkiller"));
        if (personal) {
            List<LivingEntity> result = new ArrayList<>();
            if (caster instanceof Player) result.add(caster);
            for (var id : move.viewers) {
                var player = caster.level().getPlayerByUUID(id);
                if (player != null && !player.isSpectator() && player.distanceToSqr(caster) <= radius * radius) {
                    result.add(player);
                }
            }
            return result;
        }
        return caster.level().getEntitiesOfClass(Player.class, caster.getBoundingBox().inflate(radius),
                p -> !p.isSpectator() && p.distanceToSqr(caster) <= radius * radius);
    }
}
