package io.github.frish07.longlegs.client;

import io.github.frish07.longlegs.CommonProxy;
import io.github.frish07.longlegs.entity.EntityLongLegs;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.RenderingRegistry;

public final class ClientProxy extends CommonProxy {
    @Override public void preInit() {
        RenderingRegistry.registerEntityRenderingHandler(EntityLongLegs.class, RenderLongLegs::new);
        MinecraftForge.EVENT_BUS.register(new WatcherFog());
    }
}
