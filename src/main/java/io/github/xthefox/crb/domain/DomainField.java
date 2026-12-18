package io.github.xthefox.crb.domain;

import io.github.xthefox.crb.CRB;
import io.github.xthefox.crb.data.CRBAttachments;
import io.github.xthefox.crb.move.MoveEngine;
import io.github.xthefox.crb.move.MoveLogic;
import io.github.xthefox.crb.progression.Traits;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.*;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.*;

/** One transient, tracked field per caster. No chunks are force-loaded or replaced. */
public final class DomainField extends Entity implements GeoEntity {
    private static final EntityDataAccessor<String> KEY = SynchedEntityData.defineId(DomainField.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Boolean> CLASH = SynchedEntityData.defineId(DomainField.class, EntityDataSerializers.BOOLEAN);
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final Set<UUID> trapped = new HashSet<>();
    private final Map<UUID, Vec3> safe = new HashMap<>();
    private UUID owner;
    private LivingEntity caster;
    private int age, lifetime, resistance, crouching;
    private float health;
    private ServerBossEvent bar;
    private Battle battle;
    private boolean cleaning;
    private long expires;

    public DomainField(EntityType<? extends DomainField> type, Level level) {
        super(type, level);
        noPhysics = true;
        noCulling = true;
        setNoGravity(true);
    }

    public static DomainField open(ServerLevel level, LivingEntity caster, String key) {
        DomainSpec spec = Objects.requireNonNull(DomainSpec.ALL.get(key));
        Domains.withdraw(caster);
        var field = new DomainField(Domains.FIELD.get(), level);
        field.caster = caster;
        field.owner = caster.getUUID();
        field.entityData.set(KEY, key);
        field.moveTo(caster.getX(), caster.getY(), caster.getZ(), caster.getYRot(), 0);
        field.resistance = spec.resistance();
        field.health = caster.getHealth();
        int ce = caster.getData(CRBAttachments.SORCERER).energy();
        field.lifetime = spec.lifetime() + (spec.extend() ? ce : 0);
        field.expires = level.getGameTime() + field.lifetime + spec.introTicks() + ClashRules.INTRO + ClashRules.DUEL + 40;
        field.bar = new ServerBossEvent(Component.literal(spec.name()), BossEvent.BossBarColor.PURPLE,
                BossEvent.BossBarOverlay.PROGRESS);
        if (!level.addFreshEntity(field)) return field;
        field.collect();
        if (!spec.brief()) {
            for (DomainField other : level.getEntitiesOfClass(DomainField.class, field.getBoundingBox().inflate(ClashRules.RANGE))) {
                if (other == field || other.spec().brief() || other.distanceToSqr(field) > ClashRules.RANGE * ClashRules.RANGE) continue;
                Battle battle = other.battle;
                if (battle == null) {
                    battle = new Battle();
                    battle.add(other);
                }
                if (battle.members.size() < ClashRules.LIMIT) battle.add(field);
                else field.collapse();
                return field;
            }
        }
        field.begin();
        return field;
    }

    private void collect() {
        double radius = spec().radius();
        for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(radius))) {
            if (e.distanceToSqr(this) > radius * radius || !eligible(e)) continue;
            trapped.add(e.getUUID());
            safe.put(e.getUUID(), e.position());
            if (e instanceof ServerPlayer p) bar.addPlayer(p);
        }
    }

    private boolean eligible(LivingEntity e) {
        if (!e.isAlive() || e.isSpectator()) return false;
        if (ownedBy(e)) return true;
        if (e instanceof Player p && p.isCreative()) return false;
        if (!e.hasData(CRBAttachments.SORCERER)) return true;
        var d = e.getData(CRBAttachments.SORCERER);
        return !d.has(Traits.HEAVENLY_RESTRICTION) && !d.technique().getPath().equals("heavenly_restriction");
    }

    private void begin() {
        battle = null;
        entityData.set(CLASH, false);
        age = 0;
        bar.setName(Component.literal(spec().name()));
        bar.setProgress(1);
        var d = caster.getData(CRBAttachments.SORCERER);
        d.setCooldown("clash", 0);
        d.setCooldown("domain", lifetime + spec().introTicks());
        if (!spec().scene().isEmpty()) {
            var m = MoveEngine.start(caster, CRB.id(spec().scene()), spec().duration(), null,
                    Set.of("domainactive", "deploy_" + spec().family()), Map.of("domain", spec().duration()));
            for (ServerPlayer p : bar.getPlayers()) if (p != caster) MoveEngine.scene(p, m, true);
        }
    }

    private void clearScene() {
        if (caster == null) return;
        var scene = MoveEngine.active(caster);
        if (scene.isPresent() && scene.get().moveId().getPath().equals(spec().scene())) {
            MoveEngine.end(caster, MoveLogic.EndReason.CANCELLED);
        }
    }

    @Override public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel level)) return;
        if (caster == null || !caster.isAlive() || caster.isRemoved() || caster.level() != level
                || level.getEntity(owner) != caster || level.getGameTime() > expires
                || distanceToSqr(caster) > Math.pow(spec().radius() + 8, 2)) {
            collapse();
            return;
        }
        if (battle != null) {
            battle.tick(level.getGameTime());
            return;
        }
        int active = ++age - spec().introTicks();
        if (active > lifetime) { collapse(); return; }
        if (active == 1) clearScene();
        if (age % 5 == 0 || active == 1) {
            bar.setProgress(Math.clamp(1f - Math.max(0, active) / (float) lifetime, 0f, 1f));
            if (!spec().closed() && !spec().brief()) collect();
        }
        if (active <= 0) caster.getData(CRBAttachments.COMBAT).lockMovement(2);
        if (active > 0) DomainEffects.owner(this, caster, active);
        for (Iterator<UUID> it = trapped.iterator(); it.hasNext();) {
            UUID id = it.next();
            if (!(level.getEntity(id) instanceof LivingEntity e) || !eligible(e)) {
                it.remove();
                safe.remove(id);
                if (level.getPlayerByUUID(id) instanceof ServerPlayer p) bar.removePlayer(p);
                continue;
            }
            if (distanceToSqr(e) > spec().radius() * spec().radius()) {
                if (!spec().closed()) {
                    if (e instanceof ServerPlayer p) bar.removePlayer(p);
                    it.remove();
                    safe.remove(id);
                    continue;
                }
                Vec3 pos = safe.get(id);
                if (pos != null && level.noCollision(e, e.getBoundingBox().move(pos.subtract(e.position())))) {
                    e.teleportTo(pos.x, pos.y, pos.z);
                    e.setDeltaMovement(position().subtract(pos).normalize().scale(0.3));
                    e.hurtMarked = true;
                }
            } else if (spec().closed() && e.onGround()) safe.put(id, e.position());
            if (e == caster || e.isAlliedTo(caster) || caster.isAlliedTo(e)) continue;
            if (active <= 0) {
                DomainEffects.hold(e, 2);
            } else if (active == 1 || active % 5 == 0) {
                DomainEffects.apply(this, caster, e, active);
            }
        }
    }

    public void collapse() {
        if (!isRemoved()) discard();
    }

    @Override public void onRemovedFromLevel() {
        if (bar != null && !cleaning) {
            cleaning = true;
            bar.removeAllPlayers();
            if (battle != null) battle.members.remove(this);
            clearScene();
            if (caster != null) {
                var data = caster.getData(CRBAttachments.SORCERER);
                data.setCooldown("domain", 0);
                data.setCooldown("clash", 0);

            }
        }
        super.onRemovedFromLevel();
    }

    public boolean ownedBy(LivingEntity e) { return e.getUUID().equals(owner); }
    public DomainSpec spec() { return DomainSpec.ALL.get(entityData.get(KEY)); }
    public boolean clashing() { return entityData.get(CLASH); }
    public int resistance() { return resistance; }
    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { b.define(KEY, ""); b.define(CLASH, false); }
    @Override protected void addAdditionalSaveData(CompoundTag tag) {}
    @Override protected void readAdditionalSaveData(CompoundTag tag) {}
    @Override public boolean shouldRenderAtSqrDistance(double distance) { return distance < 256 * 256; }
    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
    @Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, state -> {
            var spec = spec();
            if (spec == null || spec.anim().isBlank()) return PlayState.STOP;
            return state.setAndContinue(RawAnimation.begin().thenLoop(spec.anim()));
        }));
    }

    /** Shared by up to four fields. Only one tick per level time, even after a disconnect. */
    private static final class Battle {
        final List<DomainField> members = new ArrayList<>();
        long last = Long.MIN_VALUE;
        int ticks;

        void add(DomainField f) {
            members.add(f);
            f.battle = this;
            f.entityData.set(CLASH, true);
            f.clearScene();
            f.health = f.caster.getHealth();
            f.expires += ClashRules.INTRO + ClashRules.DUEL;
            f.caster.getData(CRBAttachments.SORCERER).setCooldown("clash", ClashRules.INTRO + ClashRules.DUEL - ticks);
            for (DomainField a : members) for (DomainField b : members)
                if (b.caster instanceof ServerPlayer p) a.bar.addPlayer(p);
        }

        void tick(long now) {
            if (last == now) return;
            last = now;
            ticks++;
            members.removeIf(f -> f.isRemoved() || !f.caster.isAlive() || f.caster.level() != f.level());
            int shrines = (int) members.stream().filter(f -> f.spec().family().equals("malevolent_shrine")).count();
            for (DomainField f : members) {
                if (ticks <= ClashRules.INTRO) f.caster.getData(CRBAttachments.COMBAT).lockMovement(2);
                f.crouching = f.caster.isShiftKeyDown() ? f.crouching + 1 : 0;
                int pressure = ticks <= ClashRules.INTRO ? 0 : shrines - (f.spec().family().equals("malevolent_shrine") ? 1 : 0);
                f.resistance = ClashRules.step(f.resistance, f.spec().resistance(), f.health - f.caster.getHealth(), f.crouching, pressure);
                f.health = f.caster.getHealth();
                if (ticks % 5 == 1) {
                    f.bar.setName(Component.literal("Clash  ·  " + f.spec().name() + "  ·  " + f.resistance));
                    f.bar.setProgress(f.resistance / (float) f.spec().resistance());
                }
            }
            for (DomainField f : List.copyOf(members)) if (f.resistance <= 0) f.collapse();
            if (members.size() > 1 && ticks < ClashRules.INTRO + ClashRules.DUEL) return;
            DomainField winner = members.stream().max(Comparator.comparingInt(DomainField::resistance)
                    .thenComparingDouble(f -> f.health).thenComparing(DomainField::getUUID)).orElse(null);
            for (DomainField f : List.copyOf(members)) if (f != winner) f.collapse();
            if (winner != null) winner.begin();
            members.clear();
        }
    }
}
