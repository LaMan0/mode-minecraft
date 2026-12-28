package com.laman0.caliberforge.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import com.laman0.caliberforge.CaliberForge;

/**
 * Server to client feedback sent for every shot so the client can apply camera recoil.
 */
public record GunFeedbackPayload(float recoilDegrees) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<GunFeedbackPayload> TYPE = new CustomPacketPayload.Type<>(CaliberForge.id("gun_feedback"));

	public static final StreamCodec<RegistryFriendlyByteBuf, GunFeedbackPayload> CODEC = StreamCodec.composite(
			ByteBufCodecs.FLOAT,
			GunFeedbackPayload::recoilDegrees,
			GunFeedbackPayload::new
	);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
