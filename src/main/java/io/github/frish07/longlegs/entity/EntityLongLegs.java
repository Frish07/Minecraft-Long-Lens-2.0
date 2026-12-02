package io.github.frish07.longlegs.entity;

import io.github.frish07.longlegs.LongLegs;
import io.github.frish07.longlegs.config.ModConfig;
import io.github.frish07.longlegs.world.EncounterDirector;
import io.github.frish07.longlegs.world.EncounterSaveData;
import io.github.frish07.longlegs.world.EnvironmentEffects;
import io.github.frish07.longlegs.world.SpawnLocator;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.init.SoundEvents;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

public final class EntityLongLegs extends EntityCreature {
    public static final int WATCHING = 0, STALKING = 1, CHASING = 2;
    private static final DataParameter<Integer> STATE = EntityDataManager.createKey(EntityLongLegs.class, DataSerializers.VARINT);
    private UUID watchedPlayer;
    private int age, stateAge, stareTicks, unseenTicks, teleportTicks, stuckTicks;
    private int signsPlaced, leavesRemoved, waterFrozen;
    private boolean caught;

    public EntityLongLegs(World world) {
        super(world);
        setSize(0.65F, 4.0F);
        stepHeight = 1.0F;
        experienceValue = 0;
        enablePersistence();
        isImmuneToFire = true;
        teleportTicks = 280 + rand.nextInt(180);
    }

    @Override protected void entityInit() {
        super.entityInit();
        dataManager.register(STATE, WATCHING);
    }

    @Override protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(40);
        getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.29);
        getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(96);
        getEntityAttribute(SharedMonsterAttributes.KNOCKBACK_RESISTANCE).setBaseValue(1);
    }

    @Override protected void initEntityAI() { }
    @Override public float getEyeHeight() { return 3.65F; }
    @Override public boolean canDespawn() { return false; }
    @Override protected boolean canDropLoot() { return false; }
    @Override public boolean canBeLeashedTo(net.minecraft.entity.player.EntityPlayer player) { return false; }
    @Override public void fall(float distance, float damageMultiplier) { }
    @Override public boolean attackEntityFrom(DamageSource source, float amount) {
        return source == DamageSource.OUT_OF_WORLD && super.attackEntityFrom(source, amount);
    }

    public int getEncounterState() { return dataManager.get(STATE); }
    public boolean isChasing() { return getEncounterState() == CHASING; }
    public int getSignsPlaced() { return signsPlaced; }
    public void countSign() { signsPlaced++; }
    public int getLeavesRemoved() { return leavesRemoved; }
    public void countLeaf() { leavesRemoved++; }
    public int getWaterFrozen() { return waterFrozen; }
    public void countIce() { waterFrozen++; }

    public void watch(EntityPlayerMP player, boolean chase) {
        watchedPlayer = player.getUniqueID();
        changeState(chase ? CHASING : WATCHING);
    }

    private void changeState(int state) {
        dataManager.set(STATE, state);
        stateAge = 0;
        getNavigator().clearPath();
        if (state == CHASING) {
            world.playSound(null, getPosition(), SoundEvents.ENTITY_ENDERMEN_STARE, SoundCategory.HOSTILE, 0.6F, 0.65F);
        }
    }

    @Nullable private EntityPlayerMP target() {
        if (watchedPlayer == null || world.getMinecraftServer() == null) return null;
        return world.getMinecraftServer().getPlayerList().getPlayerByUUID(watchedPlayer);
    }

    @Override public void onLivingUpdate() {
        super.onLivingUpdate();
        if (world.isRemote || isDead) return;
        EntityPlayerMP player = target();
        // Spawn eggs and /summon acquire a nearby player, then use the same encounter rules.
        if (watchedPlayer == null) {
            net.minecraft.entity.player.EntityPlayer nearest = world.getClosestPlayer(posX, posY, posZ, 80, false);
            if (nearest instanceof EntityPlayerMP) {
                watch((EntityPlayerMP) nearest, false);
                player = (EntityPlayerMP) nearest;
            }
        }
        if (player == null || player.world != world || player.isDead || player.isSpectator()
                || getDistanceSq(player) > 160 * 160) {
            vanish();
            return;
        }
        age++;
        stateAge++;
        if (age >= ModConfig.encounterSeconds * 20) {
            vanish();
            return;
        }
        getLookHelper().setLookPositionWithEntity(player, 25, 25);
        renderYawOffset = rotationYawHead;
        double distance = getDistance(player);
        boolean visible = getEntitySenses().canSee(player);
        Vec3d towardHead = getPositionEyes(1).subtract(player.getPositionEyes(1)).normalize();
        boolean beingWatched = visible && player.getLook(1).dotProduct(towardHead) > 0.975;
        stareTicks = beingWatched ? Math.min(140, stareTicks + 1) : Math.max(0, stareTicks - 2);
        unseenTicks = visible ? 0 : unseenTicks + 1;

        if (!isChasing()) {
            if (age > 160 && (distance < 10 || stareTicks >= 100)) changeState(CHASING);
            else if (getEncounterState() == WATCHING && stateAge >= 420) changeState(STALKING);
            else if (getEncounterState() == STALKING && stateAge >= 600 && visible && distance < 28) changeState(CHASING);
        }

        if (isChasing()) {
            if (ticksExisted % 10 == 0) getNavigator().tryMoveToEntityLiving(player, ModConfig.chaseSpeed);
            if (getNavigator().noPath() || collidedHorizontally) stuckTicks++; else stuckTicks = 0;
            // Catch only at close range and with line of sight; never through a wall or floor.
            double dx = player.posX - posX, dz = player.posZ - posZ;
            if (stateAge > 40 && dx * dx + dz * dz < 2.25
                    && Math.abs(player.posY - posY) < 1.6 && visible
                    && world.rayTraceBlocks(new Vec3d(posX, posY + player.getEyeHeight(), posZ),
                    player.getPositionEyes(1), false, true, false) == null) {
                catchPlayer(player);
                return;
            }
            if (stuckTicks > 100 && distance > 18) {
                teleportNear(player, 16, 24);
                stuckTicks = 0;
            }
        } else if (getEncounterState() == STALKING && distance > 20) {
            if (ticksExisted % 30 == 0) getNavigator().tryMoveToEntityLiving(player, 0.58);
        } else getNavigator().clearPath();

        if (--teleportTicks <= 0) {
            if (!isChasing()) teleportNear(player, getEncounterState() == WATCHING ? 30 : 22, 46);
            teleportTicks = 260 + rand.nextInt(220);
        }
        if (unseenTicks > 300 && !isChasing()) {
            teleportNear(player, 28, 44);
            unseenTicks = 0;
        }
        if (age % 100 == 0) EnvironmentEffects.apply((WorldServer) world, this, player);
    }

    private void teleportNear(EntityPlayerMP player, double min, double max) {
        BlockPos dest = SpawnLocator.find(world, player, min, max, rand);
        if (dest == null) return;
        particles();
        world.playSound(null, getPosition(), SoundEvents.ENTITY_ENDERMEN_TELEPORT, SoundCategory.HOSTILE, 0.35F, 0.55F);
        getNavigator().clearPath();
        setPositionAndUpdate(dest.getX() + 0.5, dest.getY(), dest.getZ() + 0.5);
        fallDistance = 0;
        motionX = motionY = motionZ = 0;
        particles();
    }

    private void catchPlayer(EntityPlayerMP player) {
        if (caught) return;
        caught = true;
        MinecraftServer server = world.getMinecraftServer();
        EncounterDirector.schedule((WorldServer) world, EncounterSaveData.get((WorldServer) world), player);
        vanish();
        if (!ModConfig.fakeCrash || server == null) return;
        try {
            // All calls run on the server tick thread, before the normal disconnect packet.
            // No health changes, file deletion, JVM exit, or simulated filesystem corruption.
            server.getPlayerList().saveAllPlayerData();
            server.saveAllWorlds(false);
            player.connection.disconnect(new TextComponentString("kill000145236"));
        } catch (RuntimeException error) {
            LongLegs.logger.error("Could not finish saving the encounter; leaving the player connected", error);
        }
    }

    private void particles() {
        if (world instanceof WorldServer) ((WorldServer) world).spawnParticle(EnumParticleTypes.SMOKE_NORMAL,
                posX, posY + 2, posZ, 14, 0.25, 1.4, 0.25, 0.01);
    }

    private void vanish() {
        particles();
        setDead();
    }

    @Override public void writeEntityToNBT(NBTTagCompound nbt) {
        super.writeEntityToNBT(nbt);
        if (watchedPlayer != null) nbt.setUniqueId("WatchedPlayer", watchedPlayer);
        nbt.setInteger("EncounterState", getEncounterState());
        nbt.setInteger("EncounterAge", age);
        nbt.setInteger("StateAge", stateAge);
        nbt.setInteger("TeleportTicks", teleportTicks);
        nbt.setInteger("SignsPlaced", signsPlaced);
        nbt.setInteger("LeavesRemoved", leavesRemoved);
        nbt.setInteger("WaterFrozen", waterFrozen);
    }

    @Override public void readEntityFromNBT(NBTTagCompound nbt) {
        super.readEntityFromNBT(nbt);
        watchedPlayer = nbt.hasUniqueId("WatchedPlayer") ? nbt.getUniqueId("WatchedPlayer") : null;
        dataManager.set(STATE, Math.max(WATCHING, Math.min(CHASING, nbt.getInteger("EncounterState"))));
        age = Math.max(0, nbt.getInteger("EncounterAge"));
        stateAge = Math.max(0, nbt.getInteger("StateAge"));
        teleportTicks = Math.max(40, nbt.getInteger("TeleportTicks"));
        signsPlaced = Math.max(0, nbt.getInteger("SignsPlaced"));
        leavesRemoved = Math.max(0, nbt.getInteger("LeavesRemoved"));
        waterFrozen = Math.max(0, nbt.getInteger("WaterFrozen"));
    }
}
