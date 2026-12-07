package com.dbzmod.entity;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import org.joml.Vector3f;

public class KiBlastEntity extends ThrowableProjectile {
    private static final EntityDataAccessor<Integer> COLOR = SynchedEntityData.defineId(KiBlastEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> BLAST_SIZE = SynchedEntityData.defineId(KiBlastEntity.class, EntityDataSerializers.FLOAT);

    private float damage = 10.0f;
    private int life = 0;

    public KiBlastEntity(EntityType<? extends ThrowableProjectile> type, Level level) {
        super(type, level);
    }

    public KiBlastEntity(EntityType<? extends ThrowableProjectile> type, LivingEntity shooter, Level level, float damage, int color, float size) {
        super(type, shooter, level);
        this.damage = damage;
        this.entityData.set(COLOR, color);
        this.entityData.set(BLAST_SIZE, size);
        this.setNoGravity(true);
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(COLOR, 0x55CCFF);
        this.entityData.define(BLAST_SIZE, 1.0f);
    }

    public int getBlastColor() {
        return this.entityData.get(COLOR);
    }

    public float getBlastSize() {
        return this.entityData.get(BLAST_SIZE);
    }

    @Override
    public void tick() {
        super.tick();
        life++;
        if (life > 100 && !this.level().isClientSide) {
            this.discard();
            return;
        }
        int c = getBlastColor();
        float r = ((c >> 16) & 0xFF) / 255.0f;
        float g = ((c >> 8) & 0xFF) / 255.0f;
        float b = (c & 0xFF) / 255.0f;
        if (this.level().isClientSide) {
            this.level().addParticle(new DustParticleOptions(new Vector3f(r, g, b), getBlastSize()),
                    this.getX(), this.getY(), this.getZ(), 0, 0, 0);
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (!this.level().isClientSide && result.getEntity() != this.getOwner()) {
            result.getEntity().hurt(this.damageSources().magic(), this.damage);
        }
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!this.level().isClientSide) {
            float radius = Math.min(4.0f, getBlastSize() * 1.4f);
            this.level().explode(this.getOwner(), this.getX(), this.getY(), this.getZ(), radius, Level.ExplosionInteraction.NONE);
            if (this.level() instanceof ServerLevel sl) {
                int c = getBlastColor();
                float r = ((c >> 16) & 0xFF) / 255.0f;
                float g = ((c >> 8) & 0xFF) / 255.0f;
                float b = (c & 0xFF) / 255.0f;
                sl.sendParticles(new DustParticleOptions(new Vector3f(r, g, b), 2.0f), this.getX(), this.getY(), this.getZ(), 25, 0.6, 0.6, 0.6, 0.1);
            }
            this.discard();
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putFloat("damage", damage);
        tag.putInt("color", getBlastColor());
        tag.putFloat("size", getBlastSize());
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("damage")) damage = tag.getFloat("damage");
        if (tag.contains("color")) entityData.set(COLOR, tag.getInt("color"));
        if (tag.contains("size")) entityData.set(BLAST_SIZE, tag.getFloat("size"));
    }
}
