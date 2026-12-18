package io.github.xthefox.crb.gametest;

import io.github.xthefox.crb.CRB;
import io.github.xthefox.crb.combat.CombatDamage;
import io.github.xthefox.crb.combat.DamageKind;
import io.github.xthefox.crb.data.CRBAttachments;
import io.github.xthefox.crb.move.MoveEngine;
import io.github.xthefox.crb.technique.shadows.Familiar;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;

@GameTestHolder(CRB.MOD_ID)
@PrefixGameTestTemplate(false)
public final class ShadowGameTests {
    private ShadowGameTests() {}

    private static LivingEntity caster(GameTestHelper h) {
        var caster = h.spawnWithNoFreeWill(EntityType.HUSK, new BlockPos(2, 1, 1));
        caster.setYRot(0);
        return caster;
    }

    private static List<Familiar> owned(LivingEntity caster) {
        return caster.level().getEntitiesOfClass(Familiar.class, caster.getBoundingBox().inflate(20), f -> f.ownedBy(caster));
    }

    @GameTest(template = "empty5", batch = "dogs")
    public static void dogsRespectSummonFrameAndOwner(GameTestHelper h) {
        var caster = caster(h);
        var target = h.spawnWithNoFreeWill(EntityType.HUSK, new BlockPos(2, 1, 3));
        MoveEngine.start(caster, CRB.id("shikigami/shikigami3"), 40);
        h.runAfterDelay(12, () -> h.assertTrue(owned(caster).isEmpty(), "Dogs appeared during the windup"));
        h.runAfterDelay(25, () -> {
            var pair = owned(caster);
            h.assertTrue(pair.size() == 2 && pair.getFirst().getType() != pair.getLast().getType(), "Expected both dogs");
            var dog = pair.getFirst();
            h.assertTrue(!CombatDamage.deal(caster, dog, CombatDamage.Hit.of(4, DamageKind.BLUNT)), "Owner hurt dog");
            h.assertTrue(!dog.hurt(caster.damageSources().mobAttack(caster), 4), "Vanilla hit hurt dog");
            h.assertTrue(!dog.doHurtTarget(caster) && !dog.doHurtTarget(pair.getLast()), "Friendly fire");
        });
        h.runAfterDelay(50, () -> {
            h.assertTrue(target.getHealth() < target.getMaxHealth(), "Dogs did not pursue a monster");
            caster.discard();
        });
        h.runAfterDelay(54, () -> {
            h.assertTrue(owned(caster).isEmpty(), "Orphaned dogs");
            h.succeed();
        });
    }

    @GameTest(template = "empty5", batch = "deer")
    public static void deerRecastAndTechniqueChange(GameTestHelper h) {
        var caster = h.spawnWithNoFreeWill(EntityType.COW, new BlockPos(2, 1, 1));
        caster.setYRot(0);
        var move = CRB.id("shikigami/shikigami8");
        MoveEngine.start(caster, move, 19);
        h.runAfterDelay(5, () -> {
            h.assertTrue(caster.hasEffect(MobEffects.REGENERATION), "Owner outside healing band");
            var old = owned(caster).getFirst();
            MoveEngine.start(caster, move, 19);
            h.assertTrue(old.isRemoved() && owned(caster).size() == 1, "Recast did not replace the deer");
            caster.getData(CRBAttachments.SORCERER).setTechnique(CRB.id("limitless"), 1);
        });
        h.runAfterDelay(9, () -> {
            h.assertTrue(owned(caster).isEmpty(), "Changed technique retained summon");
            h.succeed();
        });
    }

    @GameTest(template = "empty5", batch = "nue")
    public static void sweepStrikesOnce(GameTestHelper h) {
        var caster = caster(h);
        var victim = h.spawnWithNoFreeWill(EntityType.HUSK, new BlockPos(2, 1, 3));
        MoveEngine.start(caster, CRB.id("shikigami/shikigami4"), 14);
        h.runAfterDelay(8, () -> {
            h.assertTrue(victim.getHealth() == victim.getMaxHealth() - 8, "Nue did not hit exactly once");
            h.assertTrue(victim.getData(CRBAttachments.COMBAT).stunned(), "Nue missed stun");
            h.assertTrue(caster.getHealth() == caster.getMaxHealth(), "Nue hit owner");
            caster.discard();
            h.succeed();
        });
    }
}
