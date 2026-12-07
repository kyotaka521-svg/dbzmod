package com.dbzmod.entity;

import com.dbzmod.capability.PlayerStatsProvider;
import com.dbzmod.item.ModItems;
import com.dbzmod.network.ModMessages;
import com.dbzmod.network.packet.SyncStatsS2CPacket;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class DBZNpcEntity extends PathfinderMob {
    private static final EntityDataAccessor<String> NPC_TYPE = SynchedEntityData.defineId(DBZNpcEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Boolean> HOSTILE = SynchedEntityData.defineId(DBZNpcEntity.class, EntityDataSerializers.BOOLEAN);
    private int trainCooldown = 0;
    private int kiCooldown = 0;

    public DBZNpcEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 250.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.34D)
                .add(Attributes.ATTACK_DAMAGE, 14.0D)
                .add(Attributes.FOLLOW_RANGE, 32.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(NPC_TYPE, "Goku");
        this.entityData.define(HOSTILE, false);
    }

    public void setNpcProfile(String name, boolean hostile) {
        this.entityData.set(NPC_TYPE, name);
        this.entityData.set(HOSTILE, hostile);
        this.setCustomName(Component.literal((hostile ? "§c" : "§a") + name));
        this.setCustomNameVisible(true);
    }

    public String getNpcType() {
        return this.entityData.get(NPC_TYPE);
    }

    public boolean isHostile() {
        return this.entityData.get(HOSTILE);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.2D, true));
        this.goalSelector.addGoal(2, new RandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 12.0F));
        this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, e -> this.isHostile()));
    }

    @Override
    public void tick() {
        super.tick();
        if (trainCooldown > 0) trainCooldown--;
        if (!this.level().isClientSide && this.isHostile() && this.getTarget() != null) {
            if (kiCooldown-- <= 0) {
                kiCooldown = 60;
                KiBlastEntity blast = new KiBlastEntity(ModEntities.KI_BLAST.get(), this, this.level(), 14.0f, 0xBB33FF, 1.4f);
                double dx = this.getTarget().getX() - this.getX();
                double dy = this.getTarget().getEyeY() - this.getEyeY();
                double dz = this.getTarget().getZ() - this.getZ();
                blast.shoot(dx, dy, dz, 1.4f, 2.0f);
                this.level().addFreshEntity(blast);
            }
        }
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (!this.level().isClientSide && !this.isHostile() && player instanceof ServerPlayer sp) {
            if (trainCooldown > 0) {
                sp.displayClientMessage(Component.literal("§e[" + getNpcType() + "] §fDescanse um pouco antes do próximo treino!"), true);
                return InteractionResult.SUCCESS;
            }
            trainCooldown = 100;
            sp.getCapability(PlayerStatsProvider.PLAYER_STATS).ifPresent(stats -> {
                stats.addTp(25);
                ModMessages.sendToPlayer(new SyncStatsS2CPacket(stats), sp);
            });
            sp.addItem(new ItemStack(ModItems.SENZU_BEAN.get(), 1));
            sp.displayClientMessage(Component.literal("§a[" + getNpcType() + "] §fTreino concluído! §e+25 TP §fe §a+1 Semente dos Deuses!"), true);
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(player, hand);
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
        super.dropCustomDeathLoot(source, looting, recentlyHit);
        if (this.isHostile()) {
            this.spawnAtLocation(ModItems.DRAGON_BALL.get());
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString("npcType", getNpcType());
        tag.putBoolean("hostile", isHostile());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("npcType")) {
            setNpcProfile(tag.getString("npcType"), tag.getBoolean("hostile"));
        }
    }
}
