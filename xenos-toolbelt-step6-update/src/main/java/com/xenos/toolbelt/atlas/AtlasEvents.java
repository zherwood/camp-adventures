package com.xenos.toolbelt.atlas;

import com.xenos.toolbelt.XenosToolbelt;
import com.xenos.toolbelt.loadout.Loadouts;
import com.xenos.toolbelt.net.AtlasPayload;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * The atlas on the server. Once a second, a player with the atlas equipped notes any structure they are
 * standing in or near, and the client is told what to draw whenever that changes.
 */
@EventBusSubscriber(modid = XenosToolbelt.MODID)
public final class AtlasEvents {
    /** Structures the atlas does not record (very common or tiny ones). Packs can edit the tag. */
    private static final TagKey<Structure> IGNORE = TagKey.create(Registries.STRUCTURE,
            ResourceLocation.fromNamespaceAndPath(XenosToolbelt.MODID, "atlas_ignore"));
    /** Points around the player that are checked, so a structure is noticed a little before you are inside it. */
    private static final int[][] SAMPLES = {{0, 0}, {16, 0}, {-16, 0}, {0, 16}, {0, -16}};

    private record Sent(boolean enabled, ResourceLocation dimension) {}

    private static final Map<UUID, Sent> LAST = new HashMap<>();

    private AtlasEvents() {}

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 20 != 0) return;
        boolean enabled = Loadouts.hasPassive(player, "atlas_and_compass");
        boolean found = enabled && discover(player);

        ResourceLocation dimension = player.level().dimension().location();
        Sent now = new Sent(enabled, dimension);
        if (found || !now.equals(LAST.get(player.getUUID()))) {
            LAST.put(player.getUUID(), now);
            send(player, enabled, dimension);
        }
    }

    private static boolean discover(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        StructureManager manager = level.structureManager();
        Registry<Structure> registry = level.registryAccess().registryOrThrow(Registries.STRUCTURE);
        Atlas atlas = player.getData(XenosToolbelt.ATLAS.get());
        boolean found = false;
        for (int[] offset : SAMPLES) {
            BlockPos sample = player.blockPosition().offset(offset[0], 0, offset[1]);
            if (!level.isLoaded(sample) || !manager.hasAnyStructureAt(sample)) continue;
            for (Structure structure : manager.getAllStructuresAt(sample).keySet()) {
                ResourceLocation key = registry.getKey(structure);
                if (key == null || registry.wrapAsHolder(structure).is(IGNORE)) continue;
                StructureStart start = manager.getStructureAt(sample, structure);
                if (!start.isValid()) continue;
                BlockPos centre = start.getBoundingBox().getCenter();
                AtlasCategory category = AtlasCategory.of(key);
                if (atlas.add(new Atlas.Entry(key, category.ordinal(), centre.getX(), centre.getZ(), level.dimension().location()))) {
                    found = true;
                    player.displayClientMessage(Component.translatable("msg.xenostoolbelt.atlas.marked", Component.translatable(category.langKey())), true);
                }
            }
        }
        return found;
    }

    private static void send(ServerPlayer player, boolean enabled, ResourceLocation dimension) {
        List<AtlasPayload.Mark> marks = new ArrayList<>();
        if (enabled) {
            for (Atlas.Entry e : player.getData(XenosToolbelt.ATLAS.get()).entries()) {
                if (e.dimension().equals(dimension)) marks.add(new AtlasPayload.Mark(e.category(), e.x(), e.z()));
            }
        }
        PacketDistributor.sendToPlayer(player, new AtlasPayload(enabled, dimension, marks));
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        LAST.remove(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        LAST.clear();
    }
}
