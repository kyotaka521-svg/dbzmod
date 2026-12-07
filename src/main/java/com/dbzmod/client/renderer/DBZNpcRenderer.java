package com.dbzmod.client.renderer;

import com.dbzmod.entity.DBZNpcEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

public class DBZNpcRenderer extends HumanoidMobRenderer<DBZNpcEntity, HumanoidModel<DBZNpcEntity>> {
    private static final ResourceLocation DEFAULT_TEX = new ResourceLocation("minecraft", "textures/entity/player/wide/steve.png");

    public DBZNpcRenderer(EntityRendererProvider.Context context) {
        super(context, new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER)), 0.5f);
    }

    @Override
    public ResourceLocation getTextureLocation(DBZNpcEntity entity) {
        return DEFAULT_TEX;
    }
}
