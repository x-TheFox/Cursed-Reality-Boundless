package io.github.xthefox.crb.encounter;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import io.github.xthefox.crb.CRB;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.Supplier;

/** BP/entities/sorcerer_* and faceless_sorcerer, compiled by tools/jja/sorcerers.py. */
public final class Sorcerers {
    public record Layer(String model, List<String> textures) {}
    public record Spec(String source, String death, int grade, List<Integer> credits, boolean abnormal,
                       int hp, int maxHp, double damage, double speed, int radius, boolean mustSee,
                       float scale, float width, float height, List<Layer> layers, EncounterSpawns.Rule spawn) {}
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, CRB.MOD_ID);
    private static final Map<String, Spec> SPECS = load();
    private static final Map<String, Supplier<EntityType<Sorcerer>>> MOBS = new LinkedHashMap<>();

    private Sorcerers() {}

    private static Map<String, Spec> load() {
        try (var in = Objects.requireNonNull(Sorcerers.class.getResourceAsStream("/data/crb/sorcerers.json"))) {
            return new Gson().fromJson(new InputStreamReader(in, StandardCharsets.UTF_8),
                    new TypeToken<LinkedHashMap<String, Spec>>() {}.getType());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static EntityType<Sorcerer> type(String key) { return MOBS.get(key).get(); }

    public static void forEachType(BiConsumer<EntityType<Sorcerer>, Spec> fn) {
        SPECS.forEach((id, spec) -> fn.accept(type(id), spec));
    }

    public static void register(IEventBus bus) {
        SPECS.forEach((id, spec) -> MOBS.put(id, TYPES.register(id, () ->
                EntityType.Builder.<Sorcerer>of((type, level) -> new Sorcerer(type, level, spec), MobCategory.MONSTER)
                        .sized(spec.width(), spec.height()).build(id))));
        TYPES.register(bus);
        bus.addListener(Sorcerers::attributes);
        bus.addListener(Sorcerers::placements);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        forEachType((type, s) -> event.put(type, Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, s.maxHp()).add(Attributes.MOVEMENT_SPEED, s.speed())
                .add(Attributes.ATTACK_DAMAGE, s.damage()).add(Attributes.FOLLOW_RANGE, s.radius()).build()));
    }

    private static void placements(RegisterSpawnPlacementsEvent event) {
        forEachType((type, spec) -> EncounterSpawns.register(event, type, spec.spawn()));
    }
}
