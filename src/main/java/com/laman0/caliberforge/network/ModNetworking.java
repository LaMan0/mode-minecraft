package com.laman0.caliberforge.network;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import com.laman0.caliberforge.CaliberForge;
import com.laman0.caliberforge.item.GunItem;
import com.laman0.caliberforge.item.GunService;

public final class ModNetworking {
	private ModNetworking() {
	}

	public static void initialize() {
		PayloadTypeRegistry.serverboundPlay().register(FireGunPayload.TYPE, FireGunPayload.CODEC);
		PayloadTypeRegistry.serverboundPlay().register(ReloadGunPayload.TYPE, ReloadGunPayload.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(GunFeedbackPayload.TYPE, GunFeedbackPayload.CODEC);

		ServerPlayNetworking.registerGlobalReceiver(FireGunPayload.TYPE, (payload, context) -> {
			ServerPlayer player = context.player();
			InteractionHand hand = handFromId(payload.hand());
			ItemStack stack = player.getItemInHand(hand);

			if (stack.getItem() instanceof GunItem) {
				// GunService.fire enforces the fire cooldown, the magazine and the reload state.
				GunService.fire(player.level(), player, hand, payload.aiming());
			}
		});

		ServerPlayNetworking.registerGlobalReceiver(ReloadGunPayload.TYPE, (payload, context) -> {
			ServerPlayer player = context.player();
			InteractionHand hand = handFromId(payload.hand());
			ItemStack stack = player.getItemInHand(hand);

			if (stack.getItem() instanceof GunItem) {
				GunService.startReload(player.level(), player, hand);
			}
		});

		CaliberForge.LOGGER.info("Registered Caliber & Forge network payloads.");
	}

	private static InteractionHand handFromId(int id) {
		return id == FireGunPayload.OFF_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
	}
}
