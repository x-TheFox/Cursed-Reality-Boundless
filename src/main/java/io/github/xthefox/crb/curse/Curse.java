package io.github.xthefox.crb.curse;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import io.github.xthefox.crb.combat.Melee;
import io.github.xthefox.crb.combat.Movement;
import io.github.xthefox.crb.core.CRBConfig;
import io.github.xthefox.crb.data.CRBAttachments;
import io.github.xthefox.crb.progression.Grade;
import io.github.xthefox.crb.progression.Progression;
import io.github.xthefox.crb.progression.Traits;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.entity.EntityTypeTest;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.*;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.ArrayList;
import java.util.Comparator;

/** Ordinary curses with direct BP/entities/curses/* death events. */
public final class Curse extends Monster implements GeoEntity {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final Curses.Spec spec;

    Curse(EntityType<? extends Curse> type, Level level, Curses.Spec spec) {
        super(type, level);
        this.spec = spec;
        xpReward = 0;
        if (spec.flying()) {
            setNoGravity(true);
            moveControl = new FlyingMoveControl(this, 20, true);
            navigation = new FlyingPathNavigation(this, level);
        }
        if (level.isClientSide) return;
        var data = getData(CRBAttachments.SORCERER);
        data.addTrait(Traits.CURSE);
        data.setGrade(Grade.parse(Integer.toString(spec.grade())));
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new MeleeAttackGoal(this, spec.multiplier(), !spec.mustSee()));
        goalSelector.addGoal(2, spec.flying() ? new WaterAvoidingRandomFlyingGoal(this, 1)
                : new WaterAvoidingRandomStrollGoal(this, 1));
        goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, spec.radius()));
        goalSelector.addGoal(4, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, LivingEntity.class, spec.mustSee(), this::canAttack));
    }

    public Curses.Spec spec() { return spec; }

    // PathfinderMob.checkSpawnRules also tests the walk score. Monster's shade preference
    // would veto daylight even when the BP brightness filter explicitly allows 15.
    @Override public float getWalkTargetValue(BlockPos pos, LevelReader level) { return 0; }

    @Override public boolean checkSpawnRules(LevelAccessor level, MobSpawnType reason) {
        if (!super.checkSpawnRules(level, reason)) return false;
        if (reason != MobSpawnType.NATURAL || !(level instanceof ServerLevel server)) return true;
        int limit = CRBConfig.SERVER.localCurseLimit.get();
        if (limit == 0) return true;
        // Only after the placement filter. Bound work to loaded sections and stop at the cap.
        var nearby = new ArrayList<Curse>();
        server.getEntities(EntityTypeTest.forClass(Curse.class), getBoundingBox().inflate(64, 32, 64),
                Curse::isAlive, nearby, limit);
        return nearby.size() < limit;
    }

    @Override public boolean canAttack(LivingEntity target) {
        if (target instanceof Curse || target instanceof ArmorStand || target.getTags().contains("unselect")
                || target.getTags().contains("curse") || !super.canAttack(target)) return false;
        if (!target.hasData(CRBAttachments.SORCERER)) return true;
        var d = target.getData(CRBAttachments.SORCERER);
        return !d.has(Traits.CURSE) && !(spec.damage() == 0 && d.has(Traits.HEAVENLY_RESTRICTION_FUSHIGURO));
    }

    @Override public boolean doHurtTarget(Entity target) {
        if (spec.damage() == 0 || !super.doHurtTarget(target)) return false;
        if (target instanceof LivingEntity living && spec.effectTicks() > 0) {
            living.addEffect(new MobEffectInstance(spec.effect().equals("lethal_poison")
                    ? Curses.LETHAL_POISON : MobEffects.POISON, spec.effectTicks()), this);
        }
        return true;
    }

    // Called once by LivingEntity.die after NeoForge accepts the death, independent of vanilla loot.
    @Override protected void dropAllDeathLoot(ServerLevel level, DamageSource source) {
        super.dropAllDeathLoot(level, source);
        level.players().stream().filter(this::eligible)
                .min(Comparator.comparingDouble(p -> distanceToSqr(p)))
                .ifPresent(p -> Progression.award(p, random.nextIntBetweenInclusive(spec.minXp(), spec.maxXp())));
        io.github.xthefox.crb.progression.Missions.onDeath(level, this);
        deathEffects(level);
    }

    private boolean eligible(ServerPlayer p) {
        if (!p.isAlive() || p.isSpectator() || distanceToSqr(p) > spec.xpRange() * spec.xpRange()) return false;
        var profile = p.getData(CRBAttachments.SORCERER);
        return profile.started() && !(spec.excludesLoneWolf() && profile.has(Traits.LONE_WOLF));
    }

    private void deathEffects(ServerLevel level) {
        for (var particle : spec.particles()) {
            if (particle.name().equals("ds:poison_fumes")) {
                // No RP particle with this name in Modulo.
                level.sendParticles(ParticleTypes.SNEEZE, getX(), getY(), getZ(), 12, .2, .3, .2, .025);
                continue;
            }
            var cue = Movement.particle(particle.name());
            var offset = new JsonArray();
            offset.add(0);
            offset.add(particle.y());
            offset.add(0);
            var op = new JsonObject();
            op.add("rel", offset);
            cue.getAsJsonArray("at").add(op);
            Melee.cue(this, cue);
        }
        var sound = switch (spec.deathSound()) {
            case "mob.shulker.death" -> SoundEvents.SHULKER_DEATH;
            case "mob.spider.death" -> SoundEvents.SPIDER_DEATH;
            case "mob.slime.jump" -> SoundEvents.SLIME_JUMP;
            case "random.fizz" -> SoundEvents.FIRE_EXTINGUISH;
            default -> null;
        };
        if (sound == null) Melee.cue(this, Melee.sound(spec.deathSound(), 1, spec.pitch()));
        else level.playSound(null, blockPosition(), sound, SoundSource.HOSTILE, 1, spec.pitch());
    }

    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }

    @Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        if (spec.animation().isEmpty()) return;
        controllers.add(new AnimationController<>(this, state -> {
            String clip = spec.idle();
            if (state.isMoving() && !spec.walk().isEmpty()) {
                clip = isAggressive() && !spec.sprint().isEmpty() ? spec.sprint() : spec.walk();
            }
            return clip.isEmpty() ? PlayState.STOP : state.setAndContinue(RawAnimation.begin().thenLoop(clip));
        }));
    }
}
