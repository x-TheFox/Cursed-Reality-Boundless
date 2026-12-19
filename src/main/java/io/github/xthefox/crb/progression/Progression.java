package io.github.xthefox.crb.progression;

import io.github.xthefox.crb.CRB;
import io.github.xthefox.crb.combat.Melee;
import io.github.xthefox.crb.combat.Movement;
import io.github.xthefox.crb.core.CRBConfig;
import io.github.xthefox.crb.data.CRBAttachments;
import io.github.xthefox.crb.data.SorcererData;
import io.github.xthefox.crb.net.CRBNetwork;
import io.github.xthefox.crb.net.StatsPayload;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.Locale;

/** BP functions/add_scores, expadd, level_up and scripts/statsbook.js. */
public final class Progression {
    public static final String ENERGY_POINTS = "energystat";
    private static final String INITIALIZED = "stats_initialized";

    private Progression() {}

    public enum Stat {
        ENDURANCE, STRENGTH, AGILITY, ENERGY;

        public String key() { return name().toLowerCase(Locale.ROOT); }
        public Component label() { return Component.translatable("stats.crb." + key()); }

        public int value(SorcererData d) {
            return switch (this) {
                case ENDURANCE -> d.endurance();
                case STRENGTH -> d.strength();
                case AGILITY -> d.agility();
                case ENERGY -> d.counter(ENERGY_POINTS);
            };
        }

        public int cap(SorcererData d) {
            if (this == ENERGY) return d.has(Traits.HEAVENLY_RESTRICTION) ? 0 : Integer.MAX_VALUE;
            int base = d.has(Traits.MECHAMARU) ? 20 : this == ENDURANCE ? 100 : 50;
            return d.has(Traits.POTENTIAL_120) ? base * 6 / 5 : base;
        }

        private int energyPerPoint(SorcererData d) { return d.has(Traits.MECHAMARU) ? 60 : 20; }

        public int available(SorcererData d) {
            int room = Math.max(0, cap(d) - value(d));
            if (this == ENERGY) room = Math.min(room, (Integer.MAX_VALUE - d.energyCap()) / energyPerPoint(d));
            return Math.min(room, d.investPoints());
        }

        public boolean invest(SorcererData d, int amount) {
            if (!d.started() || amount <= 0 || amount > available(d)) return false;
            int after = value(d) + amount;
            switch (this) {
                case ENDURANCE -> d.setEndurance(after);
                case STRENGTH -> d.setStrength(after);
                case AGILITY -> d.setAgility(after);
                case ENERGY -> {
                    d.setCounter(ENERGY_POINTS, after);
                    d.setEnergyCap(d.energyCap() + amount * energyPerPoint(d));
                }
            }
            d.setInvestPoints(d.investPoints() - amount);
            return true;
        }
    }

    public static int required(int level) {
        long value = 30L + (level - 1L) * 2L;
        for (int milestone = 50; milestone <= 250; milestone += 50)
            value += Math.max(0, level - milestone);
        return (int) Math.min(Integer.MAX_VALUE, value);
    }

    public static void initialize(ServerPlayer player) {
        var d = player.getData(CRBAttachments.SORCERER);
        if (!d.started()) return;
        if (!d.has(Traits.CURSE) && d.counter("phone_initialized") == 0 && giveUtility(player, "phone"))
            d.setCounter("phone_initialized", 1);
        if (d.counter(INITIALIZED) > 0) return;
        d.setCounter(INITIALIZED, 1);
        if (d.investPoints() == 0) d.setInvestPoints(d.has(Traits.HEAVENLY_RESTRICTION) ? 32 : 2);
        giveUtility(player, "stats_book");
    }

    public static boolean giveUtility(ServerPlayer player, String key) {
        var item = BuiltInRegistries.ITEM.get(CRB.id(key));
        var inventory = player.getInventory();
        if (inventory.countItem(item) > 0) return true;
        // Keep empty hands available for melee.
        for (int i = 9; i < inventory.items.size(); i++) {
            if (inventory.getItem(i).isEmpty()) {
                inventory.setItem(i, new ItemStack(item));
                return true;
            }
        }
        return inventory.add(new ItemStack(item));
    }

    public static int open(ServerPlayer player) {
        var d = player.getData(CRBAttachments.SORCERER);
        if (!d.started()) {
            player.sendSystemMessage(Component.translatable("stats.crb.start"));
            return 0;
        }
        if (!CRBNetwork.canReceive(player, StatsPayload.TYPE)) return 0;
        CRBNetwork.syncSorcerer(player);
        PacketDistributor.sendToPlayer(player, StatsPayload.OPEN);
        return 1;
    }

    public static int invest(ServerPlayer player, Stat stat, int points) {
        var d = player.getData(CRBAttachments.SORCERER);
        if (!player.isAlive() || player.isSpectator() || !stat.invest(d, points)) {
            player.displayClientMessage(Component.translatable("stats.crb.denied"), true);
            return 0;
        }
        return points;
    }

    public static void award(ServerPlayer p, int points) {
        var d = p.getData(CRBAttachments.SORCERER);
        if (!d.started() || points <= 0 || !p.isAlive() || p.isSpectator()) return;
        int earned = (int) (points * CRBConfig.SERVER.expMultiplier.get());
        if (earned > 0) d.setExp((int) Math.min(Integer.MAX_VALUE, (long) d.exp() + earned));
    }

    // BP _scores advances at most one level per tick, even for a large first Black Flash.
    public static boolean advance(SorcererData d) {
        if (!d.started() || d.level() == Integer.MAX_VALUE || d.exp() < required(d.level())) return false;
        d.setExp(d.exp() - required(d.level()));
        boolean restricted = d.has(Traits.HEAVENLY_RESTRICTION);
        if (restricted) d.removeTrait(Traits.MECHAMARU);
        if (!restricted) d.setEnergyCap((int) Math.min(Integer.MAX_VALUE, (long) d.energyCap() + (d.has(Traits.MECHAMARU) ? 30 : 10)));
        d.setLevel(d.level() + 1);
        Grade rank = switch (d.level()) {
            case 30 -> Grade.GRADE_3;
            case 80 -> Grade.GRADE_2;
            case 150 -> Grade.GRADE_1;
            case 250 -> Grade.SPECIAL;
            case 600 -> Grade.CALAMITY;
            default -> null;
        };
        int earned = d.has(Traits.PRODIGY) ? 2 : 1;
        if (rank != null) {
            if (rank.compareTo(d.grade()) > 0) d.setGrade(rank);
            earned += rank == Grade.CALAMITY ? 25 : 10;
        }
        if (d.level() >= 600) d.addTrait(CRB.id("calamity"));
        d.setInvestPoints((int) Math.min(Integer.MAX_VALUE, (long) d.investPoints() + earned));
        return true;
    }

    public static void tick(ServerPlayer player, SorcererData d) {
        if (!player.isAlive() || player.isSpectator()) return;
        int before = d.investPoints();
        if (!advance(d)) return;
        int gain = d.investPoints() - before;
        player.displayClientMessage(Component.translatable(gain == 1 ? "stats.crb.levelup_one" : "stats.crb.levelup",
                d.level(), gain, d.grade().label()), true);
        player.level().playSound(null, player.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 1, .5f);
        Melee.cue(player, Movement.particle("ds:level_up"));
    }

    /** BP blackflash1–4 use the same reward and zone frames. */
    public static void registerMoves() {
        for (int i = 1; i <= 4; i++) {
            io.github.xthefox.crb.move.MoveLogics.register(CRB.id("blackflash" + i), (m, t) -> {
                if (m.counter() == 5 && m.caster() instanceof ServerPlayer p) blackFlash(p);
                if (m.counter() == 3 || m.counter() == 4) {
                    var d = m.caster().getData(CRBAttachments.SORCERER);
                    boolean yuji = d.has(CRB.id("yuji_fists")) && !d.technique().equals(CRB.id("shrine"));
                    m.caster().getData(CRBAttachments.COMBAT).zone(yuji ? 221 : Melee.ZONE_TICKS);
                }
            });
        }
    }

    public static void blackFlash(ServerPlayer p) {
        var d = p.getData(CRBAttachments.SORCERER);
        if (!d.started()) return;
        int xp = p.getRandom().nextIntBetweenInclusive(20, 100);
        if (!d.has(Traits.BLACK_FLASH_MASTERY) && d.counter("blackflashlearn") == 0) {
            d.setCounter("blackflashlearn", 1);
            xp += 1000;
            if (d.strength() >= 45) d.addTrait(Traits.POTENTIAL_120);
            p.sendSystemMessage(Component.translatable("jja.text.blackflash_first"));
            Melee.cue(p, Movement.particle("ds:first_blackflash1"));
            Melee.cue(p, Movement.particle("ds:first_blackflash2"));
            Melee.cue(p, Melee.sound("mob.first_blackflash", 1, 1));
        }
        award(p, xp);
    }
}
