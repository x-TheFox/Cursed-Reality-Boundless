package io.github.xthefox.crb.domain;

import io.github.xthefox.crb.combat.CombatDamage;
import io.github.xthefox.crb.combat.DamageKind;
import io.github.xthefox.crb.data.CRBAttachments;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

/** Native equivalents of the domain helpers referenced by tools/jja/domains.py. */
final class DomainEffects {
    private DomainEffects() {}

    static void hold(LivingEntity target, int ticks) {
        target.getData(CRBAttachments.COMBAT).lockMovement(ticks);
        if (target instanceof Mob mob) {
            mob.getNavigation().stop();
            mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks, 6, false, false));
        }
    }

    static void owner(DomainField field, LivingEntity caster, int active) {
        // lovetrain/idledeathgamble2 rolls on domain 265 and adds fever on 263.
        if (field.spec().family().equals("idle") && active == field.spec().release() - 263) {
            var d = caster.getData(CRBAttachments.SORCERER);
            boolean jackpot = 1 + caster.getRandom().nextInt(100) + d.counter("fever") >= 88;
            d.setCounter("fever", 0);
            if (jackpot) d.setCooldown("hakarimode", 5020);
            caster.sendSystemMessage(Component.literal(jackpot ? "Jackpot!" : "No jackpot"));
        }
    }

    static void apply(DomainField field, LivingEntity caster, LivingEntity target, int active) {
        if (EnergyArts.protectedAt(target)) return;
        DomainSpec spec = field.spec();
        int damage = 0, stun = 0;
        var sparks = ParticleTypes.ENCHANT;
        switch (spec.family()) {
            case "unlimitedvoid" -> stun = spec.brief() ? 600 : 5;
            case "ironmountain" -> {
                damage = target.isOnFire() ? 10 : 40;
                sparks = ParticleTypes.FLAME;
            }
            case "perfection" -> {
                if (spec.brief() && active != 1) return;
                damage = spec.brief() ? 50 : 0;
                stun = spec.brief() ? 20 : 6;
                sparks = ParticleTypes.SOUL;
            }
            case "deadly_sentencing" -> {
                if (target instanceof net.minecraft.world.entity.player.Player)
                    target.getData(CRBAttachments.SORCERER).setCooldown("confiscation", 6);
                return;
            }
            case "tempest" -> {
                if (caster.getRandom().nextInt(3) != 0) return;
                damage = 75;
                stun = 10;
                sparks = ParticleTypes.ELECTRIC_SPARK;
            }
            case "inverse_crossing" -> {
                if (active % 15 != 0) return;
                damage = 33;
                stun = 33;
                sparks = ParticleTypes.END_ROD;
            }
            case "shadow" -> {
                if (!spec.closed()) return;
                damage = 4;
                stun = 6;
                sparks = ParticleTypes.SQUID_INK;
            }
            case "malevolent_shrine", "incomplete_shrine" -> {
                damage = 3;
                stun = spec.closed() ? 6 : 0;
                sparks = ParticleTypes.SWEEP_ATTACK;
            }
            case "speech" -> {
                if (active != 1) return;
                stun = 120; // speech/domain_dontmove
                sparks = ParticleTypes.SONIC_BOOM;
            }
            case "yuji_domain" -> {
                if (caster.distanceToSqr(target) > 3.9 * 3.9) return;
                damage = 10;
                stun = 30;
                sparks = ParticleTypes.CRIT;
            }
            default -> { return; } // Idle Death Gamble rolls for its owner.
        }
        if (!CombatDamage.deal(caster, target, new CombatDamage.Hit(damage, DamageKind.SURE_HIT, stun, 0, 0))) return;
        if (stun > 0) hold(target, stun);
        if (spec.family().equals("ironmountain")) target.igniteForSeconds(1);
        ((ServerLevel) field.level()).sendParticles(sparks, target.getX(), target.getEyeY(), target.getZ(),
                sparks == ParticleTypes.SWEEP_ATTACK ? 1 : 4, .45, .5, .45, .08);
    }
}
