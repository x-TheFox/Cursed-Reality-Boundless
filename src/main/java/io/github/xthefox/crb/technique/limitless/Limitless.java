package io.github.xthefox.crb.technique.limitless;

import io.github.xthefox.crb.CRB;
import io.github.xthefox.crb.ability.Ability;
import io.github.xthefox.crb.ability.AbilityService;
import io.github.xthefox.crb.ability.Tri;
import io.github.xthefox.crb.ability.Variant;
import io.github.xthefox.crb.combat.Infinity;
import io.github.xthefox.crb.combat.TargetTags;
import io.github.xthefox.crb.core.CRBConfig;
import io.github.xthefox.crb.core.CRBRegistries;
import io.github.xthefox.crb.data.CRBAttachments;
import io.github.xthefox.crb.technique.AbilityBook;

import java.util.ArrayList;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

/**
 * Limitless (Satoru Gojo), from JJA's {@code limitless/limitless_click}: five technique keys with
 * every variant in JJA's gate order, plus the Blue Teleport upgrade (GJ4).
 *
 * <p>JJA's look tags are easy to misread: {@code uplook} is set whenever the player is <i>not</i>
 * looking more than 75° down, so "look-up" variants in the research tables are the normal ones
 * and {@code !uplook} variants need the player to look at the ground. {@code lookingup} is a real
 * look straight up (pitch past −80°).
 *
 * <p>Left out on purpose: JJA's two joke items in this kit ({@code ds:jfk_technique},
 * {@code ds:glocks_technique}), which reference real-world shootings.
 */
public final class Limitless {
    public static final ResourceLocation BLUE_TELEPORT_UNLOCK = CRB.id("blue_teleport");

    private Limitless() {}

    static String move(String path) {
        return "limitless/" + path;
    }

    static ResourceLocation icon(String item) {
        return CRB.id("textures/items/" + item + ".png");
    }

    public static void init() {
        var book = AbilityBook.chapters().get("limitless");
        var keys = new ArrayList<>(book.keys());
        keys.add(blueTeleport());
        CRBRegistries.LIMITLESS.get().define(keys, book.domain());
        LimitlessMoves.register();
        LimitlessProjectiles.register();

        // JJA tags every Limitless user `limitless`; its pulls and blasts skip them. Here that is "Infinity is up".
        TargetTags.register((t, tag) -> tag.equals("infinity") || tag.equals("limitless") ? Infinity.active(t) : null);

        AbilityService.registerOverride((player, ability, mods) -> {
            if (ability.id().equals("blue_teleport") && !CRBConfig.SERVER.gojoOverpowered.get()) {
                player.displayClientMessage(Component.translatable("crb.ability.disabled").withStyle(ChatFormatting.RED), true);
                return true;
            }
            // Infinity key, plain press: switch Infinity off while it is up, or back on if passive Infinity was switched off
            if (!ability.id().equals("limitless1") || mods.sneak() || mods.airborne()) return false;
            if (Infinity.toggleOff(player)) return true;
            var state = player.getData(CRBAttachments.COMBAT);
            if (state.infinitySuppressed()) {
                state.suppressInfinity(false);
                player.displayClientMessage(Component.translatable("crb.infinity.on").withStyle(ChatFormatting.AQUA), true);
                return true;
            }
            return false;
        });
    }

    /** GJ4: canon teleportation through Blue's attraction. 3 s cooldown, line of sight only. */
    static Ability blueTeleport() {
        String unlock = BLUE_TELEPORT_UNLOCK.toString();
        return new Ability("blue_teleport", "ability.crb.blue_teleport", 4, List.of(
                Variant.builder("gj4b", move("blue_teleport_behind")).name("move.crb.blue_teleport_behind")
                        .sneak(Tri.YES).airborne(Tri.ANY).requires(unlock).energy(30).cooldown("blue_teleport", 60).duration(6).build(),
                Variant.builder("gj4c", move("blue_teleport_chain")).name("move.crb.blue_teleport_chain")
                        .airborne(Tri.YES).requires(unlock).energy(45).cooldown("blue_teleport", 60).duration(20).build(),
                Variant.builder("gj4", move("blue_teleport")).name("ability.crb.blue_teleport")
                        .requires(unlock).energy(20).cooldown("blue_teleport", 60).duration(6).build()
        ), icon("limitless4"));
    }
}
