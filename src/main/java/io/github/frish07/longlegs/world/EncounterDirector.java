package io.github.frish07.longlegs.world;

import io.github.frish07.longlegs.config.ModConfig;
import io.github.frish07.longlegs.entity.EntityLongLegs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraft.world.WorldServer;

public final class EncounterDirector {
    @SubscribeEvent
    public void tick(TickEvent.WorldTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.world.isRemote
                || !(event.world instanceof WorldServer) || event.world.provider.getDimension() != 0
                || !ModConfig.enabled || event.world.getTotalWorldTime() % 100 != 0) return;
        WorldServer world = (WorldServer) event.world;
        if (!EncounterRules.mayAppear(world.getWorldTime())) return;
        EncounterSaveData data = EncounterSaveData.get(world);
        long now = world.getTotalWorldTime();
        for (EntityPlayer player : world.playerEntities) {
            if (!(player instanceof EntityPlayerMP) || player.isDead || player.isSpectator() || player.isCreative()) continue;
            long due = data.deadline(player.getUniqueID());
            if (due < 0 || EncounterRules.restoreDeadline(due, now, ModConfig.maxIntervalSeconds * 20L) < due) {
                schedule(world, data, player);
                continue;
            }
            if (now < due) continue;
            schedule(world, data, player);
            if (!world.canSeeSky(player.getPosition()) || world.rand.nextDouble() > ModConfig.spawnChance) continue;
            if (!world.getEntitiesWithinAABB(EntityLongLegs.class, player.getEntityBoundingBox().grow(160)).isEmpty()) continue;
            spawn(world, (EntityPlayerMP) player, false);
        }
    }

    public static void schedule(WorldServer world, EncounterSaveData data, EntityPlayer player) {
        data.schedule(player.getUniqueID(), EncounterRules.nextAttempt(world.getTotalWorldTime(),
                ModConfig.minIntervalSeconds, ModConfig.maxIntervalSeconds, world.rand.nextDouble()));
    }

    public static boolean spawn(WorldServer world, EntityPlayerMP player, boolean chase) {
        BlockPos pos = SpawnLocator.find(world, player, 32, 54, world.rand);
        if (pos == null) return false;
        EntityLongLegs watcher = new EntityLongLegs(world);
        watcher.setLocationAndAngles(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0, 0);
        watcher.watch(player, chase);
        if (!world.spawnEntity(watcher)) return false;
        schedule(world, EncounterSaveData.get(world), player);
        return true;
    }
}
