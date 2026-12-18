package io.github.xthefox.crb.gametest;

import io.github.xthefox.crb.CRB;
import io.github.xthefox.crb.curse.Curses;
import io.github.xthefox.crb.data.CRBAttachments;
import io.github.xthefox.crb.progression.Traits;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(CRB.MOD_ID)
@PrefixGameTestTemplate(false)
public final class CurseGameTests {
    private CurseGameTests() {}

    private static boolean spawns(GameTestHelper h, ResourceKey<Biome> key, EntityType<?> type) {
        var biome = h.getLevel().registryAccess().registryOrThrow(Registries.BIOME).getOrThrow(key);
        return biome.getMobSettings().getMobs(MobCategory.MONSTER).unwrap().stream().anyMatch(s -> s.type == type);
    }

    @GameTest(template = "empty5")
    public static void rosterAndBiomeRules(GameTestHelper h) {
        int[] counts = new int[2];
        Curses.forEachType((type, spec) -> {
            counts[0]++;
            var curse = type.create(h.getLevel());
            h.assertTrue(curse != null && curse.getHealth() == spec.hp() && curse.isNoGravity() == spec.flying()
                    && curse.getAttributeValue(Attributes.ATTACK_DAMAGE) == spec.damage(), spec.source());
            h.assertTrue(curse.checkSpawnRules(h.getLevel(), net.minecraft.world.entity.MobSpawnType.NATURAL),
                    "Vanilla vetoed placement after brightness filtering");
            var spawn = spec.spawn();
            if (spawn == null) {
                h.assertFalse(spawns(h, Biomes.PLAINS, type), "Encounter leaked " + spec.source());
                return;
            }
            counts[1]++;
            var biome = type == Curses.type("sharko") ? Biomes.BEACH :
                    type == Curses.type("azureflames_curse") ? Biomes.SOUL_SAND_VALLEY : Biomes.PLAINS;
            h.assertTrue(spawns(h, biome, type), "Missing spawn " + spawn.source());
            h.assertTrue(spawn.accepts(spawn.maxLight(), true, 0)
                    && !spawn.accepts(spawn.maxLight() + 1, true, 0)
                    && spawn.accepts(spawn.minLight(), false, 0) == spawn.underground(), "Placement");
        });
        h.assertTrue(counts[0] == 25 && counts[1] == 22, "Incomplete roster");
        h.assertFalse(spawns(h, Biomes.PLAINS, Curses.type("sharko"))
                || spawns(h, Biomes.PLAINS, Curses.type("azureflames_curse")), "Wrong biome");
        h.succeed();
    }

    @GameTest(template = "empty5", batch = "curseRewards")
    public static void deathRewardAndRange(GameTestHelper h) {
        var player = h.makeMockServerPlayerInLevel();
        var profile = player.getData(CRBAttachments.SORCERER);
        profile.markStarted();
        var mob = h.spawnWithNoFreeWill(Curses.type("azureflames_curse"), new BlockPos(2, 1, 2));
        player.setPos(mob.position());
        mob.kill();
        mob.kill();
        h.assertTrue(profile.exp() == 200, "Reward did not pay exactly once");
        profile.addTrait(Traits.LONE_WOLF);
        h.spawnWithNoFreeWill(Curses.type("snail_curse"), new BlockPos(3, 1, 2)).kill();
        h.assertTrue(profile.exp() == 200, "Lone Wolf snail exclusion");
        var fly = h.spawnWithNoFreeWill(Curses.type("flyhead"), new BlockPos(2, 1, 2));
        player.setPos(fly.position().add(21, 0, 0));
        fly.kill();
        h.assertTrue(profile.exp() == 200, "XP beyond reward radius");
        h.succeed();
    }

    @GameTest(template = "empty5", batch = "curseDensity")
    public static void denseAreasStillAllowEncounters(GameTestHelper h) {
        int limit = io.github.xthefox.crb.core.CRBConfig.SERVER.localCurseLimit.get();
        var type = Curses.type("flyhead");
        var candidate = type.create(h.getLevel());
        candidate.setPos(h.absolutePos(new BlockPos(2, 1, 2)).getCenter());
        for (int i = 0; i < limit; i++) h.spawnWithNoFreeWill(type, new BlockPos(2, 1, 2));
        h.assertTrue(candidate.checkSpawnRules(h.getLevel(), net.minecraft.world.entity.MobSpawnType.NATURAL)
                == (limit == 0), "Natural density limit");
        h.assertTrue(candidate.checkSpawnRules(h.getLevel(), net.minecraft.world.entity.MobSpawnType.COMMAND),
                "Command summon blocked");
        h.succeed();
    }

    @GameTest(template = "empty5", batch = "cursePursuit", timeoutTicks = 100)
    public static void findsAndAttacksPrey(GameTestHelper h) {
        for (int x = 0; x < 5; x++) for (int z = 0; z < 5; z++)
            h.setBlock(new BlockPos(x, 0, z), net.minecraft.world.level.block.Blocks.STONE);
        var prey = h.spawnWithNoFreeWill(EntityType.COW, new BlockPos(2, 1, 4));
        var curse = h.spawn(Curses.type("mushroom_curse"), new BlockPos(2, 1, 0));
        h.succeedWhen(() -> {
            h.assertTrue(prey.getHealth() < prey.getMaxHealth() && prey.hasEffect(MobEffects.POISON),
                    "Curse failed to pursue and poison the cow");
            h.assertTrue(curse.getTarget() == prey, "Unexpected attacker");
        });
    }

    @GameTest(template = "empty5", batch = "curseHits")
    public static void poisonAndTargetFilters(GameTestHelper h) {
        var mushroom = h.spawnWithNoFreeWill(Curses.type("mushroom_curse"), new BlockPos(1, 1, 2));
        var longshroom = h.spawnWithNoFreeWill(Curses.type("longshroom_curse"), new BlockPos(3, 1, 2));
        var a = h.spawnWithNoFreeWill(EntityType.COW, new BlockPos(2, 1, 1));
        var b = h.spawnWithNoFreeWill(EntityType.COW, new BlockPos(2, 1, 3));
        h.assertTrue(!mushroom.canAttack(longshroom) && mushroom.canAttack(a), "Curse filter");
        h.assertTrue(mushroom.doHurtTarget(a) && a.getEffect(MobEffects.POISON).getDuration() == 100, "Poison");
        h.assertTrue(longshroom.doHurtTarget(b) && b.getEffect(Curses.LETHAL_POISON).getDuration() == 200, "Fatal poison");
        a.getData(CRBAttachments.SORCERER).addTrait(Traits.CURSE);
        h.assertFalse(mushroom.canAttack(a), "Curse trait ignored");
        h.succeed();
    }
}
