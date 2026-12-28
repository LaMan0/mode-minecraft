package com.laman0.caliberforge.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import com.laman0.caliberforge.CaliberForge;

/**
 * Client to server request to reload the gun held in the given hand (bound to R by default).
 */
public record ReloadGunPayload(int hand) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<ReloadGunPayload> TYPE = new CustomPacketPayload.Type<>(CaliberForge.id("reload_gun"));

	public static final StreamCodec<RegistryFriendlyByteBuf, ReloadGunPayload> CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT,
			ReloadGunPayload::hand,
			ReloadGunPayload::new
	);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
