package ru.tirro.galda;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

public class GoldIngotProjectile extends ThrowableItemProjectile {
    public GoldIngotProjectile(EntityType<? extends GoldIngotProjectile> type, Level level) {
        super(type, level);
    }
    public GoldIngotProjectile(Level level, LivingEntity owner) {
        super(GaldaMod.GOLD_INGOT_PROJECTILE.get(), owner, level);
    }
    @Override protected Item getDefaultItem() { return Items.GOLD_INGOT; }
    @Override protected void onHit(HitResult result) {
        super.onHit(result);
        if (!level().isClientSide && result.getType() == HitResult.Type.ENTITY
                && result instanceof EntityHitResult hit && hit.getEntity() instanceof LivingEntity living) {
            living.hurt(damageSources().thrown(this, getOwner()), 6.0F);
        }
        if (!level().isClientSide) discard();
    }
}
