package com.dbzmod.entity;

import com.dbzmod.DBZMod;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, DBZMod.MOD_ID);

    public static final RegistryObject<EntityType<KiBlastEntity>> KI_BLAST =
            ENTITY_TYPES.register("ki_blast", () -> EntityType.Builder.<KiBlastEntity>of(KiBlastEntity::new, MobCategory.MISC)
                    .sized(0.6f, 0.6f).clientTrackingRange(64).updateInterval(2).build("ki_blast"));

    public static final RegistryObject<EntityType<DBZNpcEntity>> GOKU_NPC =
            registerNpc("goku_npc", DBZNpcEntity.NpcRole.GOKU_TRAINER);

    public static final RegistryObject<EntityType<DBZNpcEntity>> ROSHI_NPC =
            registerNpc("roshi_npc", DBZNpcEntity.NpcRole.ROSHI_TRAINER);

    public static final RegistryObject<EntityType<DBZNpcEntity>> PICCOLO_NPC =
            registerNpc("piccolo_npc", DBZNpcEntity.NpcRole.PICCOLO_TRAINER);

    public static final RegistryObject<EntityType<DBZNpcEntity>> VEGETA_BOSS =
            registerNpc("vegeta_boss", DBZNpcEntity.NpcRole.VEGETA_BOSS);

    public static final RegistryObject<EntityType<DBZNpcEntity>> FRIEZA_BOSS =
            registerNpc("frieza_boss", DBZNpcEntity.NpcRole.FRIEZA_BOSS);

    public static final RegistryObject<EntityType<DBZNpcEntity>> BROLY_BOSS =
            registerNpc("broly_boss", DBZNpcEntity.NpcRole.BROLY_BOSS);

    public static final RegistryObject<EntityType<DBZNpcEntity>> BEERUS_BOSS =
            registerNpc("beerus_boss", DBZNpcEntity.NpcRole.BEERUS_BOSS);

    private static RegistryObject<EntityType<DBZNpcEntity>> registerNpc(String id, DBZNpcEntity.NpcRole role) {
        return ENTITY_TYPES.register(id, () -> EntityType.Builder.<DBZNpcEntity>of(
                        (type, level) -> new DBZNpcEntity(type, level, role), MobCategory.CREATURE)
                .sized(0.6f, 1.95f)
                .clientTrackingRange(48)
                .build(id));
    }

    public static void register(IEventBus eventBus) {
        ENTITY_TYPES.register(eventBus);
    }
}
