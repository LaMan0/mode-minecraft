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

import com.laman0.caliberforge.client.ZoomManager;
import com.laman0.caliberforge.item.AimPose;
import com.laman0.caliberforge.item.GunItem;

/**
 * Shouldered (ADS) pose of firearms in first person. When the main hand holds a gun, the pose
 * stack receives the gun's aim transform right before the item model is submitted: the gun rises
 * from the bottom corner to the centre of the screen while right click is held, then lowers back
 * when the aim progress eases to zero.
 */
@Mixin(FirstPersonHandsAndItemsRenderer.class)
public abstract class FirstPersonHandsAndItemsRendererMixin {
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
		Quaternionf rotation = new Quaternionf(pose.rotationX(), pose.rotationY(), pose.rotationZ(), pose.rotationW());
		rotation.slerp(new Quaternionf(0.0F, 0.0F, 0.0F, 1.0F), 1.0F - progress);
		poseStack.translate(pose.offsetX() * progress, pose.offsetY() * progress, pose.offsetZ() * progress);
		poseStack.rotate(rotation);
	}
}
