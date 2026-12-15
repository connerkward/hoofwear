package io.github.connerkward.hoofwear.client;

import io.github.connerkward.hoofwear.HoofCondition;
import io.github.connerkward.hoofwear.HoofWear;
import io.github.connerkward.hoofwear.HoofWearConfig;
import io.github.connerkward.hoofwear.HoofWearEntities;
import io.github.connerkward.hoofwear.HoofWearMod;
import io.github.connerkward.hoofwear.farrier.HoofWearFarrier;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterItemDecorationsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/** Client-only registration; never loaded on a dedicated server. */
@EventBusSubscriber(modid = HoofWearMod.MODID, value = Dist.CLIENT)
public final class HoofWearClient {
    private static final ResourceLocation DEFAULT_SHOE_ID = ResourceLocation.fromNamespaceAndPath("icys-better-horses", "horse_hooves_gear");

    private HoofWearClient() {}

    @SubscribeEvent
    public static void onRegisterScreens(RegisterMenuScreensEvent event) {
        event.register(HoofWearFarrier.FARRIER_STATION_MENU.get(), FarrierStationScreen::new);
    }

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(HoofWearEntities.THROWN_HORSESHOE.get(), ThrownHorseshoeRenderer::new);
    }

    @SubscribeEvent
    public static void onRegisterItemDecorations(RegisterItemDecorationsEvent event) {
        Item defaultShoe = BuiltInRegistries.ITEM.get(DEFAULT_SHOE_ID);
        if (defaultShoe != Items.AIR) {
            event.register(defaultShoe, HoofWearClient::renderShoeBar);
        }
        if (HoofWearConfig.SPEC.isLoaded()) {
            ResourceLocation cfgId = ResourceLocation.tryParse(HoofWearConfig.SHOE_ITEM.get());
            if (cfgId != null && !cfgId.equals(DEFAULT_SHOE_ID)) {
                Item cfgShoe = BuiltInRegistries.ITEM.get(cfgId);
                if (cfgShoe != Items.AIR) {
                    event.register(cfgShoe, HoofWearClient::renderShoeBar);
                }
            }
        }
    }

    /** Draws a vanilla-style durability bar on worn horseshoes (hidden at full condition). */
    private static boolean renderShoeBar(GuiGraphics gui, Font font, ItemStack stack, int x, int y) {
        if (!HoofCondition.hasItemCondition(stack)) return false;
        double c = HoofCondition.getItemCondition(stack);
        if (c >= HoofCondition.FULL - 0.05) return false;
        float ratio = Mth.clamp((float) (c / HoofCondition.FULL), 0.0F, 1.0F);
        int width = Math.round(13.0F * ratio);
        int color = Mth.hsvToRgb(ratio / 3.0F, 1.0F, 1.0F);
        int bx = x + 2;
        int by = y + 13;
        gui.fill(RenderType.guiOverlay(), bx, by, bx + 13, by + 2, 0xFF000000);
        gui.fill(RenderType.guiOverlay(), bx, by, bx + width, by + 1, color | 0xFF000000);
        return true;
    }

    @EventBusSubscriber(modid = HoofWearMod.MODID, value = Dist.CLIENT)
    public static final class ClientGameEvents {
        private ClientGameEvents() {}

        @SubscribeEvent
        public static void onItemTooltip(ItemTooltipEvent event) {
            ItemStack stack = event.getItemStack();
            if (!HoofCondition.hasItemCondition(stack) || !HoofWear.isShoeItem(stack)) return;
            double c = HoofCondition.getItemCondition(stack);
            int warn = HoofWearConfig.SPEC.isLoaded() ? HoofWearConfig.WARN_THRESHOLD.get() : 30;
            int crit = HoofWearConfig.SPEC.isLoaded() ? HoofWearConfig.CRITICAL_THRESHOLD.get() : 10;
            ChatFormatting fmt = c < crit ? ChatFormatting.RED : c < warn ? ChatFormatting.YELLOW : ChatFormatting.GREEN;
            event.getToolTip().add(Component.literal("Condition: " + HoofWear.describe(c)).withStyle(fmt));
        }
    }
}
