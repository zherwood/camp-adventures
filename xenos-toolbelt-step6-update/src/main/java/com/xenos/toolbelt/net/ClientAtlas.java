package com.xenos.toolbelt.net;

import net.minecraft.resources.ResourceLocation;

import java.util.List;

/** What the client was last told about its atlas. Plain data, so it is safe to load anywhere; only the HUD (client-only) reads it. */
public final class ClientAtlas {
    private static volatile boolean enabled;
    private static volatile ResourceLocation dimension;
    private static volatile List<AtlasPayload.Mark> marks = List.of();

    private ClientAtlas() {}

    public static void set(AtlasPayload payload) {
        enabled = payload.enabled();
        dimension = payload.dimension();
        marks = List.copyOf(payload.marks());
    }

    public static void clear() {
        enabled = false;
        dimension = null;
        marks = List.of();
    }

    public static boolean enabled() { return enabled; }

    public static ResourceLocation dimension() { return dimension; }

    public static List<AtlasPayload.Mark> marks() { return marks; }
}
