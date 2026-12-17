package io.github.xthefox.crb.gametest;

import io.github.xthefox.crb.CRB;
import io.github.xthefox.crb.ability.AbilityConditions;
import io.github.xthefox.crb.ability.AbilityService;
import io.github.xthefox.crb.ability.Modifiers;
import io.github.xthefox.crb.core.CRBRegistries;
import io.github.xthefox.crb.data.CRBAttachments;
import io.github.xthefox.crb.data.SorcererData;
import io.github.xthefox.crb.move.MoveEngine;
import io.github.xthefox.crb.net.MovePayloads;
import io.github.xthefox.crb.progression.Traits;
import io.github.xthefox.crb.technique.AbilityBook;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(CRB.MOD_ID)
@PrefixGameTestTemplate(false)
public final class AbilityGameTests {
    private AbilityGameTests() {}

    @GameTest(template = "empty5")
    public static void packAbilitiesRegistered(GameTestHelper h) {
        AbilityBook.chapters().forEach((key, chapter) -> {
            var technique = CRBRegistries.technique(CRB.id(key));
            h.assertTrue(technique.abilities().containsAll(chapter.keys()), key + " missing keys");
            h.assertTrue(technique.domain().orElse(null) == chapter.domain(), key + " missing domain");
        });
        h.succeed();
    }

    @GameTest(template = "empty5")
    public static void saveAndRestoreResourceGates(GameTestHelper h) {
        var player = h.makeMockServerPlayerInLevel();
        var d = new SorcererData();
        d.setCounter("fuga", 500);
        d.setFingers(15);
        d.setAgility(15);
        d.addTrait(CRB.id("nue_tame"));
        var copy = new SorcererData();
        copy.deserializeNBT(player.registryAccess(), d.serializeNBT(player.registryAccess()));
        for (var key : new String[] {"fugaready", "finger=15..", "agility=10..20", "nue_tame", "!painkiller=1.."}) {
            h.assertTrue(AbilityConditions.test(key, copy, player), key + " did not round trip");
            h.assertFalse(AbilityConditions.test("!" + key, copy, player), "inverted " + key);
        }
        copy.wipe();
        h.assertTrue(copy.counter("fuga") == 0, "wipe leaked furnace heat");
        h.succeed();
    }

    @GameTest(template = "empty5")
    public static void globalEfficiencyAndRecoverySync(GameTestHelper h) {
        var d = new SorcererData();
        d.setEnergy(250);
        d.addTrait(Traits.SIX_EYES);
        d.addEnergy(-18);
        d.addEnergy(-12);
        d.addEnergy(10);
        d.settleEnergy(false);
        h.assertTrue(d.energy() == 249, "charges once for net 20");
        d.setEnergy(60);
        d.settleEnergy(true);
        h.assertTrue(d.energy() == 60, "admin energy change was refunded");
        d.clearDirty();
        d.addEnergy(1);
        d.settleEnergy(false);
        h.assertFalse(d.isDirty(), "early recovery sync");
        d.settleEnergy(true);
        h.assertTrue(d.isDirty(), "final recovery update was lost");
        h.succeed();
    }

    @GameTest(template = "empty5")
    public static void castFromOtherTechnique(GameTestHelper h) {
        var player = h.makeMockServerPlayerInLevel();
        var data = player.getData(CRBAttachments.SORCERER);
        data.setTechnique(CRBRegistries.DISASTER_FLAMES.getId(), 7);
        data.setEnergyCap(1000);
        data.setEnergy(1000);
        player.setData(CRBAttachments.LAST_INPUT, player.level().getGameTime() - 10);
        AbilityService.handle(player, new MovePayloads.AbilityInput(0, 0, Modifiers.NONE.toBits()));
        var action = MoveEngine.active(player);
        h.assertTrue(action.isPresent() && action.get().moveId().equals(CRB.id("flames/flames1")), "did not cast flames1");
        h.assertTrue(data.energy() < 1000 && data.cooldown("ability1") > 0, "no cost or cooldown");
        h.succeed();
    }
}
