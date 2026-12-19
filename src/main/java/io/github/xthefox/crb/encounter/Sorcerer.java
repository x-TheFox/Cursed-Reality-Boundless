package io.github.xthefox.crb.encounter;

import io.github.xthefox.crb.combat.Melee;
import io.github.xthefox.crb.combat.Movement;
import io.github.xthefox.crb.core.CRBConfig;
import io.github.xthefox.crb.curse.Curse;
import io.github.xthefox.crb.data.CRBAttachments;
import io.github.xthefox.crb.progression.Grade;
import io.github.xthefox.crb.progression.Missions;
import io.github.xthefox.crb.progression.Traits;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

/** BP/entities/sorcerer_* hero target filters. Faceless is an abnormal encounter. */
public final class Sorcerer extends PathfinderMob implements GeoEntity {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final Sorcerers.Spec spec;

    Sorcerer(EntityType<? extends Sorcerer> type, Level level, Sorcerers.Spec spec) {
        super(type, level);
        this.spec = spec;
        setHealth(spec.hp());
        if (level.isClientSide) return;
        getData(CRBAttachments.SORCERER).setGrade(Grade.parse(Integer.toString(spec.grade())));
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new MeleeAttackGoal(this, 1, false));
        goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 1));
        goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, spec.radius()));
        goalSelector.addGoal(4, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, LivingEntity.class, spec.mustSee(), this::hostile));
    }

    public Sorcerers.Spec spec() { return spec; }

    @Override public boolean checkSpawnRules(LevelAccessor level, MobSpawnType reason) {
        return super.checkSpawnRules(level, reason) && EncounterSpawns.room(this, Sorcerer.class, level, reason,
                CRBConfig.SERVER.localSorcererLimit.get());
    }

    public boolean hostile(LivingEntity other) {
        if (other == this || other.getTags().contains("unselect")) return false;
        if (spec.abnormal()) return other instanceof Sorcerer npc && !npc.spec.abnormal();
        if (other instanceof Curse || other.getType().is(EntityTypeTags.UNDEAD)) return true;
        var tags = other.getTags();
        if (tags.contains("villain") || tags.contains("curse") || tags.contains("sukuna") || tags.contains("rogue_target"))
            return true;
        return other.hasData(CRBAttachments.SORCERER) && other.getData(CRBAttachments.SORCERER).has(Traits.CURSE);
    }

    @Override protected void dropAllDeathLoot(ServerLevel level, DamageSource source) {
        super.dropAllDeathLoot(level, source);
        if (spec.abnormal()) {
            Melee.cue(this, Movement.particle("ds:dog_combine1"));
            return;
        }
        Missions.onDeath(level, this);
        if (spec.death().equals("mobs/sorcerer_death")) HumanRewards.sorcerer(level, this);
    }

    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
    @Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {}
}
