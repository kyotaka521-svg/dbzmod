package com.dbzmod.item;

import com.dbzmod.DBZMod;
import com.dbzmod.entity.ModEntities;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, DBZMod.MOD_ID);

    public static final RegistryObject<Item> SENZU_BEAN = ITEMS.register("senzu_bean",
            () -> new SenzuBeanItem(new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON)));

    public static final RegistryObject<Item> DRAGON_BALL = ITEMS.register("dragon_ball",
            () -> new DragonBallItem(new Item.Properties().stacksTo(7).rarity(Rarity.EPIC)));

    public static final RegistryObject<Item> SCOUTER = ITEMS.register("scouter",
            () -> new ScouterItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));

    public static final RegistryObject<Item> Z_SWORD = ITEMS.register("z_sword",
            () -> new SwordItem(Tiers.NETHERITE, 10, -2.2f, new Item.Properties().rarity(Rarity.EPIC)));

    public static final RegistryObject<Item> POWER_POLE = ITEMS.register("power_pole",
            () -> new SwordItem(Tiers.DIAMOND, 6, -1.8f, new Item.Properties().rarity(Rarity.RARE)));

    // Spawn Eggs para os NPCs
    public static final RegistryObject<Item> GOKU_SPAWN_EGG = ITEMS.register("goku_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.GOKU_NPC, 0xFF6600, 0x0033AA, new Item.Properties()));

    public static final RegistryObject<Item> ROSHI_SPAWN_EGG = ITEMS.register("roshi_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.ROSHI_NPC, 0xFF9933, 0xFFFFFF, new Item.Properties()));

    public static final RegistryObject<Item> PICCOLO_SPAWN_EGG = ITEMS.register("piccolo_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.PICCOLO_NPC, 0x33AA33, 0x7722AA, new Item.Properties()));

    public static final RegistryObject<Item> VEGETA_SPAWN_EGG = ITEMS.register("vegeta_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.VEGETA_BOSS, 0x003399, 0xFFD700, new Item.Properties()));

    public static final RegistryObject<Item> FRIEZA_SPAWN_EGG = ITEMS.register("frieza_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.FRIEZA_BOSS, 0xEEEEEE, 0x9933CC, new Item.Properties()));

    public static final RegistryObject<Item> BROLY_SPAWN_EGG = ITEMS.register("broly_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.BROLY_BOSS, 0x22CC44, 0xFFCC00, new Item.Properties()));

    public static final RegistryObject<Item> BEERUS_SPAWN_EGG = ITEMS.register("beerus_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.BEERUS_BOSS, 0x8833CC, 0x33CCFF, new Item.Properties()));

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
