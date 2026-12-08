package com.duelbot;

import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;

@Mod(Duelbot.MODID)
public class Duelbot {
    public static final String MODID = "duelbot";

    public Duelbot(IEventBus modBus) {
        ModEntities.ENTITIES.register(modBus);
        ModItems.ITEMS.register(modBus);

        modBus.addListener(this::onAttributes);
        modBus.addListener(this::onCreativeTab);
        NeoForge.EVENT_BUS.addListener(this::onCommands);
    }

    private void onAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.BOT.get(), BotEntity.createAttributes().build());
    }

    private void onCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            event.accept(ModItems.BOT_SPAWN_EGG.get());
        }
    }

    private void onCommands(RegisterCommandsEvent event) {
        BotCommand.register(event.getDispatcher());
    }
}
