package io.github.frish07.longlegs.world;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.WorldServer;
import net.minecraft.world.storage.WorldSavedData;

public final class EncounterSaveData extends WorldSavedData {
    public static final String NAME = "longlegs_encounters";
    private final Map<UUID, Long> deadlines = new HashMap<>();

    public EncounterSaveData() { super(NAME); }
    public EncounterSaveData(String name) { super(name); }

    public static EncounterSaveData get(WorldServer world) {
        EncounterSaveData data = (EncounterSaveData) world.getMapStorage().getOrLoadData(EncounterSaveData.class, NAME);
        if (data == null) {
            data = new EncounterSaveData();
            world.getMapStorage().setData(NAME, data);
        }
        return data;
    }

    public long deadline(UUID player) { return deadlines.getOrDefault(player, -1L); }
    public void schedule(UUID player, long tick) {
        deadlines.put(player, tick);
        markDirty();
    }

    @Override public void readFromNBT(NBTTagCompound nbt) {
        deadlines.clear();
        NBTTagList list = nbt.getTagList("Players", 10);
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound entry = list.getCompoundTagAt(i);
            if (entry.hasUniqueId("Player")) deadlines.put(entry.getUniqueId("Player"), entry.getLong("NextAttempt"));
        }
    }

    @Override public NBTTagCompound writeToNBT(NBTTagCompound nbt) {
        NBTTagList list = new NBTTagList();
        deadlines.forEach((id, tick) -> {
            NBTTagCompound entry = new NBTTagCompound();
            entry.setUniqueId("Player", id);
            entry.setLong("NextAttempt", tick);
            list.appendTag(entry);
        });
        nbt.setTag("Players", list);
        return nbt;
    }
}
