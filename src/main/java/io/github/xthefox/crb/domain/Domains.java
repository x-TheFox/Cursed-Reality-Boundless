package io.github.xthefox.crb.domain;

import io.github.xthefox.crb.CRB;
import io.github.xthefox.crb.data.CRBAttachments;
import io.github.xthefox.crb.move.MoveEngine;
import io.github.xthefox.crb.move.MoveInstance;
import io.github.xthefox.crb.move.MoveLogic;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import java.util.Set;
import java.util.stream.Collectors;

public final class Domains {
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, CRB.MOD_ID);
    public static final java.util.function.Supplier<EntityType<DomainField>> FIELD = TYPES.register("domain_field",
            () -> EntityType.Builder.<DomainField>of(DomainField::new, MobCategory.MISC)
                    .sized(0.2f, 0.2f).clientTrackingRange(20).updateInterval(10)
                    .noSave().noSummon().fireImmune().build("domain_field"));
    private static final Set<String> SCENES = DomainSpec.ALL.values().stream().map(DomainSpec::scene)
            .filter(s -> !s.isEmpty()).collect(Collectors.toUnmodifiableSet());

    private Domains() {}

    public static void register(IEventBus bus) { TYPES.register(bus); }

    /** Domain MCFunctions relocate everyone to a build-height copy of the world. In Java
     * the authoritative field replaces those commands, retaining the original client cues. */
    public static boolean process(MoveInstance move) {
        String key = move.moveId().getPath();
        if (!CRB.MOD_ID.equals(move.moveId().getNamespace())) return false;
        if (EnergyArts.process(move)) return true;
        if (SCENES.contains(key)) return true;
        DomainSpec spec = DomainSpec.forMove(move.moveId());
        if (spec == null) return false;
        LivingEntity caster = move.caster();
        if (move.counter() > spec.trigger()) {
            caster.getData(CRBAttachments.COMBAT).lockMovement(2);
            return true;
        }
        MoveEngine.end(caster, MoveLogic.EndReason.FINISHED);
        DomainField.open((ServerLevel) caster.level(), caster, key);
        return true;
    }

    public static boolean withdraw(LivingEntity caster) {
        if (!(caster.level() instanceof ServerLevel level)) return false;
        for (DomainField field : level.getEntitiesOfClass(DomainField.class, caster.getBoundingBox().inflate(210))) {
            if (field.ownedBy(caster)) {
                field.collapse();
                return true;
            }
        }
        return false;
    }
}
