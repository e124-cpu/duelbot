package com.duelbot;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Gear presets that can be handed to a bot. */
public final class Kits {
    private static final Map<String, Consumer<BotEntity>> KITS = new LinkedHashMap<>();

    static {
        KITS.put("fists", b -> {});
        KITS.put("stone", b -> equip(b, Items.STONE_SWORD, null, null, null, null, null));
        KITS.put("iron", b -> equip(b, Items.IRON_SWORD,
                Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS, Items.SHIELD));
        KITS.put("diamond", b -> equip(b, Items.DIAMOND_SWORD,
                Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS, Items.SHIELD));
        KITS.put("netherite", b -> equip(b, Items.NETHERITE_SWORD,
                Items.NETHERITE_HELMET, Items.NETHERITE_CHESTPLATE, Items.NETHERITE_LEGGINGS, Items.NETHERITE_BOOTS, Items.SHIELD));
        KITS.put("axe", b -> equip(b, Items.DIAMOND_AXE,
                Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS, Items.SHIELD));
    }

    private Kits() {}

    public static Set<String> names() {
        return KITS.keySet();
    }

    /** @return false if the kit name is unknown */
    public static boolean apply(BotEntity bot, String name) {
        Consumer<BotEntity> kit = KITS.get(name.toLowerCase(Locale.ROOT));
        if (kit == null) return false;
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            bot.setItemSlot(slot, ItemStack.EMPTY);
        }
        kit.accept(bot);
        return true;
    }

    private static void equip(BotEntity b, Item weapon, Item head, Item chest, Item legs, Item feet, Item offhand) {
        set(b, EquipmentSlot.MAINHAND, weapon);
        set(b, EquipmentSlot.HEAD, head);
        set(b, EquipmentSlot.CHEST, chest);
        set(b, EquipmentSlot.LEGS, legs);
        set(b, EquipmentSlot.FEET, feet);
        set(b, EquipmentSlot.OFFHAND, offhand);
    }

    private static void set(BotEntity b, EquipmentSlot slot, Item item) {
        if (item != null) b.setItemSlot(slot, new ItemStack(item));
    }
}
