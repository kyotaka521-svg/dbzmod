package com.dbzmod;

import com.dbzmod.entity.DBZNpcEntity;
import com.dbzmod.entity.ModEntities;
import com.dbzmod.item.ModCreativeTabs;
import com.dbzmod.item.ModItems;
import com.dbzmod.network.ModMessages;
import com.mojang.logging.LogUtils;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(DBZMod.MOD_ID)
public class DBZMod {
    public static final String MOD_ID = "dbzmod";
    public static final Logger LOGGER = LogUtils.getLogger();

    public DBZMod() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        ModItems.register(modEventBus);
        ModCreativeTabs.register(modEventBus);
        ModEntities.register(modEventBus);

        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(this::registerAttributes);

        MinecraftForge.EVENT_BUS.register(this);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(ModMessages::register);
    }

    private void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.GOKU_NPC.get(), DBZNpcEntity.createAttributes(150.0, 10.0).build());
        event.put(ModEntities.ROSHI_NPC.get(), DBZNpcEntity.createAttributes(100.0, 6.0).build());
        event.put(ModEntities.PICCOLO_NPC.get(), DBZNpcEntity.createAttributes(140.0, 9.0).build());
        event.put(ModEntities.VEGETA_BOSS.get(), DBZNpcEntity.createAttributes(250.0, 14.0).build());
        event.put(ModEntities.FRIEZA_BOSS.get(), DBZNpcEntity.createAttributes(350.0, 18.0).build());
        event.put(ModEntities.BROLY_BOSS.get(), DBZNpcEntity.createAttributes(500.0, 24.0).build());
        event.put(ModEntities.BEERUS_BOSS.get(), DBZNpcEntity.createAttributes(800.0, 32.0).build());
    }
}
