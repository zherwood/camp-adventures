package com.xenos.toolbelt.atlas;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** The structures a player has found with the atlas equipped. Kept on the player, across death. */
public final class Atlas {
    /** One place: what it is, where its centre is, and in which dimension. */
    public record Entry(ResourceLocation structure, int category, int x, int z, ResourceLocation dimension) {
        public static final Codec<Entry> CODEC = RecordCodecBuilder.create(i -> i.group(
                ResourceLocation.CODEC.fieldOf("structure").forGetter(Entry::structure),
                Codec.INT.fieldOf("category").forGetter(Entry::category),
                Codec.INT.fieldOf("x").forGetter(Entry::x),
                Codec.INT.fieldOf("z").forGetter(Entry::z),
                ResourceLocation.CODEC.fieldOf("dimension").forGetter(Entry::dimension)
        ).apply(i, Entry::new));
    }

    public static final Codec<Atlas> CODEC = Entry.CODEC.listOf().xmap(Atlas::new, a -> a.entries);

    private final List<Entry> entries = new ArrayList<>();

    public Atlas() {}

    private Atlas(List<Entry> entries) { this.entries.addAll(entries); }

    public List<Entry> entries() { return Collections.unmodifiableList(entries); }

    /** @return true if it was new */
    public boolean add(Entry entry) {
        if (entries.contains(entry)) return false;
        entries.add(entry);
        return true;
    }
}
