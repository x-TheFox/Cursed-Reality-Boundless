package io.github.xthefox.crb.gametest;

import io.github.xthefox.crb.CRB;
import io.github.xthefox.crb.curse.Curses;
import io.github.xthefox.crb.data.CRBAttachments;
import io.github.xthefox.crb.encounter.Sorcerers;
import io.github.xthefox.crb.progression.Missions;
import io.github.xthefox.crb.progression.Traits;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biomes;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(CRB.MOD_ID)
@PrefixGameTestTemplate(false)
public final class SorcererGameTests {
    private SorcererGameTests() {}

    @GameTest(template = "empty5", batch = "sorcererTypes")
    public static void rosterAndAllegiance(GameTestHelper h) {
        var level = h.getLevel();
        var spawns = level.registryAccess().registryOrThrow(Registries.BIOME).getOrThrow(Biomes.PLAINS)
                .getMobSettings().getMobs(MobCategory.MONSTER).unwrap();
        var hero = Sorcerers.type("sorcerer_male").create(level);
        var curse = Curses.type("brute").create(level);
        var villager = EntityType.VILLAGER.create(level);
        var zombie = EntityType.ZOMBIE.create(level);
        int[] counts = new int[2];
        Sorcerers.forEachType((type, spec) -> {
            var npc = type.create(level);
            counts[0]++;
            if (spec.spawn() != null) counts[1]++;
            h.assertTrue(spawns.stream().anyMatch(row -> row.type == type) == (spec.spawn() != null), spec.source());
            h.assertTrue(npc.getHealth() == spec.hp() && npc.getMaxHealth() == spec.maxHp(), "HP " + spec.source());
            h.assertTrue(!npc.hostile(villager) && npc.hostile(hero) == spec.abnormal()
                    && npc.hostile(curse) != spec.abnormal() && npc.hostile(zombie) != spec.abnormal(), "Faction filter");
        });
        h.assertTrue(counts[0] == 7 && counts[1] == 5, "Roster");
        h.succeed();
    }

    @GameTest(template = "empty5", batch = "watcherCall")
    public static void cursePhoneAndCredit(GameTestHelper h) {
        var p = h.makeMockServerPlayerInLevel();
        var d = p.getData(CRBAttachments.SORCERER);
        d.markStarted();
        d.addTrait(Traits.CURSE);
        h.assertTrue(Missions.phone(p) == 1, "Curse phone");
        for (int tick = 0; tick < 60; tick++) {
            d.tickCooldowns();
            Missions.tick(p, d);
        }
        String tag = Missions.active(d);
        h.assertTrue(tag != null && (tag.contains("sorcerer") || tag.contains("villager")), "Watcher assignment");
        Missions.respawn(d);
        d.setCounter("killquest_5sorcerers_lowgrade", 1);
        var pos = new BlockPos(2, 1, 2);
        var first = h.spawnWithNoFreeWill(Sorcerers.type("sorcerer_male"), pos);
        p.setPos(first.position().add(25, 0, 0));
        h.assertTrue(first.hostile(p), "Ignored player with Curse trait");
        first.kill();
        h.assertTrue(d.counter("mission_credit") == 1, "Grade 3 and 4 double counted");
        h.spawnWithNoFreeWill(Curses.type("flyhead"), pos).kill();
        h.spawnWithNoFreeWill(Sorcerers.type("faceless_sorcerer"), pos).kill();
        h.assertTrue(d.counter("mission_credit") == 1, "Wrong target");
        for (int i = 0; i < 4; i++) h.spawnWithNoFreeWill(Sorcerers.type("sorcerer_female"), pos).kill();
        h.assertTrue(Missions.active(d) == null && d.exp() == 20, "Incorrect mission reward");
        d.setCounter("killquest_5sorcerers_medgrade", 1);
        h.spawnWithNoFreeWill(Sorcerers.type("sorcerer_female_grade2"), pos).kill();
        h.assertTrue(d.counter("mission_credit") == 1, "Missing grade 2 credit");
        h.succeed();
    }

    @GameTest(template = "empty5", batch = "watcherVillagers")
    public static void villagerRangeAndCombatBonuses(GameTestHelper h) {
        var p = h.makeMockServerPlayerInLevel();
        var d = p.getData(CRBAttachments.SORCERER);
        d.markStarted();
        d.addTrait(Traits.CURSE);
        d.setCounter("killquest_5villagers", 1);
        var pos = new BlockPos(2, 1, 2);
        var first = h.spawnWithNoFreeWill(EntityType.VILLAGER, pos);
        p.setPos(first.position().add(21, 0, 0));
        first.kill();
        h.assertTrue(d.counter("mission_credit") == 0, "Distant villager");
        var second = h.spawnWithNoFreeWill(EntityType.VILLAGER, pos);
        p.setPos(second.position().add(20, 0, 0));
        second.kill();
        h.assertTrue(d.counter("mission_credit") == 1 && d.exp() == 0, "Villager credit");
        d.addTrait(Traits.LONE_WOLF);
        var enemy = h.spawnWithNoFreeWill(Sorcerers.type("sorcerer_male"), pos);
        enemy.hurt(p.damageSources().playerAttack(p), 100);
        h.assertTrue(d.counter("guilty_score") == 1 && d.exp() == 9, "Separate sorcerer XP selectors");
        h.succeed();
    }
}
