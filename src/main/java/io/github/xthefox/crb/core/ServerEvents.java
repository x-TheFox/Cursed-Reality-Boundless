package io.github.xthefox.crb.core;

import io.github.xthefox.crb.CRB;
import io.github.xthefox.crb.combat.EnergyRules;
import io.github.xthefox.crb.command.CRBCommands;
import io.github.xthefox.crb.data.CRBAttachments;
import io.github.xthefox.crb.data.CombatState;
import io.github.xthefox.crb.data.SorcererData;
import io.github.xthefox.crb.move.MoveEngine;
import io.github.xthefox.crb.move.MoveLogic;
import io.github.xthefox.crb.net.CRBNetwork;
import io.github.xthefox.crb.progression.Traits;
import io.github.xthefox.crb.progression.Progression;
import io.github.xthefox.crb.progression.Missions;
import io.github.xthefox.crb.progression.kit.KitManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@EventBusSubscriber(modid = CRB.MOD_ID)
public final class ServerEvents {
    /** Consecutive sneak ticks per player (JJA {@code Sneaking}). */
    private static final Map<UUID, Integer> SNEAK_TICKS = new ConcurrentHashMap<>();
    /** Full sorcerer sync at most this often for energy-only changes (ticks). */
    private static final int ENERGY_SYNC_INTERVAL = 10;

    private ServerEvents() {}

    @SubscribeEvent
    static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        SorcererData data = player.getData(CRBAttachments.SORCERER);
        CombatState combat = player.getData(CRBAttachments.COMBAT);

        data.tickCooldowns();
        Progression.tick(player, data);
        Missions.tick(player, data);
        io.github.xthefox.crb.domain.EnergyArts.tick(player, data);
        int sneak = player.isShiftKeyDown() ? SNEAK_TICKS.merge(player.getUUID(), 1, Integer::sum) : 0;
        if (sneak == 0) SNEAK_TICKS.remove(player.getUUID());
        io.github.xthefox.crb.technique.Absorption.tick(player, data, sneak);

        boolean hr = data.has(Traits.HEAVENLY_RESTRICTION)
                || data.technique().equals(CRBRegistries.HEAVENLY_RESTRICTION.getId());
        int gain = EnergyRules.gainThisTick(new EnergyRules.Context(
                data.energyCap(), combat.stunned() || combat.movementLocked() || MoveEngine.isBusy(player),
                data.cooldown("domain") > 0, data.cooldown("clash") > 0, hr,
                data.cooldown("burnout") > 0 || data.cooldown("frenzy") > 0 || data.cooldown("outta_ce") > 0,
                data.has(Traits.FASTER_CHARGE), data.has(Traits.EXTRAORDINARY_OUTPUT), data.has(Traits.MECHAMARU),
                sneak, player.level().getGameTime()));
        if (gain > 0 && data.energy() < data.energyCap()) data.addEnergy(gain);
        data.settleEnergy(player.tickCount % ENERGY_SYNC_INTERVAL == 0);
        io.github.xthefox.crb.combat.StatAttributes.tickSprint(player);
        if (data.isDirty()) CRBNetwork.syncSorcerer(player);
    }

    /** Infinity stops vanilla damage too (mobs, arrows, falls, fire), except what bypasses invulnerability. */
    @SubscribeEvent
    static void onIncomingDamage(net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent event) {
        LivingEntity target = event.getEntity();
        var src = event.getSource();
        if (src.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        var kind = io.github.xthefox.crb.combat.DamageKind.of(src);
        if (kind != null) return; // our own damage was already checked in CombatDamage
        if (io.github.xthefox.crb.technique.shadows.Shadows.friendly(src.getEntity(), target)
                || io.github.xthefox.crb.combat.Infinity.blocks(target, src.getEntity(), io.github.xthefox.crb.combat.DamageKind.BLUNT)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    static void onEntityTick(EntityTickEvent.Post event) {
        if (event.getEntity().level().isClientSide() || !(event.getEntity() instanceof LivingEntity living)) return;
        io.github.xthefox.crb.combat.HitHistory.record(living, living.level().getGameTime());
        if (living instanceof net.minecraft.world.entity.player.Player || living.hasData(CRBAttachments.COMBO)) {
            io.github.xthefox.crb.combat.Melee.tick(living);
        }
        if (living.hasData(CRBAttachments.MOVE)) MoveEngine.tick(living);
        io.github.xthefox.crb.technique.PainKiller.tick(living);
        if (!living.hasData(CRBAttachments.COMBAT)) return;
        CombatState state = living.getData(CRBAttachments.COMBAT);
        state.tick();
        io.github.xthefox.crb.combat.Infinity.tick(living);
        if (state.isDirty()) CRBNetwork.syncCombat(living);
    }

    @SubscribeEvent
    static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer p) {
            // development harness only: let the scripted client run operator commands
            if (!net.neoforged.fml.loading.FMLEnvironment.production
                    && p.getGameProfile().getName().equals(System.getProperty("crb.devOperator"))
                    && p.connection.getRemoteAddress() instanceof java.net.InetSocketAddress address
                    && address.getAddress().isLoopbackAddress() && !p.server.getPlayerList().isOp(p.getGameProfile())) {
                p.server.getPlayerList().op(p.getGameProfile());
            }
            // Fields never persist across a disconnect or a server restart.
            p.getData(CRBAttachments.SORCERER).setCooldown("domain", 0);
            p.getData(CRBAttachments.SORCERER).setCooldown("clash", 0);
            p.getData(CRBAttachments.SORCERER).markDirty();
            Progression.initialize(p);
            io.github.xthefox.crb.command.PlayerCommands.welcome(p);
            io.github.xthefox.crb.combat.StatAttributes.apply(p);
            CRBNetwork.syncSorcerer(p);
        }
    }

    @SubscribeEvent
    static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        SNEAK_TICKS.remove(event.getEntity().getUUID());
        if (event.getEntity() instanceof ServerPlayer p) {
            io.github.xthefox.crb.domain.Domains.withdraw(p);
            io.github.xthefox.crb.domain.EnergyArts.clear(p);
            MoveEngine.end(p, MoveLogic.EndReason.CANCELLED);
        }
    }

    @SubscribeEvent
    static void onDrops(net.neoforged.neoforge.event.entity.living.LivingDropsEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || !p.getData(CRBAttachments.SORCERER).started()) return;
        for (String key : java.util.List.of("stats_book", "phone")) {
            var item = net.minecraft.core.registries.BuiltInRegistries.ITEM.get(CRB.id(key));
            for (var drops = event.getDrops().iterator(); drops.hasNext();) {
                if (!drops.next().getItem().is(item)) continue;
                drops.remove();
                p.getData(CRBAttachments.SORCERER).setCounter("return_" + key, 1);
                break;
            }
        }
    }

    @SubscribeEvent
    static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer p) {
            MoveEngine.end(p, MoveLogic.EndReason.CANCELLED);
            var d = p.getData(CRBAttachments.SORCERER);
            if (!event.isEndConquered()) Missions.respawn(d);
            for (String key : java.util.List.of("stats_book", "phone")) {
                if (d.counter("return_" + key) > 0 && Progression.giveUtility(p, key))
                    d.setCounter("return_" + key, 0);
            }
            p.getData(CRBAttachments.COMBAT).unlockInputs();
            io.github.xthefox.crb.combat.StatAttributes.apply(p);
            if (!event.isEndConquered() && p.getData(CRBAttachments.SORCERER).started()) p.setHealth(p.getMaxHealth());
            CRBNetwork.syncSorcerer(p);
            CRBNetwork.syncCombatTo(p, p);
        }
    }

    @SubscribeEvent
    static void onChangeDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer p) {
            MoveEngine.end(p, MoveLogic.EndReason.CANCELLED);
            p.getData(CRBAttachments.COMBAT).unlockInputs();
            io.github.xthefox.crb.combat.StatAttributes.apply(p);
            CRBNetwork.syncSorcerer(p);
            CRBNetwork.syncCombatTo(p, p);
        }
    }

    @SubscribeEvent
    static void onStartTracking(PlayerEvent.StartTracking event) {
        if (event.getEntity() instanceof ServerPlayer viewer && event.getTarget() instanceof LivingEntity target) {
            if (target.hasData(CRBAttachments.COMBAT)) CRBNetwork.syncCombatTo(viewer, target);
            if (target.hasData(CRBAttachments.MOVE)) MoveEngine.syncTo(viewer, target);
        }
    }

    @SubscribeEvent
    static void onDeath(LivingDeathEvent event) {
        LivingEntity e = event.getEntity();
        if (e instanceof ServerPlayer p) {
            io.github.xthefox.crb.domain.Domains.withdraw(p);
            io.github.xthefox.crb.domain.EnergyArts.clear(p);
        }
        if (!e.level().isClientSide() && e.hasData(CRBAttachments.MOVE)) MoveEngine.end(e, MoveLogic.EndReason.DIED);
    }

    @SubscribeEvent
    static void onReload(AddReloadListenerEvent event) {
        event.addListener(KitManager.INSTANCE);
        event.addListener(io.github.xthefox.crb.move.MoveDurations.INSTANCE);
        event.addListener(io.github.xthefox.crb.move.MoveEffects.INSTANCE);
        event.addListener(io.github.xthefox.crb.move.MoveSim.INSTANCE);
        event.addListener(io.github.xthefox.crb.projectile.ProjectileData.INSTANCE);
        event.addListener(io.github.xthefox.crb.projectile.HelperEntities.INSTANCE);
    }

    @SubscribeEvent
    static void onCommands(RegisterCommandsEvent event) {
        CRBCommands.register(event.getDispatcher(), event.getBuildContext());
    }
}
