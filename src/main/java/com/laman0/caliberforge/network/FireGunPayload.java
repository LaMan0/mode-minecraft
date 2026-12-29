package com.laman0.caliberforge.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import com.laman0.caliberforge.CaliberForge;

/**
 * Client to server request to fire the gun held in the given hand.
 * The server checks the cooldown, the magazine and the reload state before firing.
 */
public record FireGunPayload(int hand) implements CustomPacketPayload {
	public static final int MAIN_HAND = 0;
	public static final int OFF_HAND = 1;

	public static final CustomPacketPayload.Type<FireGunPayload> TYPE = new CustomPacketPayload.Type<>(CaliberForge.id("fire_gun"));

	public static final StreamCodec<RegistryFriendlyByteBuf, FireGunPayload> CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT,
			FireGunPayload::hand,
			FireGunPayload::new
	);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
