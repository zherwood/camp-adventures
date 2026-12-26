package com.xenos.toolbelt.loadout;

import com.xenos.toolbelt.XenosToolbelt;
import com.xenos.toolbelt.gear.GearManager;
import net.minecraft.world.entity.player.Player;

public final class Loadouts {
    private Loadouts() {}

    public static Loadout of(Player player) {
        return player.getData(XenosToolbelt.LOADOUT.get());
    }

    /** Hands out any starter gear the player has not been given yet. */
    public static void giveStarters(Player player) {
        of(player).grantStarters(GearManager.INSTANCE.all());
    }
}
