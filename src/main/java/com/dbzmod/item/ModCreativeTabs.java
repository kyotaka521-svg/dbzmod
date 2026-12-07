package com.dbzmod.item;

import com.dbzmod.DBZMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, DBZMod.MOD_ID);

    public static final RegistryObject<CreativeModeTab> DBZ_TAB = CREATIVE_MODE_TABS.register("dbz_tab",
            () -> CreativeModeTab.builder()
                    .icon(() -> new ItemStack(ModItems.DRAGON_BALL.get()))
                    .title(Component.literal("Dragon Ball Z"))
                    .displayItems((params, output) -> {
                        output.accept(ModItems.SENZU_BEAN.get());
                        output.accept(ModItems.DRAGON_BALL.get());
                        output.accept(ModItems.SCOUTER.get());
                        output.accept(ModItems.Z_SWORD.get());
                        output.accept(ModItems.POWER_POLE.get());
                        output.accept(ModItems.TRUNKS_SWORD.get());
                        output.accept(ModItems.WHIS_STAFF.get());
                        output.accept(ModItems.TRAINING_CAPSULE.get());
                        output.accept(ModItems.TREE_MIGHT_FRUIT.get());
                        output.accept(ModItems.SACRED_WATER.get());
                        output.accept(ModItems.POTARA_EARRING.get());
                        output.accept(ModItems.SPACESHIP_NAMEK.get());
                        output.accept(ModItems.TIME_CHAMBER_ORB.get());
                        output.accept(ModItems.WHIS_CUBE.get());
                        output.accept(ModItems.GOKU_SPAWN_EGG.get());
                        output.accept(ModItems.ROSHI_SPAWN_EGG.get());
                        output.accept(ModItems.PICCOLO_SPAWN_EGG.get());
                        output.accept(ModItems.WHIS_SPAWN_EGG.get());
                        output.accept(ModItems.GOHAN_SPAWN_EGG.get());
                        output.accept(ModItems.TRUNKS_SPAWN_EGG.get());
                        output.accept(ModItems.KRILLIN_SPAWN_EGG.get());
                        output.accept(ModItems.TIEN_SPAWN_EGG.get());
                        output.accept(ModItems.ANDROID17_SPAWN_EGG.get());
                        output.accept(ModItems.ANDROID18_SPAWN_EGG.get());
                        output.accept(ModItems.VEGETA_SPAWN_EGG.get());
                        output.accept(ModItems.FRIEZA_SPAWN_EGG.get());
                        output.accept(ModItems.COOLER_SPAWN_EGG.get());
                        output.accept(ModItems.CELL_SPAWN_EGG.get());
                        output.accept(ModItems.MAJIN_BUU_SPAWN_EGG.get());
                        output.accept(ModItems.BROLY_SPAWN_EGG.get());
                        output.accept(ModItems.GOKU_BLACK_SPAWN_EGG.get());
                        output.accept(ModItems.HIT_SPAWN_EGG.get());
                        output.accept(ModItems.JIREN_SPAWN_EGG.get());
                        output.accept(ModItems.MORO_SPAWN_EGG.get());
                        output.accept(ModItems.BEERUS_SPAWN_EGG.get());
                    })
                    .build());

    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TABS.register(eventBus);
    }
}
