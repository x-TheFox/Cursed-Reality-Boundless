package io.github.xthefox.crb.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import io.github.xthefox.crb.progression.Progression;
import io.github.xthefox.crb.progression.Missions;
import com.mojang.brigadier.tree.LiteralCommandNode;
import io.github.xthefox.crb.CRB;
import io.github.xthefox.crb.ability.Ability;
import io.github.xthefox.crb.ability.Tri;
import io.github.xthefox.crb.core.CRBConfig;
import io.github.xthefox.crb.core.CRBRegistries;
import io.github.xthefox.crb.data.CRBAttachments;
import io.github.xthefox.crb.data.SorcererData;
import io.github.xthefox.crb.net.CRBNetwork;
import io.github.xthefox.crb.net.RosterPayload;
import io.github.xthefox.crb.progression.TechniqueOwners;
import io.github.xthefox.crb.progression.kit.Kit;
import io.github.xthefox.crb.progression.kit.KitApplier;
import io.github.xthefox.crb.progression.kit.KitManager;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Map;
import java.util.stream.Stream;

/** First-use preview, separate from privileged kit grants. */
public final class PlayerCommands {
    private PlayerCommands() {}

    static void register(CommandDispatcher<CommandSourceStack> dispatcher, LiteralCommandNode<CommandSourceStack> admin) {
        var invest = Commands.literal("invest");
        for (var stat : Progression.Stat.values()) {
            invest.then(Commands.literal(stat.key())
                    .then(Commands.argument("points", IntegerArgumentType.integer(1))
                            .executes(c -> Progression.invest(c.getSource().getPlayerOrException(), stat,
                                    IntegerArgumentType.getInteger(c, "points")))));
        }
        dispatcher.register(Commands.literal("jjk")
                .then(invest)
                .then(Commands.literal("mission").executes(c -> Missions.phone(c.getSource().getPlayerOrException()))
                        .then(Commands.literal("cancel").executes(c -> Missions.cancel(c.getSource().getPlayerOrException()))))
                .then(Commands.literal("stats").executes(c -> Progression.open(c.getSource().getPlayerOrException())))
                .executes(c -> help(c.getSource().getPlayerOrException()))
                .then(Commands.literal("help").executes(c -> help(c.getSource().getPlayerOrException())))
                .then(Commands.literal("start").executes(c -> menu(c.getSource().getPlayerOrException()))
                        .then(Commands.argument("kit", ResourceLocationArgument.id())
                                .suggests((c, b) -> SharedSuggestionProvider.suggestResource(choices().map(Map.Entry::getKey), b))
                                .executes(c -> choose(c.getSource().getPlayerOrException(),
                                        ResourceLocationArgument.getId(c, "kit")))))
                .then(Commands.literal("state").executes(c -> state(c.getSource().getPlayerOrException())))
                .then(Commands.literal("skills").executes(c -> skills(c.getSource().getPlayerOrException())))
                .then(Commands.literal("admin").requires(s -> s.hasPermission(2)).redirect(admin)));
    }

    public static void welcome(ServerPlayer player) {
        if (!CRBConfig.SERVER.starterKits.get() || player.getData(CRBAttachments.SORCERER).started()) return;
        player.sendSystemMessage(Component.literal("Cursed Reality  •  Choose a character  [H]")
                .withStyle(s -> s.withColor(ChatFormatting.AQUA)
                        .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/jjk start"))));
    }

    private static Stream<Map.Entry<ResourceLocation, Kit>> choices() {
        return KitManager.INSTANCE.all().entrySet().stream().filter(e -> eligible(e.getKey(), e.getValue()))
                .sorted(Comparator.comparing(e -> e.getValue().display()));
    }

    private static boolean eligible(ResourceLocation id, Kit kit) {
        return id.getNamespace().equals(CRB.MOD_ID) && STARTERS.contains(id.getPath())
                && kit.technique().filter(CRBRegistries.TECHNIQUES::containsKey)
                .map(t -> !CRBRegistries.technique(t).abilities().isEmpty()).orElse(false);
    }

    // Do not hand out arbitrary administrator kits from other datapacks.
    private static final java.util.Set<String> STARTERS = java.util.Set.of(
            "gojo", "gojo_student", "hakari", "higuruma", "inumaki", "jogo", "kashimo", "mahito", "maki",
            "megumi", "sukuna", "sukuna_heian", "todo", "toji", "yuji", "finger_bearer", "dabura",
            "absorption", "pain_killer", "delusional");

    private static boolean canStart(ServerPlayer p) {
        return CRBConfig.SERVER.starterKits.get() && p.isAlive() && !p.isSpectator()
                && !p.getData(CRBAttachments.SORCERER).started();
    }

    private static int menu(ServerPlayer p) {
        if (!CRBNetwork.canReceive(p, RosterPayload.TYPE)) return 0;
        var owners = TechniqueOwners.get(p.server);
        boolean allowed = canStart(p);
        var cards = choices().map(e -> {
            Kit k = e.getValue();
            boolean available = allowed && KitApplier.claimsOf(k).stream().allMatch(id -> owners.available(id, p.getUUID()));
            return new RosterPayload.Card(e.getKey(), k.technique().orElseThrow(), k.display(),
                    k.stats().getOrDefault("energy_cap", SorcererData.DEFAULT_ENERGY_CAP), available);
        }).toList();
        PacketDistributor.sendToPlayer(p, new RosterPayload(cards));
        return 1;
    }

    public static int choose(ServerPlayer p, ResourceLocation raw) {
        var id = raw.getNamespace().equals("minecraft") ? CRB.id(raw.getPath()) : raw;
        var kit = KitManager.INSTANCE.get(id).filter(k -> eligible(id, k));
        if (kit.isEmpty() || !canStart(p)) {
            p.sendSystemMessage(Component.literal("Character unavailable. Use /jjk state to check your current character.")
                    .withStyle(ChatFormatting.RED));
            return 0;
        }
        var result = KitApplier.apply(p, kit.get(), false);
        result.messages().forEach(p::sendSystemMessage);
        if (!result.success()) return 0;
        CRBNetwork.syncSorcerer(p);
        return help(p);
    }

    private static int help(ServerPlayer p) {
        p.sendSystemMessage(Component.literal("Cursed Reality  •  /jjk start   /jjk skills   /jjk state   /jjk stats   /jjk mission")
                .withStyle(ChatFormatting.AQUA));
        p.sendSystemMessage(Component.literal("Grave accent toggles combat. Use 1–5 to cast, 6 for your domain and H for pages."));
        p.sendSystemMessage(Component.literal("Left Alt dashes, V evades, R uses a style art. C casts Simple Domain. Shift+C heals if learned."));
        return 1;
    }

    private static int state(ServerPlayer p) {
        var d = p.getData(CRBAttachments.SORCERER);
        p.sendSystemMessage(Component.literal(d.technique().getPath() + "  •  " + d.grade().serializedName()
                + "  •  " + d.energy() + "/" + d.energyCap() + " CE  •  " + d.forms() + " forms"));
        p.sendSystemMessage(Component.literal("Level " + d.level() + "  •  " + d.exp() + "/" +
                Progression.required(d.level()) + " XP  •  " + d.investPoints() + " points  •  /jjk stats"));
        return 1;
    }

    private static int skills(ServerPlayer p) {
        var d = p.getData(CRBAttachments.SORCERER);
        if (!d.hasTechnique()) return menu(p);
        var tech = CRBRegistries.technique(d.technique());
        for (int i = 0; i < tech.abilities().size(); i++)
            describe(p, "P" + (i / 5 + 1) + "  " + (i % 5 + 1), tech.abilities().get(i));
        tech.domain().ifPresent(a -> describe(p, "6", a));
        return 1;
    }

    private static void describe(ServerPlayer p, String key, Ability a) {
        for (var v : a.variants()) {
            var keys = new ArrayList<String>();
            if (v.sneak() == Tri.YES) keys.add("Shift");
            if (v.sprint() == Tri.YES) keys.add("Sprint");
            if (v.back() == Tri.YES) keys.add("Back");
            if (v.airborne() == Tri.YES) keys.add(v.jumpHeld() == Tri.NO ? "Falling" : "Air");
            if (v.jumpHeld() == Tri.YES) keys.add("Jump");
            if (v.lookDown() == Tri.YES) keys.add("Look down");
            if (v.lookUp() == Tri.YES) keys.add("Look up");
            keys.add(key);
            p.sendSystemMessage(Component.literal(String.join(" + ", keys) + "  ").withStyle(ChatFormatting.AQUA)
                    .append(Component.translatable(v.nameKey()).withStyle(ChatFormatting.WHITE))
                    .append(Component.literal("  " + v.energyCost() + " CE").withStyle(ChatFormatting.GRAY)));
        }
    }
}
