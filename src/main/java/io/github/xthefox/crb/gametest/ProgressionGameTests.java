package io.github.xthefox.crb.gametest;

import io.github.xthefox.crb.CRB;
import io.github.xthefox.crb.data.CRBAttachments;
import io.github.xthefox.crb.data.SorcererData;
import io.github.xthefox.crb.move.MoveEngine;
import io.github.xthefox.crb.progression.Grade;
import io.github.xthefox.crb.progression.Progression;
import io.github.xthefox.crb.progression.Progression.Stat;
import io.github.xthefox.crb.progression.Traits;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(CRB.MOD_ID)
@PrefixGameTestTemplate(false)
public final class ProgressionGameTests {
    private ProgressionGameTests() {}

    @GameTest(template = "empty5")
    public static void gradeBoundariesAndOverflow(GameTestHelper h) {
        var d = new SorcererData();
        d.markStarted();
        int[] levels = {30, 80, 150, 250, 600};
        for (int i = 0; i < levels.length; i++) {
            d.setLevel(levels[i] - 1);
            int xp = Progression.required(d.level());
            d.setExp(xp - 1);
            h.assertFalse(Progression.advance(d), "Early level " + d.level());
            d.setExp(xp + 4000);
            int points = d.investPoints(), cap = d.energyCap();
            h.assertTrue(Progression.advance(d) && d.level() == levels[i] && d.exp() == 4000, "Overflow");
            h.assertTrue(d.grade() == Grade.values()[i + 1] && d.energyCap() == cap + 10, "Rank");
            h.assertTrue(d.investPoints() - points == (levels[i] == 600 ? 26 : 11), "Bonus");
        }
        h.assertTrue(d.has(CRB.id("calamity")), "Missing Calamity");
        h.succeed();
    }

    @GameTest(template = "empty5")
    public static void capsAndSpendAreAtomic(GameTestHelper h) {
        var d = new SorcererData();
        d.setInvestPoints(100);
        h.assertFalse(Stat.STRENGTH.invest(d, 1), "Unstarted investment");
        d.markStarted();
        d.addTrait(Traits.MECHAMARU);
        d.addTrait(Traits.PRODIGY);
        d.setExp(30);
        int cap = d.energyCap();
        Progression.advance(d);
        h.assertTrue(d.investPoints() == 102 && d.energyCap() == cap + 30, "Trait gain");
        h.assertTrue(Stat.STRENGTH.invest(d, 20), "Physical points");
        h.assertFalse(Stat.STRENGTH.invest(d, 1), "Bypassed 20 cap");
        d.addTrait(Traits.POTENTIAL_120);
        h.assertTrue(Stat.STRENGTH.invest(d, 4) && Stat.AGILITY.cap(d) == 24, "120 percent");
        h.assertTrue(Stat.ENERGY.invest(d, 2) && d.energyCap() == cap + 150, "Energy points");
        d.addTrait(Traits.HEAVENLY_RESTRICTION);
        h.assertFalse(Stat.ENERGY.invest(d, 1), "Restricted energy");
        d.removeTrait(Traits.MECHAMARU);
        h.assertTrue(Stat.ENDURANCE.cap(d) == 120 && Stat.AGILITY.cap(d) == 60, "Potential caps");
        h.assertFalse(Stat.ENDURANCE.invest(d, 77) || Stat.AGILITY.invest(d, -1), "Overspend");
        h.assertTrue(d.investPoints() == 76, "Failed purchase changed balance");
        var copy = new SorcererData();
        var registry = h.getLevel().registryAccess();
        copy.deserializeNBT(registry, d.serializeNBT(registry));
        h.assertTrue(copy.investPoints() == 76 && Stat.ENERGY.value(copy) == 2 && copy.strength() == 24, "Save");
        h.succeed();
    }

    @GameTest(template = "empty5", batch = "statSync")
    public static void immediateSyncAppliesEndurance(GameTestHelper h) {
        var player = h.makeMockServerPlayerInLevel();
        var data = player.getData(CRBAttachments.SORCERER);
        data.markStarted();
        Progression.initialize(player);
        float base = player.getMaxHealth();
        h.assertTrue(Progression.invest(player, Stat.ENDURANCE, 2) == 2, "Spend");
        io.github.xthefox.crb.net.CRBNetwork.syncSorcerer(player);
        h.assertTrue(!data.isDirty() && player.getMaxHealth() == base + 28, "Sync lost the health modifier");
        h.succeed();
    }

    @GameTest(template = "empty5", batch = "flashXp")
    public static void firstFlashPaysOnce(GameTestHelper h) {
        var p = h.makeMockServerPlayerInLevel();
        var d = p.getData(CRBAttachments.SORCERER);
        d.markStarted();
        d.setStrength(45);
        Progression.initialize(p);
        h.assertTrue(Progression.invest(p, Stat.STRENGTH, 2) == 2, "Starting points");
        Progression.initialize(p);
        h.assertTrue(Progression.invest(p, Stat.STRENGTH, 2) == 0, "Repeat spend");
        MoveEngine.start(p, CRB.id("blackflash1"), 5);
        h.assertTrue(d.exp() >= 1020 && d.exp() <= 1100 && d.has(Traits.POTENTIAL_120), "First flash");
        int before = d.exp();
        Progression.blackFlash(p);
        h.assertTrue(d.exp() - before >= 20 && d.exp() - before <= 100, "First bonus paid twice");
        h.succeed();
    }
}
