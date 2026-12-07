package com.dbzmod.client.renderer;

import com.dbzmod.entity.DBZNpcEntity;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.resources.ResourceLocation;

public class DBZNpcRenderer extends HumanoidMobRenderer<DBZNpcEntity, PlayerModel<DBZNpcEntity>> {
    public DBZNpcRenderer(EntityRendererProvider.Context context) {
        super(context, new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER), false), 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(DBZNpcEntity entity) {
        return DefaultPlayerSkin.getDefaultSkin();
    }
}
