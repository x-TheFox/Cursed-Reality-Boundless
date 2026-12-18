package io.github.xthefox.crb.item;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import io.github.xthefox.crb.CRB;
import io.github.xthefox.crb.ability.AbilityService;
import io.github.xthefox.crb.ability.Modifiers;
import io.github.xthefox.crb.core.CRBRegistries;
import io.github.xthefox.crb.data.CRBAttachments;
import io.github.xthefox.crb.net.MovePayloads;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.io.InputStreamReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;
import java.util.TreeMap;

/** JJA BP/items, compiled by tools/jja/items.py with the matching RP inventory models. */
public final class PackItems {
    private record Entry(int stack, int durability, int damage, String slot, int armor, boolean foil,
                         List<String> notes) {}
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(CRB.MOD_ID);
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, CRB.MOD_ID);

    private PackItems() {}

    public static void register(IEventBus bus) {
        try (var in = Objects.requireNonNull(PackItems.class.getResourceAsStream("/data/crb/items.json"))) {
            TreeMap<String, Entry> entries = new Gson().fromJson(new InputStreamReader(in, StandardCharsets.UTF_8),
                    new TypeToken<TreeMap<String, Entry>>() {}.getType());
            entries.forEach((key, spec) -> ITEMS.register(key, () -> create(key, spec)));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        TABS.register("inventory", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.crb"))
                .icon(() -> new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(CRB.id("sukuna_finger"))))
                .displayItems((params, out) -> ITEMS.getEntries().forEach(i -> out.accept(i.get()))).build());
        ITEMS.register(bus);
        TABS.register(bus);
    }

    private static Item create(String key, Entry e) {
        var props = new Item.Properties().stacksTo(e.stack());
        if (e.foil()) props.component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
        if (e.durability() > 0) props.durability(e.durability());
        if (!e.slot().isBlank()) {
            var type = switch (e.slot()) {
                case "head" -> ArmorItem.Type.HELMET;
                case "chest" -> ArmorItem.Type.CHESTPLATE;
                case "legs" -> ArmorItem.Type.LEGGINGS;
                default -> throw new IllegalArgumentException(key + " has unknown equipment slot");
            };
            var bonus = new AttributeModifier(CRB.id("armor/" + e.slot()), e.armor(), AttributeModifier.Operation.ADD_VALUE);
            props.attributes(ItemAttributeModifiers.builder().add(Attributes.ARMOR, bonus,
                    EquipmentSlotGroup.bySlot(type.getSlot())).build());
            return new ArmorItem(ArmorMaterials.LEATHER, type, props);
        }
        if (e.damage() > 0) {
            props.attributes(ItemAttributeModifiers.builder().add(Attributes.ATTACK_DAMAGE,
                    new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, e.damage(), AttributeModifier.Operation.ADD_VALUE),
                    EquipmentSlotGroup.MAINHAND).build());
        }
        return new PackItem(key, e, props);
    }

    private static final class PackItem extends Item {
        private final String key;
        private final Entry entry;

        PackItem(String key, Entry entry, Properties properties) {
            super(properties);
            this.key = key;
            this.entry = entry;
        }

        @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            var stack = player.getItemInHand(hand);
            if (key.equals("phone")) {
                if (player instanceof ServerPlayer server) io.github.xthefox.crb.progression.Missions.phone(server);
                return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
            }
            if (key.equals("stats_book")) {
                if (player instanceof ServerPlayer server) io.github.xthefox.crb.progression.Progression.open(server);
                return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
            }
            var data = player.getData(CRBAttachments.SORCERER);
            int page = 0, slot = -1;
            if (key.equals("cursedenergy")) slot = AbilityService.CE_ART_KEY;
            else if (data.hasTechnique()) {
                var tech = CRBRegistries.technique(data.technique());
                if (tech.domain().filter(a -> a.id().equals(key)).isPresent()) slot = AbilityService.DOMAIN_KEY;
                for (int i = 0; i < tech.abilities().size(); i++) {
                    if (tech.abilities().get(i).id().equals(key)) {
                        page = i / 5;
                        slot = i % 5;
                        break;
                    }
                }
            }
            if (slot < 0) return InteractionResultHolder.pass(stack);
            if (player instanceof ServerPlayer p) {
                var mods = Modifiers.fromPitch(p.isShiftKeyDown(), !p.onGround(), p.getXRot())
                        .withMovement(p.isSprinting(), false, p.getDeltaMovement().y > 0);
                AbilityService.handle(p, new MovePayloads.AbilityInput(page, slot, mods.toBits()));
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }

        @Override public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines,
                                              TooltipFlag flag) {
            if (!entry.notes().isEmpty()) {
                lines.add(Component.literal("JJA source notes").withStyle(ChatFormatting.DARK_AQUA));
                for (String line : entry.notes()) lines.add(Component.literal(line).withStyle(ChatFormatting.GRAY));
            }
        }
    }
}
