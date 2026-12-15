package io.github.connerkward.hoofwear;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.registries.BuiltInRegistries;

/**
 * A thrown horseshoe: a real projectile entity that carries the shoe item (drawn flat and spinning by the client renderer).
 * Hitting a lightning rod (copper rod) makes a dink; wherever it lands the shoe drops as an item to pick up again.
 */
public class ThrownHorseshoe extends ThrowableItemProjectile {
    public ThrownHorseshoe(EntityType<? extends ThrownHorseshoe> type, Level level) {
        super(type, level);
    }

    public ThrownHorseshoe(Level level, LivingEntity owner) {
        super(HoofWearEntities.THROWN_HORSESHOE.get(), owner, level);
    }

    @Override
    protected Item getDefaultItem() {
        ResourceLocation id = ResourceLocation.tryParse(HoofWearConfig.SHOE_ITEM.get());
        Item item = id == null ? Items.AIR : BuiltInRegistries.ITEM.get(id);
        return item == null || item == Items.AIR ? Items.IRON_INGOT : item;
    }

    @Override
    protected double getDefaultGravity() {
        return 0.04;
    }

    @Override
    protected void onHit(HitResult hit) {
        if (level().isClientSide) return;
        Vec3 at = hit.getLocation();
        boolean rod = false;
        if (hit instanceof BlockHitResult block) {
            at = at.add(Vec3.atLowerCornerOf(block.getDirection().getNormal()).scale(0.15));
            BlockPos pos = block.getBlockPos();
            rod = level().getBlockState(pos).is(Blocks.LIGHTNING_ROD);
        }
        if (rod) {
            level().playSound(null, at.x, at.y, at.z, SoundEvents.COPPER_HIT, SoundSource.BLOCKS, 1.5F, 1.9F); // dink
        } else {
            level().playSound(null, at.x, at.y, at.z, SoundEvents.CHAIN_HIT, SoundSource.BLOCKS, 0.7F, 1.0F);
        }
        if (HoofWearConfig.PITCH_DROP_ITEM.get()) {
            ItemEntity drop = new ItemEntity(level(), at.x, at.y, at.z, getItem().copy(), 0, 0, 0);
            drop.setPickUpDelay(10);
            level().addFreshEntity(drop);
        }
        discard();
    }
}
