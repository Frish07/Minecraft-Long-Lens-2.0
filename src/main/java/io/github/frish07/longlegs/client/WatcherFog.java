package io.github.frish07.longlegs.client;

import io.github.frish07.longlegs.config.ModConfig;
import io.github.frish07.longlegs.entity.EntityLongLegs;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.opengl.GL11;

public final class WatcherFog {
    private float strength;

    @SubscribeEvent public void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (!ModConfig.fog || mc.world == null || mc.player == null) {
            strength = 0;
            return;
        }
        if (mc.isGamePaused()) return;
        float target = 0;
        for (EntityLongLegs watcher : mc.world.getEntitiesWithinAABB(EntityLongLegs.class, mc.player.getEntityBoundingBox().grow(64))) {
            if (watcher.isDead) continue;
            float distance = mc.player.getDistance(watcher);
            float proximity = MathHelper.clamp(1 - distance / 70F, 0, 1);
            target = Math.max(target, watcher.isChasing() ? Math.max(0.65F, proximity) : proximity * 0.65F);
        }
        strength += (target - strength) * 0.045F;
        if (strength < 0.005F) strength = 0;
    }

    @SubscribeEvent public void density(EntityViewRenderEvent.FogDensity event) {
        if (strength <= 0 || event.getEntity().isInsideOfMaterial(Material.WATER)
                || event.getEntity().isInsideOfMaterial(Material.LAVA)) return;
        GL11.glFogi(GL11.GL_FOG_MODE, GL11.GL_EXP2);
        event.setDensity(0.014F + strength * 0.058F);
        event.setCanceled(true);
    }

    @SubscribeEvent public void colors(EntityViewRenderEvent.FogColors event) {
        if (strength <= 0) return;
        float tint = strength * 0.65F;
        event.setRed(event.getRed() * (1 - tint) + 0.30F * tint);
        event.setGreen(event.getGreen() * (1 - tint) + 0.34F * tint);
        event.setBlue(event.getBlue() * (1 - tint) + 0.35F * tint);
    }
}
