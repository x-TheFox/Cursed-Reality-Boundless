package io.github.xthefox.crb.curse;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import io.github.xthefox.crb.CRB;
import io.github.xthefox.crb.core.CRBConfig;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.*;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.Supplier;

/** Compiled from BP/entities/curses and BP/spawn_rules by tools/jja/curses.py. */
public final class Curses {
    public record Spawn(String source, double weight, boolean underground, int minLight, int maxLight) {
        public boolean accepts(int light, boolean surface, double roll) {
            return (surface || underground) && minLight <= light && light <= maxLight
                    && roll * Math.ceil(weight) < weight;
        }
    }
    public record Particle(String name, double y) {}
    public record Spec(String source, int hp, double speed, int damage, int follow, int radius,
                       boolean mustSee, double multiplier, int grade, int credit, String effect, int effectTicks,
                       boolean flying, float scale, float width, float height, String model, List<String> textures,
                       String animation, String idle, String walk, String sprint, int minXp, int maxXp,
                       int xpRange, boolean excludesLoneWolf, String deathSound, float pitch,
                       List<Particle> particles, Spawn spawn) {}

    private static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, CRB.MOD_ID);
    public static final Holder<MobEffect> LETHAL_POISON = EFFECTS.register("lethal_poison", LethalPoison::new);
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, CRB.MOD_ID);
    private static final Map<String, Spec> SPECS = load();
    private static final Map<String, Supplier<EntityType<Curse>>> MOBS = new LinkedHashMap<>();

    private Curses() {}

    private static Map<String, Spec> load() {
        try (var in = Objects.requireNonNull(Curses.class.getResourceAsStream("/data/crb/curses.json"))) {
            return new Gson().fromJson(new InputStreamReader(in, StandardCharsets.UTF_8),
                    new TypeToken<LinkedHashMap<String, Spec>>() {}.getType());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static EntityType<Curse> type(String key) { return MOBS.get(key).get(); }

    public static void forEachType(BiConsumer<EntityType<Curse>, Spec> fn) {
        SPECS.forEach((id, spec) -> fn.accept(type(id), spec));
    }

    public static void register(IEventBus bus) {
        SPECS.forEach((id, spec) -> MOBS.put(id, TYPES.register(id, () ->
                EntityType.Builder.<Curse>of((type, level) -> new Curse(type, level, spec), MobCategory.MONSTER)
                        .sized(spec.width(), spec.height()).build(id))));
        TYPES.register(bus);
        EFFECTS.register(bus);
        bus.addListener(Curses::attributes);
        bus.addListener(Curses::placements);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        forEachType((type, spec) -> {
            var builder = Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, spec.hp())
                    .add(Attributes.ATTACK_DAMAGE, spec.damage()).add(Attributes.MOVEMENT_SPEED, spec.speed())
                    .add(Attributes.FOLLOW_RANGE, Math.min(spec.radius(), spec.follow()));
            if (spec.flying()) builder.add(Attributes.FLYING_SPEED, spec.speed());
            event.put(type, builder.build());
        });
    }

    private static void placements(RegisterSpawnPlacementsEvent event) {
        forEachType((type, spec) -> event.register(type, SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (mob, level, reason, pos, random) -> {
                    var rule = spec.spawn();
                    if (rule == null || !CRBConfig.SERVER.mobEvents.get()
                            || !Monster.checkAnyLightMonsterSpawnRules(mob, level, reason, pos, random)) return false;
                    var biome = level.getBiome(pos);
                    if (biome.is(Biomes.MUSHROOM_FIELDS) || biome.is(Biomes.DEEP_DARK)) return false;
                    return rule.accepts(level.getMaxLocalRawBrightness(pos),
                            level.dimensionType().hasCeiling() || level.canSeeSky(pos), random.nextDouble());
                }, RegisterSpawnPlacementsEvent.Operation.REPLACE));
    }
}
