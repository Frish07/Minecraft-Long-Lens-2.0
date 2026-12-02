package io.github.frish07.longlegs.client;

import io.github.frish07.longlegs.entity.EntityLongLegs;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

/** 64 pixels = 4 blocks: head 8, torso 12, legs 44. Uses the supplied 64x64 Steve UVs. */
public final class ModelLongLegs extends ModelBase {
    private final ModelRenderer head, hat, body, jacket, rightArm, leftArm, rightSleeve, leftSleeve;
    private final ModelRenderer rightLeg, leftLeg, rightPants, leftPants;

    public ModelLongLegs() {
        textureWidth = 64;
        textureHeight = 64;
        head = part(0, 0, -4, -8, -4, 8, 8, 8, 0, 0, -32, 0);
        hat = part(32, 0, -4, -8, -4, 8, 8, 8, 0.25F, 0, -32, 0);
        body = part(16, 16, -4, 0, -2, 8, 12, 4, 0, 0, -32, 0);
        jacket = part(16, 32, -4, 0, -2, 8, 12, 4, 0.2F, 0, -32, 0);
        rightArm = part(40, 16, -3, -2, -2, 4, 12, 4, 0, -5, -30, 0);
        leftArm = part(32, 48, -1, -2, -2, 4, 12, 4, 0, 5, -30, 0);
        rightSleeve = part(40, 32, -3, -2, -2, 4, 12, 4, 0.2F, -5, -30, 0);
        leftSleeve = part(48, 48, -1, -2, -2, 4, 12, 4, 0.2F, 5, -30, 0);
        // Stretch the existing leg UV geometry while rendering, keeping every texture coordinate valid.
        rightLeg = part(0, 16, -2, 0, -2, 4, 12, 4, 0, 0, 0, 0);
        leftLeg = part(16, 48, -2, 0, -2, 4, 12, 4, 0, 0, 0, 0);
        rightPants = part(0, 32, -2, 0, -2, 4, 12, 4, 0.12F, 0, 0, 0);
        leftPants = part(0, 48, -2, 0, -2, 4, 12, 4, 0.12F, 0, 0, 0);
    }

    private ModelRenderer part(int u, int v, float x, float y, float z, int w, int h, int d,
                               float inflate, float px, float py, float pz) {
        ModelRenderer model = new ModelRenderer(this, u, v);
        model.addBox(x, y, z, w, h, d, inflate);
        model.setRotationPoint(px, py, pz);
        return model;
    }

    @Override public void render(Entity entity, float limbSwing, float limbAmount, float age,
                                 float headYaw, float headPitch, float scale) {
        head.rotateAngleY = headYaw * 0.017453292F;
        head.rotateAngleX = headPitch * 0.017453292F;
        hat.rotateAngleY = head.rotateAngleY;
        hat.rotateAngleX = head.rotateAngleX;
        float swing = MathHelper.cos(limbSwing * 0.6662F) * 0.24F * limbAmount;
        rightArm.rotateAngleX = -swing;
        leftArm.rotateAngleX = swing;
        rightArm.rotateAngleZ = 0.025F + MathHelper.cos(age * 0.045F) * 0.018F;
        leftArm.rotateAngleZ = -rightArm.rotateAngleZ;
        if (entity instanceof EntityLongLegs && ((EntityLongLegs) entity).isChasing()) {
            rightArm.rotateAngleX -= 0.35F;
            leftArm.rotateAngleX -= 0.35F;
        }
        rightSleeve.rotateAngleX = rightArm.rotateAngleX;
        rightSleeve.rotateAngleZ = rightArm.rotateAngleZ;
        leftSleeve.rotateAngleX = leftArm.rotateAngleX;
        leftSleeve.rotateAngleZ = leftArm.rotateAngleZ;
        head.render(scale);
        hat.render(scale);
        body.render(scale);
        jacket.render(scale);
        rightArm.render(scale);
        leftArm.render(scale);
        rightSleeve.render(scale);
        leftSleeve.render(scale);
        renderLeg(rightLeg, rightPants, -1.9F, swing, scale);
        renderLeg(leftLeg, leftPants, 1.9F, -swing, scale);
    }

    private void renderLeg(ModelRenderer leg, ModelRenderer pants, float x, float angle, float scale) {
        GlStateManager.pushMatrix();
        GlStateManager.translate(x * scale, -20 * scale, 0);
        GlStateManager.rotate(angle * 57.29578F, 1, 0, 0);
        GlStateManager.scale(1, 44F / 12F, 1);
        leg.render(scale);
        pants.render(scale);
        GlStateManager.popMatrix();
    }
}
