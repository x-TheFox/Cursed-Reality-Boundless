package io.github.xthefox.crb.technique;

import io.github.xthefox.crb.CRB;
import io.github.xthefox.crb.combat.Melee;
import io.github.xthefox.crb.combat.Movement;
import io.github.xthefox.crb.core.CRBRegistries;
import io.github.xthefox.crb.data.CRBAttachments;
import io.github.xthefox.crb.data.SorcererData;
import io.github.xthefox.crb.move.MoveEngine;
import io.github.xthefox.crb.move.MoveInstance;
import io.github.xthefox.crb.move.MoveLogics;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

/** Modulo functions/absorption/absorption and the eight individual move scripts. */
@EventBusSubscriber(modid = CRB.MOD_ID)
public final class Absorption {
    private static final String KEY = "absorption";
    private static final String TIMER = "absorption_timer";

    private Absorption() {}

    public static void init() {
        for (int i = 1; i <= 8; i++) {
            int slot = i;
            MoveLogics.register(CRB.id("absorption/absorption" + i), (move, elapsed) -> spend(move, slot));
        }
    }

    private static void earn(SorcererData data, int amount) {
        if (amount <= 0) return;
        if (data.counter(KEY) == 0) data.setCooldown(TIMER, 100);
        data.setCounter(KEY, Math.min(3000, data.counter(KEY) + Math.min(3000, amount)));
    }

    @SubscribeEvent
    static void afterHit(LivingDamageEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || !p.isAlive() || p.isSpectator()) return;
        var data = p.getData(CRBAttachments.SORCERER);
        if (!data.technique().equals(CRBRegistries.ABSORPTION.getId())) return;
        int damage = (int) event.getNewDamage();
        if (damage < 1) return;
        earn(data, damage);
        Melee.cue(p, Melee.sound("mob.electricity", 1, 1.35f));
    }

    public static void tick(ServerPlayer p, SorcererData d, int sneak) {
        if (!d.technique().equals(CRBRegistries.ABSORPTION.getId()) || p.isSpectator()) return;
        if (d.counter(KEY) > 0 && d.cooldown(TIMER) == 0) {
            // Each selector reads the result of the previous subtraction.
            for (int cost : new int[]{2, 3, 4, 8}) {
                int threshold = switch (cost) { case 2 -> 2; case 3 -> 200; case 4 -> 500; default -> 1000; };
                if (d.energy() >= threshold) d.addEnergy(-cost);
            }
            int charge = d.counter(KEY);
            if (charge >= 2) charge -= 2;
            if (charge >= 50) charge -= 4;
            if (charge >= 150) charge -= 8;
            d.setCounter(KEY, charge);
            d.setCooldown(TIMER, 100);
        }
        if (p.isCreative() && sneak >= 5 && !MoveEngine.isBusy(p)
                && d.cooldown("nocts") == 0 && d.cooldown("burnout") == 0) {
            earn(d, sneak <= 50 ? 1 : sneak <= 100 ? 5 : 25);
        }
        if (d.counter(KEY) > 0 && p.tickCount % 5 == 0) {
            Melee.cue(p, Movement.particle(d.counter(KEY) >= 101 ? "ds:absorption6" : "ds:absorption"));
        }
    }

    /** Add the scoreboard term once, in the same hit batch as the flat attack. */
    public static int bonus(String move, int tick, int charge) {
        return switch (move) {
            case "absorption/absorption1" -> switch (tick) {
                case 20 -> charge / 5;
                case 14 -> charge / 7;
                case 10 -> charge / 9;
                default -> 0;
            };
            case "absorption/absorption2" -> tick == 4 ? charge / 3 : 0;
            case "absorption/absorption4" -> tick == 6 ? charge / 3 : 0;
            case "absorption/absorption7" -> tick == 10 ? charge / 2 : 0;
            case "absorption/absorption8" -> tick == 10 ? charge : 0;
            default -> 0;
        };
    }

    private static void spend(MoveInstance move, int slot) {
        var data = move.caster().getData(CRBAttachments.SORCERER);
        int n = move.counter(), charge = data.counter(KEY);
        if (n < 1 || charge == 0) return;
        int used = switch (slot) {
            case 1 -> (n == 20 && charge >= 5 || n == 14 && charge >= 50 || n == 10 && charge >= 150) ? 5 : 0;
            case 2 -> n <= 5 ? 1 : 0;
            case 3 -> n <= 7 ? 1 : 0;
            case 5 -> n <= 10 ? 1 : 0;
            case 6 -> n <= 20 ? 1 : 0;
            case 7 -> n >= 5 && n <= 10 && charge >= 5 ? 5 : 0;
            case 8 -> n <= 6 ? charge : 0;
            default -> 0;
        };
        if (used > 0) {
            data.setCounter(KEY, charge - used);
            move.score(KEY, charge - used);
        }
    }
}
