package io.github.xthefox.crb.technique;

import io.github.xthefox.crb.ability.Ability;
import io.github.xthefox.crb.ability.AbilityUser;
import io.github.xthefox.crb.ability.Modifiers;
import io.github.xthefox.crb.ability.Variant;
import io.github.xthefox.crb.ability.VariantResolver;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class AbilityBookTest {
    record Profile(Set<String> requirements, int energy) implements AbilityUser {
        public int cooldown(String key) { return 0; }
        public int forms() { return 20; }
        public boolean has(String key) { return requirements.contains(key); }
        public boolean canAct() { return true; }
    }

    @Test void everyPackBranchIsSelectableAndHasArt() {
        int count = 0;
        assertEquals(17, AbilityBook.chapters().size());
        for (var chapter : AbilityBook.chapters().values()) {
            var keys = new ArrayList<>(chapter.keys());
            if (chapter.domain() != null) keys.add(chapter.domain());
            assertFalse(keys.isEmpty());
            for (var key : keys) {
                assertNotNull(getClass().getResource("/assets/crb/" + key.icon().getPath()), key.id());
                for (var branch : key.variants()) {
                    assertTrue(branch.durationTicks() > 0, branch.moveId());
                    assertTrue(reachable(key, branch), branch.moveId());
                    count++;
                }
            }
        }
        assertEquals(242, count);
    }

    private static boolean reachable(Ability key, Variant branch) {
        var user = new Profile(branch.requirements(), branch.energyRequired());
        for (int bits = 0; bits < 128; bits++) {
            var input = Modifiers.fromBits(bits);
            if (input.lookUp() && input.lookDown()) continue;
            assertEquals(bits, input.toBits());
            var chosen = VariantResolver.resolve(key, input, user, true);
            if (chosen.success() && chosen.variant().orElseThrow() == branch) return true;
        }
        return false;
    }

    @Test void shrineDistinguishesFallingHeldJumpAndBackwardInput() {
        var dismantle = AbilityBook.chapters().get("shrine").item("sukuna1");
        var user = new Profile(Set.of("!nocts", "finger=10.."), 1000);
        var fall = Modifiers.fromPitch(true, true, 0).withMovement(false, false, false);
        assertEquals("form2sb", VariantResolver.resolve(dismantle, fall, user, true).variant().orElseThrow().form());
        var held = fall.withMovement(false, false, true);
        assertEquals("form3s", VariantResolver.resolve(dismantle, held, user, true).variant().orElseThrow().form());
        var back = Modifiers.fromPitch(false, true, 0).withMovement(false, true, true);
        assertEquals("form1se", VariantResolver.resolve(dismantle, back, user, true).variant().orElseThrow().form());
    }

    @Test void unlimitedVoidHasThreeCastsAndRequiresFullEnergy() {
        var domain = AbilityBook.chapters().get("limitless").domain();
        assertEquals(3, domain.variants().size());
        var user = new Profile(Set.of("!cantdomain", "crb:six_eyes"), 799);
        assertEquals(VariantResolver.Failure.NOT_ENOUGH_ENERGY,
                VariantResolver.resolve(domain, Modifiers.NONE, user, true).failure());
        var quick = VariantResolver.resolve(domain, Modifiers.fromPitch(false, true, 0), user, true).variant().orElseThrow();
        assertEquals("limitless/limitless6b", quick.moveId());
        assertEquals(7200, quick.cooldownTicks());
        assertEquals(300, quick.energyCost());
    }
}
