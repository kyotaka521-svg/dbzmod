package com.dbzmod.item;

import com.dbzmod.DBZMod;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, DBZMod.MOD_ID);

    public static final RegistryObject<Item> SENZU_BEAN = ITEMS.register("senzu_bean",
            () -> new SenzuBeanItem(new Item.Properties().stacksTo(16)));
    public static final RegistryObject<Item> DRAGON_BALL = ITEMS.register("dragon_ball",
            () -> new DragonBallItem(new Item.Properties().stacksTo(7)));
    public static final RegistryObject<Item> SCOUTER = ITEMS.register("scouter",
            () -> new ScouterItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> Z_SWORD = ITEMS.register("z_sword",
            () -> new SwordItem(Tiers.NETHERITE, 12, -2.0F, new Item.Properties()));
    public static final RegistryObject<Item> POWER_POLE = ITEMS.register("power_pole",
            () -> new SwordItem(Tiers.DIAMOND, 8, -1.6F, new Item.Properties()));
    public static final RegistryObject<Item> TRUNKS_SWORD = ITEMS.register("trunks_sword",
            () -> new SwordItem(Tiers.NETHERITE, 16, -1.8F, new Item.Properties()));
    public static final RegistryObject<Item> WHIS_STAFF = ITEMS.register("whis_staff",
            () -> new SwordItem(Tiers.NETHERITE, 20, -1.5F, new Item.Properties()));
    public static final RegistryObject<Item> TRAINING_CAPSULE = ITEMS.register("training_capsule",
            () -> new TpConsumableItem(new Item.Properties().stacksTo(16), 25, "Cápsula de Treino ativada!"));
    public static final RegistryObject<Item> TREE_MIGHT_FRUIT = ITEMS.register("tree_might_fruit",
            () -> new TpConsumableItem(new Item.Properties().stacksTo(16), 50, "Fruta da Árvore do Poder consumida!"));
    public static final RegistryObject<Item> SACRED_WATER = ITEMS.register("sacred_water",
            () -> new TpConsumableItem(new Item.Properties().stacksTo(16), 30, "Água Sagrada bebida!"));
    public static final RegistryObject<Item> POTARA_EARRING = ITEMS.register("potara_earring",
            () -> new TpConsumableItem(new Item.Properties().stacksTo(8), 40, "Energia Potara absorvida!"));

    public static final RegistryObject<Item> SPACESHIP_NAMEK = ITEMS.register("spaceship_namek",
            () -> new DimensionTeleporterItem(new Item.Properties().stacksTo(1), "namek", "Planeta Namekusei"));
    public static final RegistryObject<Item> TIME_CHAMBER_ORB = ITEMS.register("time_chamber_orb",
            () -> new DimensionTeleporterItem(new Item.Properties().stacksTo(1), "time_chamber", "Sala do Tempo"));
    public static final RegistryObject<Item> WHIS_CUBE = ITEMS.register("whis_cube",
            () -> new DimensionTeleporterItem(new Item.Properties().stacksTo(1), "kaioshin_realm", "Planeta Supremo / Bills"));

    public static final RegistryObject<Item> GOKU_SPAWN_EGG = ITEMS.register("goku_spawn_egg",
            () -> new DBZNpcSpawnEggItem(new Item.Properties(), "Mestre Goku", false));
    public static final RegistryObject<Item> ROSHI_SPAWN_EGG = ITEMS.register("roshi_spawn_egg",
            () -> new DBZNpcSpawnEggItem(new Item.Properties(), "Mestre Kame", false));
    public static final RegistryObject<Item> PICCOLO_SPAWN_EGG = ITEMS.register("piccolo_spawn_egg",
            () -> new DBZNpcSpawnEggItem(new Item.Properties(), "Piccolo", false));
    public static final RegistryObject<Item> WHIS_SPAWN_EGG = ITEMS.register("whis_spawn_egg",
            () -> new DBZNpcSpawnEggItem(new Item.Properties(), "Whis", false));
    public static final RegistryObject<Item> GOHAN_SPAWN_EGG = ITEMS.register("gohan_spawn_egg",
            () -> new DBZNpcSpawnEggItem(new Item.Properties(), "Gohan", false));
    public static final RegistryObject<Item> TRUNKS_SPAWN_EGG = ITEMS.register("trunks_spawn_egg",
            () -> new DBZNpcSpawnEggItem(new Item.Properties(), "Trunks", false));
    public static final RegistryObject<Item> KRILLIN_SPAWN_EGG = ITEMS.register("krillin_spawn_egg",
            () -> new DBZNpcSpawnEggItem(new Item.Properties(), "Kuririn", false));
    public static final RegistryObject<Item> TIEN_SPAWN_EGG = ITEMS.register("tien_spawn_egg",
            () -> new DBZNpcSpawnEggItem(new Item.Properties(), "Tenshinhan", false));
    public static final RegistryObject<Item> ANDROID17_SPAWN_EGG = ITEMS.register("android17_spawn_egg",
            () -> new DBZNpcSpawnEggItem(new Item.Properties(), "Androide 17", false));
    public static final RegistryObject<Item> ANDROID18_SPAWN_EGG = ITEMS.register("android18_spawn_egg",
            () -> new DBZNpcSpawnEggItem(new Item.Properties(), "Androide 18", false));

    public static final RegistryObject<Item> VEGETA_SPAWN_EGG = ITEMS.register("vegeta_spawn_egg",
            () -> new DBZNpcSpawnEggItem(new Item.Properties(), "Vegeta", true));
    public static final RegistryObject<Item> FRIEZA_SPAWN_EGG = ITEMS.register("frieza_spawn_egg",
            () -> new DBZNpcSpawnEggItem(new Item.Properties(), "Freeza", true));
    public static final RegistryObject<Item> COOLER_SPAWN_EGG = ITEMS.register("cooler_spawn_egg",
            () -> new DBZNpcSpawnEggItem(new Item.Properties(), "Cooler", true));
    public static final RegistryObject<Item> CELL_SPAWN_EGG = ITEMS.register("cell_spawn_egg",
            () -> new DBZNpcSpawnEggItem(new Item.Properties(), "Cell", true));
    public static final RegistryObject<Item> MAJIN_BUU_SPAWN_EGG = ITEMS.register("majin_buu_spawn_egg",
            () -> new DBZNpcSpawnEggItem(new Item.Properties(), "Majin Boo", true));
    public static final RegistryObject<Item> BROLY_SPAWN_EGG = ITEMS.register("broly_spawn_egg",
            () -> new DBZNpcSpawnEggItem(new Item.Properties(), "Broly", true));
    public static final RegistryObject<Item> GOKU_BLACK_SPAWN_EGG = ITEMS.register("goku_black_spawn_egg",
            () -> new DBZNpcSpawnEggItem(new Item.Properties(), "Goku Black", true));
    public static final RegistryObject<Item> HIT_SPAWN_EGG = ITEMS.register("hit_spawn_egg",
            () -> new DBZNpcSpawnEggItem(new Item.Properties(), "Hit", true));
    public static final RegistryObject<Item> JIREN_SPAWN_EGG = ITEMS.register("jiren_spawn_egg",
            () -> new DBZNpcSpawnEggItem(new Item.Properties(), "Jiren", true));
    public static final RegistryObject<Item> MORO_SPAWN_EGG = ITEMS.register("moro_spawn_egg",
            () -> new DBZNpcSpawnEggItem(new Item.Properties(), "Moro", true));
    public static final RegistryObject<Item> BEERUS_SPAWN_EGG = ITEMS.register("beerus_spawn_egg",
            () -> new DBZNpcSpawnEggItem(new Item.Properties(), "Bills", true));

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
