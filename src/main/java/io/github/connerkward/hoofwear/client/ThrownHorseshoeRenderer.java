package io.github.connerkward.hoofwear.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.connerkward.hoofwear.ThrownHorseshoe;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;

/** Draws the thrown shoe with the shoe item's own model (Icy's sprite), facing the camera and tumbling in place. */
public class ThrownHorseshoeRenderer extends EntityRenderer<ThrownHorseshoe> {
    private final ItemRenderer itemRenderer;

    public ThrownHorseshoeRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(ThrownHorseshoe shoe, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffer, int light) {
        pose.pushPose();
        pose.translate(0.0F, 0.1F, 0.0F);
        pose.mulPose(this.entityRenderDispatcher.cameraOrientation());                 // always face the viewer so the horseshoe shape reads
        pose.mulPose(Axis.YP.rotationDegrees(180.0F));
        pose.mulPose(Axis.ZP.rotationDegrees((shoe.tickCount + partialTick) * 40.0F)); // tumble in place like a thrown wheel
        pose.scale(1.6F, 1.6F, 1.6F);
        this.itemRenderer.renderStatic(shoe.getItem(), ItemDisplayContext.GROUND, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, pose, buffer, shoe.level(), shoe.getId());
        pose.popPose();
        super.render(shoe, yaw, partialTick, pose, buffer, light);
    }

    @Override
    public ResourceLocation getTextureLocation(ThrownHorseshoe shoe) {
        return InventoryMenu.BLOCK_ATLAS;
    }
}
