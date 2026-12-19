package io.github.xthefox.crb.encounter;

import io.github.xthefox.crb.CRB;
import io.github.xthefox.crb.combat.Melee;
import io.github.xthefox.crb.combat.Movement;
import io.github.xthefox.crb.data.CRBAttachments;
import io.github.xthefox.crb.data.SorcererData;
import io.github.xthefox.crb.progression.Missions;
import io.github.xthefox.crb.progression.Progression;
import io.github.xthefox.crb.progression.Traits;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.Villager;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;

import java.util.Comparator;
import java.util.function.Predicate;

/** Modulo functions/hit, remove_scores and mobs/{sorcerer,villager}_death. */
@EventBusSubscriber(modid = CRB.MOD_ID)
public final class HumanRewards {
    private static final String COMBAT = "human_combat";
    private HumanRewards() {}

    private static SorcererData profile(ServerPlayer p) { return p.getData(CRBAttachments.SORCERER); }

    @SubscribeEvent
    static void afterHit(LivingDamageEvent.Post e) {
        if (e.getNewDamage() <= 0) return;
        if (e.getEntity() instanceof ServerPlayer victim) enterCombat(victim, 800);
        if (e.getSource().getEntity() instanceof ServerPlayer attacker) enterCombat(attacker, 600);
    }

    private static void enterCombat(ServerPlayer p, int ticks) {
        var d = profile(p);
        if (d.started() && d.cooldown(COMBAT) < 200) d.setCooldown(COMBAT, ticks);
    }

    private static boolean inRange(ServerPlayer p, LivingEntity mob) {
        return p.isAlive() && !p.isSpectator() && profile(p).started() && profile(p).cooldown(COMBAT) > 0
                && p.distanceToSqr(mob) <= 50 * 50;
    }

    private static void guilt(ServerPlayer p) {
        var d = profile(p);
        d.setCounter("guilty_score", d.counter("guilty_score") + 1);
    }

    static void sorcerer(ServerLevel level, Sorcerer mob) {
        for (int i = 0; i < 6; i++) Melee.cue(mob, Movement.particle("ds:blood"));
        // The three nearest-player selectors are independent and may reward the same player.
        nearest(level, mob, d -> true, true);
        nearest(level, mob, d -> d.has(Traits.LONE_WOLF), false);
        nearest(level, mob, d -> d.has(Traits.CURSE), false);
    }

    private static void nearest(ServerLevel level, Sorcerer mob, Predicate<SorcererData> selector, boolean guilty) {
        level.players().stream().filter(p -> inRange(p, mob) && selector.test(profile(p)))
                .min(Comparator.comparingDouble(p -> mob.distanceToSqr(p))).ifPresent(p -> {
                    if (guilty) guilt(p);
                    Progression.award(p, 3);
                });
    }

    @SubscribeEvent
    static void villager(LivingDropsEvent e) {
        if (!(e.getEntity() instanceof Villager mob) || !(mob.level() instanceof ServerLevel level)) return;
        Missions.onDeath(level, mob);
        for (var p : level.players()) {
            if (!inRange(p, mob)) continue;
            guilt(p);
            // Two consecutive +2 lines in villager_death.
            if (profile(p).has(Traits.CURSE)) Progression.award(p, 4);
        }
    }
}
