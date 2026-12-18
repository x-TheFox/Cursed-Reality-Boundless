package io.github.xthefox.crb.technique;

import io.github.xthefox.crb.CRB;
import io.github.xthefox.crb.combat.Infinity;
import io.github.xthefox.crb.combat.Melee;
import io.github.xthefox.crb.combat.Movement;
import io.github.xthefox.crb.core.CRBRegistries;
import io.github.xthefox.crb.data.CRBAttachments;
import io.github.xthefox.crb.move.MoveEngine;
import io.github.xthefox.crb.move.MoveInstance;
import io.github.xthefox.crb.move.MoveLogics;
import io.github.xthefox.crb.progression.Traits;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.Optional;

/** BP/functions/boogie_woogie/{boogie1,boogie2,boogie3,select_target,swap_notarget,swap_others}. */
public final class BoogieWoogie {
    private BoogieWoogie() {}

    public static void init() {
        MoveLogics.register(CRB.id("boogie_woogie/boogie1"), (m, t) -> clap(m, false, false));
        MoveLogics.register(CRB.id("boogie_woogie/boogie2"), (m, t) -> clap(m, true, false));
        MoveLogics.register(CRB.id("boogie_woogie/boogie3"), (m, t) -> clap(m, false, true));
    }

    public static void mark(ServerPlayer player) {
        var target = aimed(player, null);
        if (target == null || player.getData(CRBAttachments.MARK).filter(target.getUUID()::equals).isPresent()) {
            player.removeData(CRBAttachments.MARK);
            player.displayClientMessage(Component.translatable("message.crb.unmark"), true);
        } else {
            player.setData(CRBAttachments.MARK, Optional.of(target.getUUID()));
            player.displayClientMessage(Component.translatable("message.crb.mark", target.getDisplayName()), true);
        }
    }

    private static boolean eligible(LivingEntity caster, LivingEntity target) {
        if (target == caster || !target.isAlive() || target.isRemoved() || target.isSpectator()
                || target.isPassenger() || target.isVehicle() || target.isSleeping() || target instanceof ArmorStand
                || caster.distanceToSqr(target) > 100 * 100 || target.getData(CRBAttachments.COMBAT).invulnerable()
                || Infinity.active(target)) return false;
        if (target instanceof Player player && (player.isCreative() || caster instanceof Player user
                && (!user.canHarmPlayer(player) || !user.getServer().isPvpAllowed()))) return false;
        if (!target.hasData(CRBAttachments.SORCERER)) return true;
        var profile = target.getData(CRBAttachments.SORCERER);
        return !profile.has(Traits.HEAVENLY_RESTRICTION)
                && !profile.technique().equals(CRBRegistries.HEAVENLY_RESTRICTION.getId());
    }

    /** JJA searches five-block spheres beginning 5.05 blocks in front of the caster. */
    private static LivingEntity aimed(LivingEntity caster, LivingEntity skip) {
        Vec3 forward = caster.getLookAngle();
        for (double dist = 5.05; dist <= 100.05; dist += 5) {
            Vec3 center = caster.position().add(forward.scale(dist));
            if (!caster.level().hasChunkAt(BlockPos.containing(center))) break;
            var candidate = caster.level().getEntitiesOfClass(LivingEntity.class, new AABB(center, center).inflate(5),
                    e -> e != skip && e.distanceToSqr(center) <= 25 && eligible(caster, e) && caster.hasLineOfSight(e))
                    .stream().min(Comparator.comparingDouble(e -> e.distanceToSqr(center)));
            if (candidate.isPresent()) return candidate.get();
        }
        return null;
    }

    private static void clap(MoveInstance m, boolean others, boolean kick) {
        if (m.counter() != (kick ? 20 : 3) || m.tags().contains("feinted")) return;
        var caster = m.caster();
        if (!(caster.level() instanceof ServerLevel level)) return;
        var target = caster.getData(CRBAttachments.MARK).map(level::getEntity)
                .filter(LivingEntity.class::isInstance).map(LivingEntity.class::cast)
                .filter(e -> eligible(caster, e)).orElse(null);
        if (others && target == null) {
            if (caster instanceof ServerPlayer p)
                p.displayClientMessage(Component.translatable("message.crb.no_mark", Component.keybind("key.crb.mark")), true);
            return;
        }
        LivingEntity a = others ? target : caster;
        LivingEntity b = others || target == null ? aimed(caster, a) : target;
        if (b == null || a.isPassenger() || a.isVehicle() || !fits(level, a, b.position()) || !fits(level, b, a.position())) {
            if (caster instanceof ServerPlayer p) p.displayClientMessage(Component.translatable("message.crb.no_swap"), true);
            return;
        }
        var from = a.position();
        relocate(a, b.position());
        relocate(b, from);
        if (kick) m.setCounter(1001);
    }

    private static boolean fits(ServerLevel level, LivingEntity entity, Vec3 pos) {
        var box = entity.getBoundingBox().move(pos.subtract(entity.position()));
        return box.minY >= level.getMinBuildHeight() && box.maxY <= level.getMaxBuildHeight()
                && level.getWorldBorder().isWithinBounds(box)
                && level.hasChunksAt(BlockPos.containing(box.minX, box.minY, box.minZ),
                                    BlockPos.containing(box.maxX, box.maxY, box.maxZ))
                && level.noBlockCollision(entity, box);
    }

    private static void relocate(LivingEntity entity, Vec3 pos) {
        entity.teleportTo(pos.x, pos.y, pos.z);
        MoveEngine.active(entity).ifPresent(MoveInstance::pinHere);
        Melee.cue(entity, Movement.particle("ds:boogie_woogie_tp"));
        Melee.cue(entity, Movement.particle("ds:boogie_woogie_tp2"));
    }
}
