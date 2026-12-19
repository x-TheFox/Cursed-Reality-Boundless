package io.github.xthefox.crb.encounter;

import io.github.xthefox.crb.core.CRBConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;

import java.util.ArrayList;

/** Modulo BP/spawn_rules shared floor, light, weather, population and biome checks. */
public final class EncounterSpawns {
    private EncounterSpawns() {}

    public record Rule(String source, double weight, boolean underground, int minLight, int maxLight) {
        public boolean accepts(int light, boolean surface, double roll) {
            return (surface || underground) && minLight <= light && light <= maxLight
                    && roll * Math.ceil(weight) < weight;
        }
    }

    public static <T extends Mob> void register(RegisterSpawnPlacementsEvent event, EntityType<T> type, Rule rule) {
        event.register(type, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (mob, level, reason, pos, random) -> {
                    if (rule == null || !CRBConfig.SERVER.mobEvents.get() || level.getDifficulty() == Difficulty.PEACEFUL
                            || !Mob.checkMobSpawnRules(mob, level, reason, pos, random)) return false;
                    var biome = level.getBiome(pos);
                    if (biome.is(Biomes.MUSHROOM_FIELDS) || biome.is(Biomes.DEEP_DARK)) return false;
                    return rule.accepts(level.getMaxLocalRawBrightness(pos),
                            level.dimensionType().hasCeiling() || level.canSeeSky(pos), random.nextDouble());
                }, RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }

    public static <T extends Mob> boolean room(T candidate, Class<T> group, LevelAccessor level, MobSpawnType reason, int limit) {
        if (limit == 0 || reason != MobSpawnType.NATURAL || !(level instanceof ServerLevel server)) return true;
        // Only after the placement filter. Query loaded sections and stop at the limit.
        var nearby = new ArrayList<T>();
        server.getEntities(EntityTypeTest.forClass(group), candidate.getBoundingBox().inflate(64, 32, 64),
                Mob::isAlive, nearby, limit);
        return nearby.size() < limit;
    }
}
