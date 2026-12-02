package io.github.frish07.longlegs.client;

import io.github.frish07.longlegs.LongLegs;
import io.github.frish07.longlegs.entity.EntityLongLegs;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;

public final class RenderLongLegs extends RenderLiving<EntityLongLegs> {
    private static final ResourceLocation SKIN = new ResourceLocation(LongLegs.MOD_ID, "textures/entity/long_legs.png");
    public RenderLongLegs(RenderManager manager) { super(manager, new ModelLongLegs(), 0.4F); }
    @Override protected ResourceLocation getEntityTexture(EntityLongLegs entity) { return SKIN; }
}
