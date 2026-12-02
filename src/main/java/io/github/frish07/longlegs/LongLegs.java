package io.github.frish07.longlegs;

import io.github.frish07.longlegs.command.LongLegsCommand;
import io.github.frish07.longlegs.config.ModConfig;
import io.github.frish07.longlegs.entity.EntityLongLegs;
import io.github.frish07.longlegs.world.EncounterDirector;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import net.minecraftforge.fml.common.registry.EntityRegistry;
import org.apache.logging.log4j.Logger;

@Mod(modid = LongLegs.MOD_ID, name = "Long Legs 2.0", version = LongLegs.VERSION,
        acceptedMinecraftVersions = "[1.12.2]", dependencies = "required-after:forge@[14.23.5.2859,)")
public final class LongLegs {
    public static final String MOD_ID = "longlegs";
    public static final String VERSION = "2.0.0";
    @Mod.Instance(MOD_ID) public static LongLegs instance;
    @SidedProxy(clientSide = "io.github.frish07.longlegs.client.ClientProxy",
            serverSide = "io.github.frish07.longlegs.CommonProxy")
    public static CommonProxy proxy;
    public static Logger logger;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        logger = event.getModLog();
        ModConfig.load(event.getSuggestedConfigurationFile());
        EntityRegistry.registerModEntity(new ResourceLocation(MOD_ID, "long_legs"),
                EntityLongLegs.class, "long_legs", 0, this, 128, 1, true, 0x303C38, 0x226E76);
        MinecraftForge.EVENT_BUS.register(new EncounterDirector());
        proxy.preInit();
    }

    @Mod.EventHandler
    public void serverStarting(FMLServerStartingEvent event) {
        event.registerServerCommand(new LongLegsCommand());
    }
}
