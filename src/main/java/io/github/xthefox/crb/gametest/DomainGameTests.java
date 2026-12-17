package io.github.xthefox.crb.gametest;

import io.github.xthefox.crb.CRB;
import io.github.xthefox.crb.data.CRBAttachments;
import io.github.xthefox.crb.domain.DomainField;
import io.github.xthefox.crb.move.MoveEngine;
import io.github.xthefox.crb.progression.Traits;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(CRB.MOD_ID)
@PrefixGameTestTemplate(false)
public final class DomainGameTests {
    private DomainGameTests() {}

    @GameTest(template = "empty5", batch = "domainFlash")
    public static void briefVoidIgnoresInfinityButRespectsRestriction(GameTestHelper h) {
        var caster = h.spawnWithNoFreeWill(EntityType.HUSK, new BlockPos(2, 1, 1));
        var victim = h.spawnWithNoFreeWill(EntityType.HUSK, new BlockPos(2, 1, 2));
        var exempt = h.spawnWithNoFreeWill(EntityType.HUSK, new BlockPos(2, 1, 3));
        victim.getData(CRBAttachments.COMBAT).infinity(60);
        exempt.getData(CRBAttachments.SORCERER).addTrait(Traits.HEAVENLY_RESTRICTION);
        BlockPos sentinel = new BlockPos(1, 1, 1);
        h.setBlock(sentinel, Blocks.DIAMOND_BLOCK);
        MoveEngine.start(caster, CRB.id("limitless/limitless6b"), 41);
        h.runAfterDelay(10, () -> {
            h.assertTrue(victim.getData(CRBAttachments.COMBAT).stun() > 580, "Missed sure hit");
            h.assertTrue(!exempt.getData(CRBAttachments.COMBAT).stunned(), "Heavenly Restriction ignored");
            h.assertTrue(caster.getData(CRBAttachments.SORCERER).cooldown("domain") == 0, "Field leaked");
            h.assertBlockPresent(Blocks.DIAMOND_BLOCK, sentinel);
            h.succeed();
        });
    }

    @GameTest(template = "empty5", batch = "domainClash")
    public static void forfeitingClashRestartsWinnerAndReleasesBoth(GameTestHelper h) {
        var a = h.spawnWithNoFreeWill(EntityType.HUSK, new BlockPos(1, 1, 1));
        var b = h.spawnWithNoFreeWill(EntityType.HUSK, new BlockPos(3, 1, 3));
        var one = DomainField.open(h.getLevel(), a, "limitless/limitless6a");
        var two = DomainField.open(h.getLevel(), b, "flames/flames7");
        h.assertTrue(one.clashing() && two.clashing(), "No clash");
        h.assertTrue(!MoveEngine.isBusy(a), "Void cinematic still active");
        h.runAfterDelay(3, two::collapse);
        h.runAfterDelay(6, () -> {
            h.assertTrue(!one.clashing() && MoveEngine.isBusy(a), "Winner did not resume");
            h.assertTrue(b.getData(CRBAttachments.SORCERER).cooldown("clash") == 0, "Loser still bound");
            one.collapse();
        });
        h.runAfterDelay(10, () -> {
            h.assertTrue(!MoveEngine.isBusy(a), "Leaked scene");
            h.assertTrue(a.getData(CRBAttachments.SORCERER).cooldown("domain") == 0, "Leaked owner");
            h.succeed();
        });
    }
}
