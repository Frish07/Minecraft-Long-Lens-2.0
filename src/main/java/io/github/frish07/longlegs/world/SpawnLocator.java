package io.github.frish07.longlegs.world;

import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public final class SpawnLocator {
    private SpawnLocator() { }

    @Nullable
    public static BlockPos find(World world, EntityPlayer player, double min, double max, Random random) {
        for (int attempt = 0; attempt < 40; attempt++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double radius = min + random.nextDouble() * (max - min);
            BlockPos column = new BlockPos(player.posX + Math.cos(angle) * radius, 0,
                    player.posZ + Math.sin(angle) * radius);
            if (!world.isBlockLoaded(column)) continue;
            BlockPos feet = world.getHeight(column);
            if (Math.abs(feet.getY() - player.posY) > 16 || feet.getY() < 2 || feet.getY() > 250) continue;
            if (!world.getWorldBorder().contains(feet) || !world.isBlockLoaded(feet.up(4))) continue;
            if (!world.getBlockState(feet.down()).isFullCube()) continue;
            AxisAlignedBB box = new AxisAlignedBB(feet.getX() + 0.16, feet.getY(), feet.getZ() + 0.16,
                    feet.getX() + 0.84, feet.getY() + 4.0, feet.getZ() + 0.84);
            if (!world.getCollisionBoxes(null, box).isEmpty() || world.containsAnyLiquid(box)) continue;
            if (!world.checkNoEntityCollision(box)) continue;
            Vec3d eye = new Vec3d(feet.getX() + 0.5, feet.getY() + 3.65, feet.getZ() + 0.5);
            // A watcher should be discoverable across a clearing, not hidden behind terrain.
            if (world.rayTraceBlocks(player.getPositionEyes(1), eye, false, true, false) != null) continue;
            return feet;
        }
        return null;
    }
}
