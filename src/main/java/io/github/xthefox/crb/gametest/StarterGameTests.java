package io.github.xthefox.crb.gametest;

import io.github.xthefox.crb.CRB;
import io.github.xthefox.crb.command.PlayerCommands;
import io.github.xthefox.crb.data.CRBAttachments;
import io.github.xthefox.crb.data.SorcererData;
import io.github.xthefox.crb.progression.kit.KitManager;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(CRB.MOD_ID)
@PrefixGameTestTemplate(false)
public final class StarterGameTests {
    private StarterGameTests() {}

    @GameTest(template = "empty5")
    public static void completeKitInventory(GameTestHelper h) {
        var registry = BuiltInRegistries.ITEM;
        h.assertTrue(registry.keySet().stream().filter(id -> id.getNamespace().equals(CRB.MOD_ID)).count() == 242,
                "Wrong item count");
        for (var kit : KitManager.INSTANCE.all().values()) {
            for (var item : kit.items()) h.assertTrue(registry.get(item.id()) != Items.AIR, item.id().toString());
        }
        h.assertTrue(registry.get(CRB.id("gojo_cloak")) instanceof ArmorItem, "Cloak cannot be equipped");
        h.assertTrue(registry.get(CRB.id("sukuna_finger")).getDefaultInstance().getMaxStackSize() == 20, "Finger stack");
        h.succeed();
    }

    @GameTest(template = "empty5", batch = "starter")
    public static void firstKitCannotBeRepeatedOrStolen(GameTestHelper h) {
        var one = h.makeMockServerPlayerInLevel();
        var two = h.makeMockServerPlayerInLevel();
        var id = CRB.id("gojo");
        h.assertTrue(PlayerCommands.choose(one, CRB.id("unknown")) == 0, "Unknown kit allowed");
        h.assertTrue(PlayerCommands.choose(one, id) == 1, "First choice refused");
        h.assertTrue(one.getMaxHealth() == 320f && one.getHealth() == one.getMaxHealth(),
                "Starter endurance or health was not initialized");
        h.assertTrue(PlayerCommands.choose(one, CRB.id("jogo")) == 0, "Second choice allowed");
        h.assertTrue(PlayerCommands.choose(two, id) == 0, "Stolen technique");
        var first = one.getData(CRBAttachments.SORCERER);
        h.assertTrue(first.technique().equals(CRB.id("limitless")), "Changed technique after rejection");
        h.assertTrue(one.getInventory().countItem(BuiltInRegistries.ITEM.get(CRB.id("gojo_cloak"))) == 1,
                "Missing starter clothing");
        var copy = new SorcererData();
        copy.deserializeNBT(one.registryAccess(), first.serializeNBT(one.registryAccess()));
        copy.clearTechnique();
        h.assertTrue(copy.started(), "Reconnect or losing a technique restored the claim");
        h.succeed();
    }
}
