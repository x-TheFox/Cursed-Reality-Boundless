package io.github.xthefox.crb.technique.shadows;

import io.github.xthefox.crb.combat.CombatDamage;
import io.github.xthefox.crb.combat.DamageKind;
import io.github.xthefox.crb.data.CRBAttachments;
import io.github.xthefox.crb.progression.Traits;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.*;
import software.bernie.geckolib.util.GeckoLibUtil;
import java.util.*;

/** A transient owner-bound familiar. Values are sourced from shikigami_spawn and BP/entities. */
public final class Familiar extends PathfinderMob implements GeoEntity {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final Shadows.Spec spec;
    private final String kind;
    private final Set<UUID> struck = new HashSet<>();
    private LivingEntity owner;
    private ResourceLocation technique;
    private long expires;
    private Vec3 velocity;
    private Group group;
    private int tongue;

    /** Rabbit Escape has thirty actors. Share one idle target search per cast and tick. */
    static final class Group {
        private long checked = Long.MIN_VALUE;
        private UUID focus;
    }

    Familiar(EntityType<? extends Familiar> type, Level level, String kind, Shadows.Spec spec) {
        super(type, level);
        this.spec = spec;
        this.kind = kind;
        setPersistenceRequired();
        xpReward = 0;
        if (charge()) setNoGravity(true);
        else {
            goalSelector.addGoal(0, new FloatGoal(this));
            if (spec.damage() > 0) goalSelector.addGoal(1, new MeleeAttackGoal(this, spec.multiplier(), false));
            goalSelector.addGoal(2, new LookAtPlayerGoal(this, Player.class, spec.radius()));
        }
    }

    private boolean charge() { return kind.equals("nue") || kind.equals("piercingox"); }

    void bind(LivingEntity caster, Group group) {
        this.group = group;
        owner = caster;
        technique = caster.getData(CRBAttachments.SORCERER).technique();
        expires = level().getGameTime() + spec.lifetime();
        // nue_sweep advances 1.33 blocks/tick. piercingox_rush traverses 28 by Deleter 14.
        velocity = Vec3.directionFromRotation(0, caster.getYRot()).scale(kind.equals("nue") ? 1.33 : 28.0 / 11);
    }

    public Shadows.Spec spec() { return spec; }
    public boolean ownedBy(Entity e) { return e != null && owner == e; }
    public boolean friendlyTo(Entity e) {
        return e != null && owner != null && (ownedBy(e) || owner.isAlliedTo(e)
                || e instanceof Familiar other && (other.ownedBy(owner) || other.owner != null && owner.isAlliedTo(other.owner))
                || e instanceof OwnableEntity pet && pet.getOwner() == owner);
    }

    @Override public boolean isAlliedTo(Entity e) { return friendlyTo(e) || super.isAlliedTo(e); }

    @Override public void tick() {
        if (level().isClientSide()) { super.tick(); return; }
        if (owner == null || !owner.isAlive() || owner.isRemoved() || owner.level() != level()
                || !owner.getData(CRBAttachments.SORCERER).technique().equals(technique)
                || level().getGameTime() >= expires) {
            discard();
            return;
        }
        if (charge()) setDeltaMovement(velocity);
        super.tick();
        if (!isAlive()) return;
        if (charge()) { sweep(); return; }
        if (kind.equals("toad") && tongue > 0) tongueTick();
        if (tickCount % 10 != 1) return;
        if (kind.equals("rounddeer")) heal();
        else acquire();
        if (getTarget() == null && spec.speed() > 0 && distanceToSqr(owner) > 16)
            getNavigation().moveTo(owner, spec.multiplier());
    }

    private boolean valid(LivingEntity target) {
        if (target == null || target == this || target.level() != level() || !target.isAlive()
                || target.isSpectator() || friendlyTo(target) || !canAttack(target)
                || distanceToSqr(target) > spec.radius() * spec.radius()) return false;
        return !(target instanceof Player p) || !p.isCreative() && (!(owner instanceof Player caster) || caster.canHarmPlayer(p));
    }

    private void acquire() {
        LivingEntity target = owner.getLastHurtMob();
        if (!valid(target)) target = owner.getLastHurtByMob();
        if (!valid(target)) target = getTarget();
        if (!valid(target)) {
            if (group.checked != level().getGameTime()) {
                group.checked = level().getGameTime();
                group.focus = level().getEntitiesOfClass(Mob.class, getBoundingBox().inflate(spec.radius()),
                                mob -> mob instanceof Enemy && valid(mob) && hasLineOfSight(mob))
                        .stream().min(Comparator.comparingDouble(m -> distanceToSqr(m))).map(Entity::getUUID).orElse(null);
            }
            target = group.focus != null && ((ServerLevel) level()).getEntity(group.focus) instanceof LivingEntity focus
                    && valid(focus) ? focus : null;
        }
        setTarget(target);
        if (kind.equals("toad") && tongue == 0 && target != null && distanceToSqr(target) <= 19 * 19
                && hasLineOfSight(target)) tongue = 175;
    }

    // shikigami/shikigami/toad starts at 175, animates at 154 and stuns once at 125.
    private void tongueTick() {
        tongue--;
        var target = getTarget();
        if (!valid(target)) return;
        getLookControl().setLookAt(target, 90, 90);
        if (tongue == 154) triggerAnim("tongue", "pull");
        if (tongue == 125 && distanceToSqr(target) <= 20 * 20 && hasLineOfSight(target)
                && CombatDamage.deal(this, target, new CombatDamage.Hit(0, DamageKind.BLUNT, 25, 0, 0))) {
            target.setDeltaMovement(position().subtract(target.position()).scale(1.0 / 20));
            target.hurtMarked = true;
        }
    }

    private void heal() {
        // shikigami/rounddeer regeneration bands at 4, 5, 6, 7 and 10 blocks.
        for (var e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(10))) {
            if (e == this || !friendlyTo(e) || distanceToSqr(e) > 100 || e.getData(CRBAttachments.SORCERER).has(Traits.CURSE)) continue;
            double d = distanceTo(e);
            int amp = d <= 4 ? 4 : d <= 5 ? 3 : d <= 6 ? 2 : d <= 7 ? 1 : 0;
            e.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 20, amp, false, true));
        }
    }

    @Override public boolean doHurtTarget(Entity entity) {
        if (!(entity instanceof LivingEntity target) || !valid(target)) return false;
        swing(net.minecraft.world.InteractionHand.MAIN_HAND);
        return CombatDamage.deal(this, target, CombatDamage.Hit.of(spec.damage(), DamageKind.BLUNT));
    }

    private void sweep() {
        boolean bird = kind.equals("nue");
        double reach = bird ? 6 : 5;
        for (var target : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(reach))) {
            if (!valid(target) || distanceToSqr(target) > reach * reach || !hasLineOfSight(target)
                    || !struck.add(target.getUUID())) continue;
            CombatDamage.deal(this, target, new CombatDamage.Hit(spec.damage(),
                    bird ? DamageKind.ELECTRIC : DamageKind.BLUNT, 35, 1, 0));
        }
        ((ServerLevel) level()).sendParticles(bird ? ParticleTypes.ELECTRIC_SPARK : ParticleTypes.POOF,
                getX(), getY(), getZ(), 4, .5, .3, .5, .05);
        if (horizontalCollision || !bird && tickCount >= 11) discard();
    }

    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }

    @Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        if (kind.equals("toad")) {
            controllers.add(new AnimationController<>(this, "tongue", state -> PlayState.STOP)
                    .triggerableAnim("pull", RawAnimation.begin().thenPlay(spec.walk())));
            return;
        }
        controllers.add(new AnimationController<>(this, state -> {
            String animation = state.isMoving() || charge() ? spec.walk() : spec.idle();
            if (animation.isEmpty()) return PlayState.STOP;
            return state.setAndContinue(RawAnimation.begin().thenLoop(animation));
        }));
    }
}
