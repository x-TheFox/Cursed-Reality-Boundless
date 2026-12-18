package io.github.xthefox.crb.curse;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

/** BP longshroom_curse lethal_poison. Vanilla PoisonMobEffect cadence, including the last heart. */
final class LethalPoison extends MobEffect {
    LethalPoison() { super(MobEffectCategory.HARMFUL, 0x4e9331); }

    @Override public boolean applyEffectTick(LivingEntity target, int amplifier) {
        target.hurt(target.damageSources().magic(), 1);
        return true;
    }

    @Override public boolean shouldApplyEffectTickThisTick(int remaining, int amplifier) {
        return remaining % Math.max(1, 25 >> Math.min(5, amplifier)) == 0;
    }
}
