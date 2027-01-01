package com.laman0.caliberforge.client.mixin;

import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;

import com.laman0.caliberforge.client.SniperScopeOverlay;
import com.laman0.caliberforge.client.ZoomManager;
import com.laman0.caliberforge.item.AimPose;
import com.laman0.caliberforge.item.GunItem;
import com.laman0.caliberforge.item.SniperRifleItem;

/**
 * Shouldered (ADS) pose of firearms in first person, plus hiding the sniper rifle behind its scope.
 *
 * <p>When the main hand holds a gun, the pose stack receives the gun's aim transform right before
 * the item model is submitted: the gun rises from the bottom corner to the centre of the screen,
 * level and with its sight on the crosshair, then lowers back when the aim progress eases to
 * zero. For the sniper rifle, once the screen has darkened to the scope view the whole arm and
 * rifle render is skipped (the scope overlay drawn by the HUD replaces it).</p>
 */
@Mixin(FirstPersonHandsAndItemsRenderer.class)
public abstract class FirstPersonHandsAndItemsRendererMixin {
	// Scratch quaternions reused every frame to avoid allocating while aiming.
	private static final Quaternionf IDENTITY = new Quaternionf();
	private static final Quaternionf AIM_ROTATION = new Quaternionf();

	/**
	 * Hides the first-person arm and sniper rifle once the scope view has taken over. Cancelling
	 * at the head of the method is safe because nothing has been pushed onto the pose stack yet.
	 */
	@Inject(method = "submitArmWithItem", at = @At("HEAD"), cancellable = true)
	private void caliberforge$hideRifleBehindScope(
			PlayerRenderState playerState,
			FirstPersonHandsAndItemsRenderState state,
			float partialTicks,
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
		if (hand != InteractionHand.MAIN_HAND || !(itemStack.getItem() instanceof SniperRifleItem)) {
			return;
		}

		if (SniperScopeOverlay.hidesRifle(partialTicks)) {
			ci.cancel();
		}
	}

	@Inject(
			method = "submitArmWithItem",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/client/renderer/item/ItemStackRenderState;submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;III)V",
					shift = At.Shift.BEFORE
			)
	)
	private void caliberforge$applyAimPose(
			PlayerRenderState playerState,
			FirstPersonHandsAndItemsRenderState state,
			float partialTicks,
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
		if (hand != InteractionHand.MAIN_HAND || !(itemStack.getItem() instanceof GunItem gun)) {
			return;
		}

		float progress = ZoomManager.aimProgress(partialTicks);

		if (progress <= 0.0001F) {
			return;
		}

		AvatarRenderState avatar = playerState.avatarRenderState;

		if (avatar == null) {
			return;
		}

		AimPose pose = gun.aimPose(avatar.mainArm == HumanoidArm.LEFT);
		AIM_ROTATION.set(pose.rotationX(), pose.rotationY(), pose.rotationZ(), pose.rotationW()).normalize();
		AIM_ROTATION.slerp(IDENTITY, 1.0F - progress);
		poseStack.translate(pose.offsetX() * progress, pose.offsetY() * progress, pose.offsetZ() * progress);
		poseStack.rotate(AIM_ROTATION);
	}
}
