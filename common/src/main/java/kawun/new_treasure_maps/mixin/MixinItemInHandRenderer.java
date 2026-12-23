package kawun.new_treasure_maps.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import kawun.new_treasure_maps.client.render.MapRenderer;
import kawun.new_treasure_maps.client.utils.HandHelper;
import kawun.new_treasure_maps.items.Items;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FirstPersonHandsAndItemsRenderer.class)
public class MixinItemInHandRenderer {


    @Unique
    private boolean newTreasureMaps$popPose = false;

    @Inject(at = @At("HEAD"), method = "submitArmWithItem", cancellable = true)
    private void renderArmWithItem(
          PlayerRenderState playerState,
          FirstPersonHandsAndItemsRenderState state,
          float frameInterp,
          float xRot,
          InteractionHand hand,
          float attack,
          ItemStack itemStack,
          float inverseArmHeight,
          PoseStack poseStack,
          SubmitNodeCollector submitNodeCollector,
          int lightCoords,
          CallbackInfo ci
    ) {
        if (newTreasureMaps$popPose) {
            poseStack.popPose();
            newTreasureMaps$popPose = false;
        }

        if (hand == MapRenderer.hideHand) {
            if (MapRenderer.hideTime == 1) {
                ci.cancel();
            } else {
                if (hand == InteractionHand.MAIN_HAND) {
                    newTreasureMaps$popPose = true;
                    poseStack.pushPose();
                }
                poseStack.translate(0, MapRenderer.hideTime * -0.5f, 0);
                if (itemStack.is(Items.TREASURE_MAP)) {
                    AbstractClientPlayer player = Minecraft.getInstance().player;
                    HumanoidArm arm = (hand == InteractionHand.MAIN_HAND) ? player.getMainArm() : player.getMainArm().getOpposite();
                    HandHelper.renderState = playerState.avatarRenderState;
                    MapRenderer.renderClosedMap(itemStack, poseStack, arm, submitNodeCollector, lightCoords);
                    ci.cancel();
                }
            }
            return;
        }

        if (!itemStack.is(Items.TREASURE_MAP)) {
            HandHelper.renderState = playerState.avatarRenderState;
            MapRenderer.setLastItem(hand, null);
            return;
        }

        poseStack.pushPose();
        HandHelper.renderState = playerState.avatarRenderState;
        MapRenderer.render(Minecraft.getInstance().player, hand, attack, itemStack, inverseArmHeight, poseStack, submitNodeCollector, lightCoords);
        poseStack.popPose();

        ci.cancel();
    }

}