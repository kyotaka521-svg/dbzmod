package com.dbzmod.item;

import com.dbzmod.entity.DBZNpcEntity;
import com.dbzmod.entity.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

public class DBZNpcSpawnEggItem extends Item {
    private final String npcName;
    private final boolean hostile;

    public DBZNpcSpawnEggItem(Properties props, String npcName, boolean hostile) {
        super(props);
        this.npcName = npcName;
        this.hostile = hostile;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (!level.isClientSide && level instanceof ServerLevel sl) {
            BlockPos pos = context.getClickedPos().relative(context.getClickedFace());
            DBZNpcEntity npc = ModEntities.DBZ_NPC.get().create(sl);
            if (npc != null) {
                npc.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0, 0);
                npc.setNpcProfile(npcName, hostile);
                sl.addFreshEntity(npc);
                if (context.getPlayer() != null && !context.getPlayer().isCreative()) {
                    context.getItemInHand().shrink(1);
                }
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }
}
