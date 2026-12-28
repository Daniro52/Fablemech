package com.fablemech.progress;

import com.fablemech.Fablemech;
import com.fablemech.book.FableBookDef;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Per-player discoveries (motifs, tales, flags) of the Book of Wonders, saved in the overworld's data storage.
 */
public final class FableProgressData extends SavedData {
    public static final String DATA_NAME = Fablemech.MOD_ID + "_progress";

    public static final class PlayerProgress {
        public final Set<String> motifs = new HashSet<>();
        public final Set<String> tales = new HashSet<>();
        public final Set<String> flags = new HashSet<>();
    }

    private final Map<UUID, PlayerProgress> players = new HashMap<>();

    private FableProgressData() {
    }

    public static SavedData.Factory<FableProgressData> factory() {
        return new SavedData.Factory<>(FableProgressData::new, FableProgressData::load, null);
    }

    public static FableProgressData get(ServerLevel level) {
        return level.getServer().overworld().getDataStorage().computeIfAbsent(factory(), DATA_NAME);
    }

    public PlayerProgress getProgress(UUID uuid) {
        return players.computeIfAbsent(uuid, id -> new PlayerProgress());
    }

    // ---------------------------------------------------------------------
    // Grants
    // ---------------------------------------------------------------------

    /**
     * Grants a motif once: records it, hands the motif item to the player and plays a chime.
     *
     * @return true if the motif was new
     */
    public static boolean grantMotif(ServerPlayer player, String motifId) {
        FableProgressData data = get(player.serverLevel());
        PlayerProgress progress = data.getProgress(player.getUUID());
        if (!progress.motifs.add(motifId)) {
            return false;
        }
        data.setDirty();
        FableAdvancements.onMotif(player, motifId);

        FableBookDef.MotifDef def = FableBookDef.get().findMotif(motifId);
        if (def != null) {
            ItemStack stack = FableBookDef.get().stackFor(def.item());
            if (!stack.isEmpty()) {
                if (!player.addItem(stack)) {
                    player.drop(stack, false);
                }
                player.displayClientMessage(Component.translatable("message.fablemech.motif_found",
                        Component.translatable(def.titleKey())), false);
            }
        }
        player.playNotifySound(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 0.7F, 1.0F);
        return true;
    }

    /**
     * Grants a story flag (e.g. "garden" when the player builds a Garden Automaton).
     */
    public static boolean grantFlag(ServerPlayer player, String flag) {
        FableProgressData data = get(player.serverLevel());
        if (data.getProgress(player.getUUID()).flags.add(flag)) {
            data.setDirty();
            FableAdvancements.onFlag(player, flag);
            return true;
        }
        return false;
    }

    /**
     * Records a tale as woven by the player (called when the player takes the tale from the Story Spinner).
     */
    public static boolean recordTale(ServerPlayer player, String taleId) {
        FableProgressData data = get(player.serverLevel());
        PlayerProgress progress = data.getProgress(player.getUUID());
        if (!progress.tales.add(taleId)) {
            return false;
        }
        data.setDirty();
        FableAdvancements.onTale(player, taleId);
        FableBookDef.TaleDef def = FableBookDef.get().findTale(taleId);
        if (def != null) {
            player.displayClientMessage(Component.translatable("message.fablemech.tale_woven",
                    Component.translatable(def.titleKey())), false);
        }
        player.playNotifySound(SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.5F, 1.4F);
        return true;
    }

    // ---------------------------------------------------------------------
    // Saving / loading
    // ---------------------------------------------------------------------

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        for (Map.Entry<UUID, PlayerProgress> entry : players.entrySet()) {
            CompoundTag playerTag = new CompoundTag();
            playerTag.putUUID("UUID", entry.getKey());
            playerTag.put("Motifs", stringList(entry.getValue().motifs));
            playerTag.put("Tales", stringList(entry.getValue().tales));
            playerTag.put("Flags", stringList(entry.getValue().flags));
            list.add(playerTag);
        }
        tag.put("Players", list);
        return tag;
    }

    private static ListTag stringList(Set<String> values) {
        ListTag list = new ListTag();
        for (String value : values) {
            list.add(StringTag.valueOf(value));
        }
        return list;
    }

    private static void readStrings(CompoundTag tag, String key, Set<String> target) {
        ListTag list = tag.getList(key, Tag.TAG_STRING);
        for (int i = 0; i < list.size(); i++) {
            target.add(list.getString(i));
        }
    }

    private static FableProgressData load(CompoundTag tag, HolderLookup.Provider registries) {
        FableProgressData data = new FableProgressData();
        ListTag list = tag.getList("Players", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag playerTag = list.getCompound(i);
            if (!playerTag.hasUUID("UUID")) {
                continue;
            }
            PlayerProgress progress = new PlayerProgress();
            readStrings(playerTag, "Motifs", progress.motifs);
            readStrings(playerTag, "Tales", progress.tales);
            readStrings(playerTag, "Flags", progress.flags);
            data.players.put(playerTag.getUUID("UUID"), progress);
        }
        return data;
    }
}
