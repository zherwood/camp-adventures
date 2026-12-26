package com.xenos.toolbelt;

import com.xenos.toolbelt.command.ToolbeltCommands;
import com.xenos.toolbelt.gear.GearManager;
import com.xenos.toolbelt.loadout.Loadouts;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

@EventBusSubscriber(modid = XenosToolbelt.MODID)
public final class ModEvents {
    private ModEvents() {}

    @SubscribeEvent
    public static void onReloadListeners(AddReloadListenerEvent event) {
        event.addListener(GearManager.INSTANCE);
    }

    @SubscribeEvent
    public static void onCommands(RegisterCommandsEvent event) {
        ToolbeltCommands.register(event.getDispatcher());
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        Loadouts.giveStarters(event.getEntity());
    }
}
