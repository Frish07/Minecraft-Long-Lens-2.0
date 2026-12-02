package io.github.frish07.longlegs.world;

import java.util.UUID;
import net.minecraft.nbt.NBTTagCompound;
import org.junit.Test;
import static org.junit.Assert.*;

public class EncounterSaveDataTest {
    @Test public void cooldownsSurviveSaveAndReloadForMultiplePlayers() {
        UUID first = UUID.fromString("00000000-0000-0000-0000-000000000001");
        UUID second = UUID.fromString("00000000-0000-0000-0000-000000000002");
        EncounterSaveData original = new EncounterSaveData();
        original.schedule(first, 40000);
        original.schedule(second, 52000);
        EncounterSaveData restored = new EncounterSaveData();
        restored.readFromNBT(original.writeToNBT(new NBTTagCompound()));
        assertEquals(40000, restored.deadline(first));
        assertEquals(52000, restored.deadline(second));
        assertEquals(-1, restored.deadline(UUID.randomUUID()));
    }
}
