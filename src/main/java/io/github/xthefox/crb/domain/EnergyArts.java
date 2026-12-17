package io.github.xthefox.crb.domain;

import io.github.xthefox.crb.CRB;
import io.github.xthefox.crb.ability.AbilityService;
import io.github.xthefox.crb.ability.Modifiers;
import io.github.xthefox.crb.data.CRBAttachments;
import io.github.xthefox.crb.data.SorcererData;
import io.github.xthefox.crb.move.MoveEngine;
import io.github.xthefox.crb.move.MoveInstance;
import io.github.xthefox.crb.progression.Traits;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.phys.Vec3;

import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/** ce_item.mcfunction, ce/simpledomain, simple_domain, ce/rctself and rct_passive. */
public final class EnergyArts {
    private record Ward(ServerLevel level, Vec3 center, long until) {}
    private static final Map<ServerPlayer, Ward> WARDS = new WeakHashMap<>();

    private EnergyArts() {}

    public static void press(ServerPlayer player, Modifiers mods) {
        var user = AbilityService.PlayerUser.of(player);
        var d = user.data();
        if (!user.canAct() || user.combat().movementLocked()) return;
        boolean heal = mods.sneak();
        int cost = heal ? 300 : 200;
        String key = heal ? "reversecursedCD" : "simpledomainCD";
        if (heal ? !d.has(Traits.RCT) || d.has(Traits.CURSE) : !d.has(Traits.SIMPLE_DOMAIN)) {
            player.displayClientMessage(Component.translatable("crb.ability.locked"), true);
            return;
        }
        if (d.energy() < cost || d.cooldown(key) > 0) {
            player.displayClientMessage(Component.literal(d.cooldown(key) > 0 ?
                    "Ready in " + (d.cooldown(key) + 19) / 20 + "s" : "Requires " + cost + " CE"), true);
            return;
        }
        d.addEnergy(-cost);
        d.setCooldown(key, heal ? 400 : 1200);
        String skill = heal ? "rctself" : "simpledomain";
        MoveEngine.start(player, CRB.id("ce/" + skill), heal ? 41 : 61, null, Set.of(skill), Map.of());
    }

    static boolean process(MoveInstance move) {
        if (!(move.caster() instanceof ServerPlayer p)) return false;
        var d = p.getData(CRBAttachments.SORCERER);
        switch (move.moveId().getPath()) {
            case "ce/simpledomain" -> {
                if (move.counter() >= 15) p.getData(CRBAttachments.COMBAT).lockMovement(6);
                if (move.counter() == 20) WARDS.put(p, new Ward(p.serverLevel(), p.position(),
                        p.level().getGameTime() + 300 + d.energy() / 10));
            }
            case "ce/rctself" -> {
                if (move.counter() == 25) d.setCooldown("rct", 50);
            }
            default -> { return false; }
        }
        return true;
    }

    public static void clear(ServerPlayer player) { WARDS.remove(player); }

    public static void tick(ServerPlayer p, SorcererData d) {
        int rct = d.cooldown("rct");
        if (d.cooldown("hakarimode") > 0) {
            d.setEnergy(d.energyCap());
            rct = 1;
        }
        boolean high = d.energy() >= 5000;
        if (rct > 0 && rct % (high ? 10 : 20) == 1 && p.getHealth() <= .9f * p.getMaxHealth() && !d.has(Traits.CURSE)) {
            int amp = (high ? 4 : 2) + (d.has(Traits.EXTRAORDINARY_OUTPUT) ? 1 : 0)
                    - (p.getData(CRBAttachments.COMBAT).stunned() ? 2 : 0);
            p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 20, amp, false, false));
            p.serverLevel().sendParticles(ParticleTypes.HEART, p.getX(), p.getEyeY(), p.getZ(), 2, .3, .3, .3, 0);
        }
        Ward w = WARDS.get(p);
        if (w == null) return;
        if (w.level != p.level() || w.until <= p.level().getGameTime() || !p.isAlive()) {
            clear(p);
            return;
        }
        if (p.tickCount % 5 == 0) {
            for (int i = 0; i < 32; i++) {
                double a = i * Math.PI / 16 + p.tickCount * .03;
                w.level.sendParticles(ParticleTypes.END_ROD, w.center.x + 10 * Math.cos(a), w.center.y + .15,
                        w.center.z + 10 * Math.sin(a), 1, 0, .1, 0, .005);
            }
        }
    }

    static boolean protectedAt(net.minecraft.world.entity.LivingEntity e) {
        for (Ward w : WARDS.values()) {
            if (w.level == e.level() && w.until > e.level().getGameTime() && e.distanceToSqr(w.center) <= 100) return true;
        }
        return false;
    }
}
