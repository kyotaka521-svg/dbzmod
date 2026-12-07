package com.dbzmod.entity;

import com.dbzmod.capability.KiPower;
import com.dbzmod.capability.PlayerStatsProvider;
import com.dbzmod.event.ModEvents;
import com.dbzmod.item.ModItems;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class DBZNpcEntity extends PathfinderMob {

    public enum NpcRole {
        GOKU_TRAINER("§6Mestre Goku", false, KiPower.KAMEHAMEHA, 15),
        ROSHI_TRAINER("§eMestre Kame", false, KiPower.KAMEHAMEHA, 10),
        PICCOLO_TRAINER("§aPiccolo", false, KiPower.MAKANKOSAPPO, 15),
        VEGETA_BOSS("§9Vegeta (Chefe)", true, KiPower.GALICK_GUN, 40),
        FRIEZA_BOSS("§5Freeza (Chefe)", true, KiPower.KIENZAN, 65),
        BROLY_BOSS("§2Broly Lendário (Chefe)", true, KiPower.BIG_BANG, 95),
        BEERUS_BOSS("§dBills - Deus da Destruição", true, KiPower.HAKAI, 150);

        public final String title;
        public final boolean hostile;
        public final KiPower signaturePower;
        public final int tpReward;

        NpcRole(String title, boolean hostile, KiPower signaturePower, int tpReward) {
            this.title = title;
            this.hostile = hostile;
            this.signaturePower = signaturePower;
            this.tpReward = tpReward;
        }
    }

    private final NpcRole role;
    private long lastTrainTick = 0;
    private int kiCooldown = 0;

    public DBZNpcEntity(EntityType<? extends PathfinderMob> type, Level level, NpcRole role) {
        super(type, level);
        this.role = role;
        this.setCustomName(Component.literal(role.title));
        this.setCustomNameVisible(true);
    }

    public static AttributeSupplier.Builder createAttributes(double health, double attackDamage) {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, health)
                .add(Attributes.MOVEMENT_SPEED, 0.34)
                .add(Attributes.ATTACK_DAMAGE, attackDamage)
                .add(Attributes.FOLLOW_RANGE, 32.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.2, true));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 12.0f));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        if (this.role != null && this.role.hostile) {
            this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide && this.role != null && this.role.hostile) {
            LivingEntity target = this.getTarget();
            if (target != null && target.isAlive()) {
                if (kiCooldown > 0) {
                    kiCooldown--;
                } else if (this.distanceToSqr(target) > 25.0) {
                    KiBlastEntity blast = new KiBlastEntity(this.level(), this, role.signaturePower,
                            (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE));
                    blast.setPos(this.getX(), this.getEyeY() - 0.1, this.getZ());
                    double dx = target.getX() - this.getX();
                    double dy = target.getEyeY() - blast.getY();
                    double dz = target.getZ() - this.getZ();
                    blast.shoot(dx, dy, dz, 1.6f, 1.5f);
                    this.level().addFreshEntity(blast);
                    kiCooldown = 65;
                }
            }
        }
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (!this.level().isClientSide && player instanceof ServerPlayer sp && !role.hostile) {
            long now = this.level().getGameTime();
            if (now - lastTrainTick < 400) {
                sp.displayClientMessage(Component.literal(role.title + "§f: Descanse um pouco antes de treinar de novo!"), true);
                return InteractionResult.SUCCESS;
            }
            lastTrainTick = now;
            sp.getCapability(PlayerStatsProvider.PLAYER_STATS).ifPresent(stats -> {
                stats.addTp(role.tpReward);
                ModEvents.syncToClient(sp, stats);
            });
            if (role == NpcRole.ROSHI_TRAINER) {
                sp.addItem(new ItemStack(ModItems.SENZU_BEAN.get(), 1));
                sp.displayClientMessage(Component.literal(role.title + "§f: Treine duro! Pegue esta Semente dos Deuses e +" + role.tpReward + " TP!"), false);
            } else {
                sp.displayClientMessage(Component.literal(role.title + "§f: Ótimo treino! Você ganhou +" + role.tpReward + " TP!"), false);
            }
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(player, hand);
    }

    @Override
    public void die(DamageSource cause) {
        super.die(cause);
        if (!this.level().isClientSide && role.hostile) {
            this.level().addFreshEntity(new ItemEntity(this.level(), this.getX(), this.getY(), this.getZ(),
                    new ItemStack(ModItems.DRAGON_BALL.get(), 1)));
            if (this.random.nextFloat() < 0.5f) {
                this.level().addFreshEntity(new ItemEntity(this.level(), this.getX(), this.getY(), this.getZ(),
                        new ItemStack(ModItems.SENZU_BEAN.get(), 2)));
            }
        }
    }
}
