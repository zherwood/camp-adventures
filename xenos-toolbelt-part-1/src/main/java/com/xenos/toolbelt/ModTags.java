package com.xenos.toolbelt;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

public final class ModTags {
    /** Blocks that count as camp pieces when inside the campfire's light. Packs can add to it. */
    public static final TagKey<Block> CAMP_PIECES = block("camp_pieces");
    public static final TagKey<Block> TENTS = block("tents");

    private ModTags() {}

    private static TagKey<Block> block(String name) {
        return TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(XenosToolbelt.MODID, name));
    }
}
