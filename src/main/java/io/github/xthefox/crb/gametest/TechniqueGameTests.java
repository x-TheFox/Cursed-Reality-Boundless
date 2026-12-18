package io.github.xthefox.crb.gametest;

import io.github.xthefox.crb.CRB;
import io.github.xthefox.crb.ability.AbilityService;
import io.github.xthefox.crb.core.CRBRegistries;
import io.github.xthefox.crb.data.CRBAttachments;
import io.github.xthefox.crb.move.MoveEngine;
import io.github.xthefox.crb.net.MovePayloads;
import io.github.xthefox.crb.progression.Traits;
import io.github.xthefox.crb.technique.Absorption;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(CRB.MOD_ID)
@PrefixGameTestTemplate(false)
public final class TechniqueGameTests {
    private TechniqueGameTests() {}

    @GameTest(template = "empty5", batch = "clap")
    public static void clapSwapsTwoAndSkipsRestrictedTarget(GameTestHelper h) {
        var caster = h.spawnWithNoFreeWill(EntityType.HUSK, new BlockPos(2, 1, 1));
        caster.setYRot(0);
        var exempt = h.spawnWithNoFreeWill(EntityType.HUSK, new BlockPos(2, 1, 4));
        exempt.getData(CRBAttachments.SORCERER).addTrait(Traits.HEAVENLY_RESTRICTION);
        var other = h.spawnWithNoFreeWill(EntityType.HUSK, new BlockPos(2, 1, 3));
        var a = caster.position();
        var b = other.position();
        MoveEngine.start(caster, CRB.id("boogie_woogie/boogie1"), 3);
        h.assertTrue(caster.position().equals(b) && other.position().equals(a), "Clap missed eligible target");
        h.succeed();
    }

    @GameTest(template = "empty5", batch = "clapBlocked")
    public static void lowCeilingPreventsPartialExchange(GameTestHelper h) {
        var caster = h.spawnWithNoFreeWill(EntityType.HUSK, new BlockPos(2, 1, 1));
        var chicken = h.spawnWithNoFreeWill(EntityType.CHICKEN, new BlockPos(2, 1, 3));
        h.setBlock(new BlockPos(2, 2, 3), Blocks.STONE);
        caster.setData(CRBAttachments.MARK, java.util.Optional.of(chicken.getUUID()));
        var a = caster.position();
        var b = chicken.position();
        MoveEngine.start(caster, CRB.id("boogie_woogie/boogie1"), 3);
        h.assertTrue(caster.position().equals(a) && chicken.position().equals(b), "Unsafe swap");
        h.succeed();
    }

    @GameTest(template = "empty5", batch = "clapMark")
    public static void markedSwapLeavesTodoInPlace(GameTestHelper h) {
        var caster = h.makeMockServerPlayerInLevel();
        var origin = h.absolutePos(new BlockPos(2, 1, 1)).getCenter();
        caster.moveTo(origin.x, origin.y - .5, origin.z, 0, 0);
        caster.getData(CRBAttachments.SORCERER).setTechnique(CRBRegistries.BOOGIE_WOOGIE.getId(), 3);
        var marked = h.spawnWithNoFreeWill(EntityType.HUSK, new BlockPos(2, 1, 3));
        caster.setData(CRBAttachments.LAST_INPUT, caster.level().getGameTime() - 4);
        AbilityService.handle(caster, new MovePayloads.AbilityInput(0, AbilityService.MARK_KEY, 0));
        h.assertTrue(caster.getData(CRBAttachments.MARK).filter(marked.getUUID()::equals).isPresent(), "No mark");
        var other = h.spawnWithNoFreeWill(EntityType.HUSK, new BlockPos(2, 1, 4));
        var a = marked.position();
        var b = other.position();
        var c = caster.position();
        MoveEngine.start(caster, CRB.id("boogie_woogie/boogie2"), 3);
        h.assertTrue(caster.position().equals(c) && marked.position().equals(b) && other.position().equals(a), "Swap others");
        h.succeed();
    }

    @GameTest(template = "empty5", batch = "absorb")
    public static void damageUnlocksAndSpendsStoredPower(GameTestHelper h) {
        var player = h.makeMockServerPlayerInLevel();
        var d = player.getData(CRBAttachments.SORCERER);
        d.setTechnique(CRBRegistries.ABSORPTION.getId(), 3);
        d.setEnergyCap(1000);
        d.setEnergy(1000);
        // New mock players have 60 ticks of spawn protection. Void damage exercises the post-hit event.
        h.assertTrue(player.hurt(player.damageSources().fellOutOfWorld(), 6), "Mock player did not take damage");
        h.assertTrue(d.counter("absorption") == 6, "Expected 6 charge, got " + d.counter("absorption"));
        player.setData(CRBAttachments.LAST_INPUT, player.level().getGameTime() - 4);
        AbilityService.handle(player, new MovePayloads.AbilityInput(0, 0, 0));
        h.assertTrue(MoveEngine.isBusy(player) && d.energy() == 950, "Power Punch unavailable");
        h.runAfterDelay(17, () -> {
            h.assertTrue(d.counter("absorption") == 1, "Missed Power Punch debit");
            h.succeed();
        });
    }

    @GameTest(template = "empty5", batch = "painkiller")
    public static void painKillerReachesAnotherLivingEntity(GameTestHelper h) {
        var caster = h.spawnWithNoFreeWill(EntityType.HUSK, new BlockPos(2, 1, 1));
        caster.setYRot(0);
        caster.getData(CRBAttachments.SORCERER).setEnergy(210);
        var target = h.spawnWithNoFreeWill(EntityType.COW, new BlockPos(2, 1, 3));
        target.getData(CRBAttachments.COMBAT).stun(50);
        MoveEngine.start(caster, CRB.id("small_cts/painkiller_other"), 7);
        h.assertTrue(target.getData(CRBAttachments.SORCERER).cooldown("painkiller") == 30, "Duration");
        h.runAfterDelay(5, () -> {
            var resist = target.getEffect(net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE);
            h.assertTrue(resist != null && resist.getAmplifier() == 2, "Expected Resistance III");
            h.assertTrue(target.getData(CRBAttachments.COMBAT).stun() < 45, "Did not reduce stun");
            h.assertTrue(caster.getData(CRBAttachments.SORCERER).cooldown("painkiller") == 0, "Healed self");
            h.succeed();
        });
    }

    @GameTest(template = "empty5", batch = "drain")
    public static void absorptionThresholdsAreSequential(GameTestHelper h) {
        var p = h.makeMockServerPlayerInLevel();
        var d = p.getData(CRBAttachments.SORCERER);
        d.setTechnique(CRBRegistries.ABSORPTION.getId(), 3);
        d.setEnergyCap(1000);
        d.setEnergy(1000);
        d.setCounter("absorption", 150);
        Absorption.tick(p, d, 0);
        h.assertTrue(d.counter("absorption") == 144 && d.energy() == 991, "Incorrect drain bands");
        Absorption.tick(p, d, 0);
        h.assertTrue(d.counter("absorption") == 144, "Drained twice");
        MoveEngine.start(p, CRB.id("absorption/absorption8"), 6);
        h.assertTrue(d.counter("absorption") == 0, "Full Power Release retained charge");
        h.succeed();
    }
}
