package io.github.connerkward.hoofwear;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.bus.api.SubscribeEvent;

/** Right-click in the air with the shoe item throws a {@link ThrownHorseshoe}. */
public final class HoofWearPitching {
    private HoofWearPitching() {}

    @SubscribeEvent
    public static void onThrow(PlayerInteractEvent.RightClickItem event) {
        if (event.getLevel().isClientSide || !HoofWearConfig.PITCH_ENABLED.get()) return;
        ItemStack held = event.getItemStack();
        if (!HoofWear.isShoeItem(held)) return;
        Player player = event.getEntity();
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        if (player.getCooldowns().isOnCooldown(held.getItem())) return;

        Level level = event.getLevel();
        ItemStack thrown = held.copyWithCount(1);
        ThrownHorseshoe shoe = new ThrownHorseshoe(level, player);
        shoe.setItem(thrown);
        shoe.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, HoofWearConfig.PITCH_SPEED.get().floatValue(), 1.0F);
        level.addFreshEntity(shoe);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.SNOWBALL_THROW, SoundSource.PLAYERS, 0.5F, 0.6F);
        player.getCooldowns().addCooldown(held.getItem(), 8);
        if (!player.getAbilities().instabuild) held.shrink(1);
    }
}
