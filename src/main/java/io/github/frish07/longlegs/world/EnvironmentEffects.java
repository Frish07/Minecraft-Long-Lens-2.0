package io.github.frish07.longlegs.world;

import io.github.frish07.longlegs.config.ModConfig;
import io.github.frish07.longlegs.entity.EntityLongLegs;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.BlockStandingSign;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.WorldServer;
import net.minecraftforge.event.ForgeEventFactory;

public final class EnvironmentEffects {
    private EnvironmentEffects() { }

    public static void apply(WorldServer world, EntityLongLegs watcher, EntityPlayerMP player) {
        if (!ForgeEventFactory.getMobGriefingEvent(world, watcher)) return;
        BlockPos origin = watcher.getPosition();
        if (ModConfig.anomalies) {
            // Strict budgets keep a passing encounter from clearing an entire forest or lake.
            for (int i = 0; i < 50; i++) {
                BlockPos pos = origin.add(world.rand.nextInt(13) - 6, world.rand.nextInt(10) - 2, world.rand.nextInt(13) - 6);
                if (!world.isBlockLoaded(pos)) continue;
                IBlockState state = world.getBlockState(pos);
                if (state.getMaterial() == Material.LEAVES && watcher.getLeavesRemoved() < 18 && world.rand.nextBoolean()) {
                    world.setBlockToAir(pos);
                    watcher.countLeaf();
                } else if (state.getMaterial() == Material.WATER && state.getBlock() instanceof BlockLiquid
                        && state.getValue(BlockLiquid.LEVEL) == 0 && world.isAirBlock(pos.up())
                        && world.canSeeSky(pos.up()) && watcher.getWaterFrozen() < 10) {
                    world.setBlockState(pos, Blocks.ICE.getDefaultState(), 3);
                    watcher.countIce();
                }
            }
        }
        if (ModConfig.torches && world.rand.nextFloat() < 0.55F) {
            outer: for (BlockPos pos : BlockPos.getAllInBox(origin.add(-6, -2, -6), origin.add(6, 5, 6))) {
                if (!world.isBlockLoaded(pos)) continue;
                if (world.getBlockState(pos).getBlock() == Blocks.TORCH) {
                    world.setBlockToAir(pos);
                    break outer;
                }
            }
        }
        if (ModConfig.signs && watcher.getSignsPlaced() < 2 && world.rand.nextInt(3) == 0) {
            BlockPos pos = origin.add(world.rand.nextInt(7) - 3, 0, world.rand.nextInt(7) - 3);
            if (!world.isBlockLoaded(pos)) return;
            pos = world.getHeight(pos);
            IBlockState ground = world.getBlockState(pos.down());
            boolean natural = ground.getBlock() == Blocks.GRASS || ground.getBlock() == Blocks.DIRT
                    || ground.getBlock() == Blocks.SAND || ground.getBlock() == Blocks.GRAVEL;
            if (!natural || !world.isAirBlock(pos) || !Blocks.STANDING_SIGN.canPlaceBlockAt(world, pos)) return;
            double angle = Math.atan2(player.posZ - pos.getZ(), player.posX - pos.getX());
            int rotation = Math.floorMod((int) Math.round((angle - Math.PI / 2) * 8 / Math.PI), 16);
            if (world.setBlockState(pos, Blocks.STANDING_SIGN.getDefaultState().withProperty(BlockStandingSign.ROTATION, rotation), 3)) {
                TileEntity tile = world.getTileEntity(pos);
                if (tile instanceof TileEntitySign) {
                    TileEntitySign sign = (TileEntitySign) tile;
                    sign.signText[1] = new TextComponentString(watcher.getSignsPlaced() % 2 == 0 ? "long" : "000145236");
                    sign.markDirty();
                    world.notifyBlockUpdate(pos, world.getBlockState(pos), world.getBlockState(pos), 3);
                    watcher.countSign();
                }
            }
        }
    }
}
