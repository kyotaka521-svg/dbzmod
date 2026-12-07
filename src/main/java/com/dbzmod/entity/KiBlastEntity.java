package com.dbzmod.entity;

import com.dbzmod.capability.KiPower;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import org.joml.Vector3f;

public class KiBlastEntity extends ThrowableProjectile {
    private static final EntityDataAccessor<Integer> POWER_ORDINAL =
            SynchedEntityData.defineId(KiBlastEntity.class, EntityDataSerializers.INT);

    private float damage = 10f;

    public KiBlastEntity(EntityType<? extends ThrowableProjectile> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
    }

    public KiBlastEntity(Level level, LivingEntity shooter, KiPower power, float calculatedDamage) {
        super(ModEntities.KI_BLAST.get(), shooter, level);
        this.setNoGravity(true);
        this.damage = calculatedDamage;
        this.entityData.set(POWER_ORDINAL, power.ordinal());
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(POWER_ORDINAL, 0);
    }

    public KiPower getPower() {
        int idx = this.entityData.get(POWER_ORDINAL);
        KiPower[] values = KiPower.values();
        return (idx >= 0 && idx < values.length) ? values[idx] : KiPower.KI_BLAST;
    }

    @Override
    public void tick() {
        super.tick();
        KiPower power = getPower();
        if (this.level().isClientSide) {
            Vector3f color = new Vector3f(power.getR(), power.getG(), power.getB());
            float scale = power == KiPower.SPIRIT_BOMB ? 3.5f : (power == KiPower.KI_BLAST ? 1.2f : 2.2f);
            for (int i = 0; i < 6; i++) {
                double ox = (this.random.nextDouble() - 0.5) * 0.4;
                double oy = (this.random.nextDouble() - 0.5) * 0.4;
                double oz = (this.random.nextDouble() - 0.5) * 0.4;
                this.level().addParticle(new DustParticleOptions(color, scale),
                        this.getX() + ox, this.getY() + oy, this.getZ() + oz, 0, 0, 0);
            }
            if (power != KiPower.KI_BLAST) {
                this.level().addParticle(ParticleTypes.ELECTRIC_SPARK, this.getX(), this.getY(), this.getZ(), 0, 0, 0);
            }
        }
        if (!this.level().isClientSide && this.tickCount > 100) {
            this.discard();
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (!this.level().isClientSide) {
            result.getEntity().hurt(this.damageSources().indirectMagic(this, this.getOwner()), this.damage);
            explodeAndDiscard();
        }
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!this.level().isClientSide) {
            explodeAndDiscard();
        }
    }

    private void explodeAndDiscard() {
        KiPower power = getPower();
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.EXPLOSION_EMITTER, this.getX(), this.getY(), this.getZ(), 1, 0, 0, 0, 0);
            Vector3f color = new Vector3f(power.getR(), power.getG(), power.getB());
            serverLevel.sendParticles(new DustParticleOptions(color, 2.5f),
                    this.getX(), this.getY(), this.getZ(), 35, 1.2, 1.2, 1.2, 0.1);
        }
        this.level().explode(this, this.getX(), this.getY(), this.getZ(),
                power.getExplosionRadius(), Level.ExplosionInteraction.NONE);
        this.playSound(SoundEvents.GENERIC_EXPLODE, 1.2f, 1.0f);
        this.discard();
    }
}
