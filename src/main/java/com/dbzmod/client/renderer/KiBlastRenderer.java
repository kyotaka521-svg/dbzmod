package com.dbzmod.client.renderer;

import com.dbzmod.entity.KiBlastEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import org.joml.Matrix4f;

public class KiBlastRenderer extends EntityRenderer<KiBlastEntity> {
    public KiBlastRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(KiBlastEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        poseStack.pushPose();
        float s = Math.max(0.25f, entity.getBlastSize() * 0.35f);
        int col = entity.getBlastColor();
        int r = (col >> 16) & 0xFF;
        int g = (col >> 8) & 0xFF;
        int b = col & 0xFF;

        VertexConsumer vc = bufferSource.getBuffer(RenderType.lightning());
        Matrix4f mat = poseStack.last().pose();

        // Cubo brilhante de Ki
        drawQuad(vc, mat, -s, -s, s, s, -s, s, s, s, s, -s, s, s, r, g, b, 220);
        drawQuad(vc, mat, -s, -s, -s, -s, s, -s, s, s, -s, s, -s, -s, r, g, b, 220);
        drawQuad(vc, mat, -s, s, -s, -s, s, s, s, s, s, s, s, -s, r, g, b, 220);
        drawQuad(vc, mat, -s, -s, -s, s, -s, -s, s, -s, s, -s, -s, s, r, g, b, 220);
        drawQuad(vc, mat, s, -s, -s, s, s, -s, s, s, s, s, -s, s, r, g, b, 220);
        drawQuad(vc, mat, -s, -s, -s, -s, -s, s, -s, s, s, -s, s, -s, r, g, b, 220);

        poseStack.popPose();
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
    }

    private void drawQuad(VertexConsumer vc, Matrix4f mat,
                          float x1, float y1, float z1,
                          float x2, float y2, float z2,
                          float x3, float y3, float z3,
                          float x4, float y4, float z4,
                          int r, int g, int b, int a) {
        vc.vertex(mat, x1, y1, z1).color(r, g, b, a).endVertex();
        vc.vertex(mat, x2, y2, z2).color(r, g, b, a).endVertex();
        vc.vertex(mat, x3, y3, z3).color(r, g, b, a).endVertex();
        vc.vertex(mat, x4, y4, z4).color(r, g, b, a).endVertex();
    }

    @Override
    public ResourceLocation getTextureLocation(KiBlastEntity entity) {
        return InventoryMenu.BLOCK_ATLAS;
    }
}
