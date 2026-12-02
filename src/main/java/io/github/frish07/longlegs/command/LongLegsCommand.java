package io.github.frish07.longlegs.command;

import io.github.frish07.longlegs.config.ModConfig;
import io.github.frish07.longlegs.entity.EntityLongLegs;
import io.github.frish07.longlegs.world.EncounterDirector;
import io.github.frish07.longlegs.world.EncounterRules;
import io.github.frish07.longlegs.world.EncounterSaveData;
import java.util.Collections;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.WorldServer;

public final class LongLegsCommand extends CommandBase {
    @Override public String getName() { return "longlegs"; }
    @Override public String getUsage(ICommandSender sender) { return "longlegs.command.usage"; }
    @Override public int getRequiredPermissionLevel() { return 2; }

    @Override public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (args.length == 0) throw new WrongUsageException(getUsage(sender));
        if (!(sender instanceof EntityPlayerMP)) throw new CommandException("longlegs.command.player");
        EntityPlayerMP player = (EntityPlayerMP) sender;
        WorldServer world = player.getServerWorld();
        switch (args[0]) {
            case "status":
                long due = EncounterSaveData.get(world).deadline(player.getUniqueID());
                long seconds = due < 0 ? -1 : Math.max(0, (due - world.getTotalWorldTime()) / 20);
                sender.sendMessage(new TextComponentString("Long Legs 2.0 | day=" + (world.getWorldTime() / 24000 + 1)
                        + " | dayGate=" + EncounterRules.mayAppear(world.getWorldTime()) + " | enabled=" + ModConfig.enabled
                        + " | nextAttemptSeconds=" + seconds + " | nearby="
                        + world.getEntitiesWithinAABB(EntityLongLegs.class, player.getEntityBoundingBox().grow(160)).size()));
                break;
            case "spawn":
                if (args.length > 2 || args.length == 2 && !"watch".equals(args[1]) && !"chase".equals(args[1]))
                    throw new WrongUsageException(getUsage(sender));
                // Explicit testing command bypasses the day gate; natural encounters never do.
                if (!EncounterDirector.spawn(world, player, args.length > 1 && "chase".equals(args[1])))
                    throw new CommandException("longlegs.command.no_space");
                sender.sendMessage(new TextComponentTranslation("longlegs.command.spawned"));
                break;
            case "clear":
                world.getEntitiesWithinAABB(EntityLongLegs.class, player.getEntityBoundingBox().grow(256)).forEach(EntityLongLegs::setDead);
                sender.sendMessage(new TextComponentTranslation("longlegs.command.cleared"));
                break;
            default: throw new WrongUsageException(getUsage(sender));
        }
    }

    @Override public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args, @Nullable BlockPos pos) {
        if (args.length == 1) return getListOfStringsMatchingLastWord(args, "status", "spawn", "clear");
        if (args.length == 2 && "spawn".equals(args[0])) return getListOfStringsMatchingLastWord(args, "watch", "chase");
        return Collections.emptyList();
    }
}
