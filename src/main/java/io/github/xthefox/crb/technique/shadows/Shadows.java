package io.github.xthefox.crb.technique.shadows;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import io.github.xthefox.crb.CRB;
import io.github.xthefox.crb.data.CRBAttachments;
import io.github.xthefox.crb.move.MoveInstance;
import io.github.xthefox.crb.move.MoveLogics;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.function.Supplier;

public final class Shadows {
    public record Spec(String move, int counter, int count, int lifetime, int hp, double speed,
                       double multiplier, int radius, int follow, int damage, float scale, float width,
                       float height, String model, String texture, String file, String idle, String walk) {}

    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, CRB.MOD_ID);
    private static final Map<String, Spec> SPECS = load();
    private static final Map<String, Supplier<EntityType<Familiar>>> SUMMONS = new LinkedHashMap<>();

    private Shadows() {}

    /** Transient, owner-local roster. No radius scan and no strong references to unloaded mobs. */
    public static final class Roster {
        private final Map<String, List<UUID>> members = new HashMap<>();

        void replace(String id, LivingEntity owner, ServerLevel level, List<UUID> next) {
            var old = members.put(id, next);
            if (old == null) return;
            for (UUID previous : old) {
                if (level.getEntity(previous) instanceof Familiar f && f.ownedBy(owner)) f.discard();
            }
        }
    }

    private static Map<String, Spec> load() {
        try (var in = Objects.requireNonNull(Shadows.class.getResourceAsStream("/data/crb/familiars.json"))) {
            return new Gson().fromJson(new InputStreamReader(in, StandardCharsets.UTF_8),
                    new TypeToken<LinkedHashMap<String, Spec>>() {}.getType());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static void forEachType(java.util.function.BiConsumer<EntityType<Familiar>, Spec> consumer) {
        SUMMONS.forEach((id, type) -> consumer.accept(type.get(), SPECS.get(id)));
    }

    public static void register(IEventBus bus) {
        SPECS.forEach((id, s) -> SUMMONS.put(id, TYPES.register(id, () ->
                EntityType.Builder.<Familiar>of((type, level) -> new Familiar(type, level, id, s), MobCategory.CREATURE)
                        .sized(s.width(), s.height()).noSave().noSummon().build(id))));
        TYPES.register(bus);
        bus.addListener(Shadows::attributes);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        SPECS.forEach((id, s) -> event.put(SUMMONS.get(id).get(), Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, s.hp()).add(Attributes.MOVEMENT_SPEED, s.speed())
                .add(Attributes.ATTACK_DAMAGE, s.damage()).add(Attributes.FOLLOW_RANGE, Math.max(s.radius(), s.follow()))
                .build()));
    }

    public static void init() {
        SPECS.values().stream().map(Spec::move).distinct().forEach(move ->
                MoveLogics.register(CRB.id(move), (m, elapsed) -> onCast(m)));
    }

    private static void onCast(MoveInstance move) {
        var owner = move.caster();
        if (!(owner.level() instanceof ServerLevel level)) return;
        SPECS.forEach((id, s) -> {
            if (s.counter() != move.counter() || !s.move().equals(move.moveId().getPath())) return;
            var type = SUMMONS.get(id).get();
            var members = new ArrayList<UUID>(s.count());
            var group = new Familiar.Group();
            var forward = Vec3.directionFromRotation(0, owner.getYRot());
            Vec3 side = new Vec3(forward.z, 0, -forward.x);
            var feet = owner.position();
            for (int i = 0; i < s.count(); i++) {
                var summon = type.create(level);
                if (summon == null) break;
                Vec3 pos = switch (id) {
                    case "white_wolf" -> feet.add(side).add(forward);
                    case "black_wolf" -> feet.subtract(side).add(forward);
                    case "nue" -> feet.add(forward).add(0, 1, 0);
                    case "rabbitescape" -> {
                        // Spread the original 30 simultaneous spawns in concentric rings to avoid cramming.
                        double a = i * 2.39996323, r = 1 + Math.sqrt(i) * s.width();
                        yield feet.add(r * Math.sin(a), 0, r * Math.cos(a));
                    }
                    default -> feet.add(forward.scale(2));
                };
                summon.bind(owner, group);
                summon.moveTo(pos.x, pos.y, pos.z, owner.getYRot(), 0);
                if (!level.hasChunkAt(summon.blockPosition()) || !level.getWorldBorder().isWithinBounds(summon.getBoundingBox())
                        || !level.noCollision(summon)) continue;
                if (level.addFreshEntity(summon)) {
                    members.add(summon.getUUID());
                    level.sendParticles(ParticleTypes.SQUID_INK, pos.x, pos.y + .2, pos.z, 6, .4, .3, .4, .04);
                }
            }
            if (!members.isEmpty()) owner.getData(CRBAttachments.SHADOWS).replace(id, owner, level, members);
        });
    }

    public static boolean friendly(Entity a, Entity b) {
        return a instanceof Familiar f && f.friendlyTo(b) || b instanceof Familiar g && g.friendlyTo(a);
    }
}
