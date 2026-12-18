package io.github.xthefox.crb.technique;

import io.github.xthefox.crb.CRB;
import io.github.xthefox.crb.combat.Melee;
import io.github.xthefox.crb.combat.Movement;
import io.github.xthefox.crb.data.CRBAttachments;
import io.github.xthefox.crb.move.MoveEngine;
import io.github.xthefox.crb.move.MoveLogics;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

/** small_cts/painkiller_self, painkiller_other and the shared painkiller tick function. */
public final class PainKiller {
    private static final String KEY = "painkiller";

    private PainKiller() {}

    public static void init() {
        MoveLogics.register(CRB.id("small_cts/painkiller_self"), (move, t) -> {
            if (move.counter() == 7) apply(move.caster(), move.caster());
        });
        MoveLogics.register(CRB.id("small_cts/painkiller_other"), (move, t) -> {
            if (move.counter() != 7) return;
            var caster = move.caster();
            var at = caster.getEyePosition().add(caster.getLookAngle().scale(3.08));
            for (var target : caster.level().getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(3))) {
                if (target != caster && target.isAlive() && !target.isSpectator() && target.distanceToSqr(at) <= 9)
                    apply(caster, target);
            }
        });
    }

    private static void apply(LivingEntity caster, LivingEntity target) {
        var data = target.getData(CRBAttachments.SORCERER);
        int energy = caster.getData(CRBAttachments.SORCERER).energy();
        data.setCooldown(KEY, (data.cooldown(KEY) + energy) / 7);
    }

    public static void tick(LivingEntity target) {
        if (!target.hasData(CRBAttachments.SORCERER)) return;
        var data = target.getData(CRBAttachments.SORCERER);
        int left = data.cooldown(KEY);
        if (left <= 0) return;
        // Players already advance cooldowns in PlayerTickEvent.Post.
        if (!(target instanceof Player)) data.setCooldown(KEY, left - 1);
        target.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 20, 2, false, false));
        if (target.hasData(CRBAttachments.COMBAT) && !MoveEngine.isBusy(target))
            target.getData(CRBAttachments.COMBAT).easeStun();
        if (target.tickCount % 5 == 0) Melee.cue(target, Movement.particle("ds:painkiller"));
    }
}
