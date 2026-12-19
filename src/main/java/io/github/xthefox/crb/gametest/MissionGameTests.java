package io.github.xthefox.crb.gametest;

import io.github.xthefox.crb.CRB;
import io.github.xthefox.crb.curse.Curses;
import io.github.xthefox.crb.data.CRBAttachments;
import io.github.xthefox.crb.progression.Missions;
import io.github.xthefox.crb.progression.Traits;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(CRB.MOD_ID)
@PrefixGameTestTemplate(false)
public final class MissionGameTests {
    private static final String FIVE = "killquest_5curses_lowgrade", TEN = "killquest_10curses_lowgrade";
    private static final String CREDIT = "mission_credit";
    private MissionGameTests() {}

    @GameTest(template = "empty5", batch = "missionCall")
    public static void phoneTimingAndCancellation(GameTestHelper h) {
        var p = h.makeMockServerPlayerInLevel();
        var d = p.getData(CRBAttachments.SORCERER);
        h.assertTrue(Missions.phone(p) == 0, "Unstarted phone");
        d.markStarted();
        d.addTrait(Traits.CURSE);
        h.assertTrue(Missions.phone(p) == 0, "Curse assigned an exorcism");
        d.removeTrait(Traits.CURSE);
        h.assertTrue(Missions.phone(p) == 1 && Missions.phone(p) == 0, "Repeat call");
        for (int i = 1; i <= 60; i++) {
            d.tickCooldowns();
            Missions.tick(p, d);
            h.assertTrue((Missions.active(d) != null) == (i >= 50), "Assignment timing " + i);
        }
        d.setExp(27);
        h.assertTrue(Missions.cancel(p) == 1 && Missions.cancel(p) == 0 && d.exp() == 13, "Cancellation cost");
        h.assertTrue(d.cooldown("missionsCD") == 1200 && Missions.active(d) == null, "Cancel cooldown");
        d.setCounter(FIVE, 1);
        d.setCounter(CREDIT, 2);
        Missions.respawn(d);
        h.assertTrue(Missions.active(d) == null && d.counter(CREDIT) == 0 && d.exp() == 13
                && d.cooldown("missionsCD") == 30, "Respawn penalty");
        h.succeed();
    }

    @GameTest(template = "empty5", batch = "missionCredit")
    public static void nearestPerTagAndExactReward(GameTestHelper h) {
        var a = h.makeMockServerPlayerInLevel();
        var b = h.makeMockServerPlayerInLevel();
        var x = a.getData(CRBAttachments.SORCERER);
        var y = b.getData(CRBAttachments.SORCERER);
        x.markStarted();
        y.markStarted();
        x.setCounter(FIVE, 1);
        y.setCounter(FIVE, 1);
        var pos = new BlockPos(2, 1, 2);
        var fly = h.spawnWithNoFreeWill(Curses.type("flyhead"), pos);
        a.setPos(fly.position().add(74, 0, 0));
        b.setPos(fly.position().add(75, 0, 0));
        fly.kill();
        h.assertTrue(x.counter(CREDIT) == 1 && y.counter(CREDIT) == 0, "Nearest per tag");
        y.setCounter(FIVE, 0);
        y.setCounter(TEN, 1);
        h.spawnWithNoFreeWill(Curses.type("centipede_curse"), pos).kill();
        h.assertTrue(x.counter(CREDIT) == 1, "Grade 3 credit leaked beyond 30 blocks");
        for (int i = 0; i < 4; i++) h.spawnWithNoFreeWill(Curses.type("flyhead"), pos).kill();
        h.assertTrue(x.exp() == 20 && Missions.active(x) == null && x.counter(CREDIT) == 0, "Five hunt reward");
        h.assertTrue(y.counter(CREDIT) == 4 && y.exp() == 0, "Different tag at radius 75");
        h.spawnWithNoFreeWill(Curses.type("flyhead"), pos).kill();
        h.assertTrue(x.exp() == 20 && x.cooldown("missionsCD") == 1200, "Duplicate reward");
        h.succeed();
    }
}
