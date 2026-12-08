package com.duelbot;

import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Duelbot.MODID);

    public static final DeferredItem<DeferredSpawnEggItem> BOT_SPAWN_EGG = ITEMS.register("bot_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.BOT, 0x3B3B3B, 0xD33F3F, new Item.Properties()));

    private ModItems() {}
}
