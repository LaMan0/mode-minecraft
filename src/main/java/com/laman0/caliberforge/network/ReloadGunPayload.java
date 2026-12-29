package com.laman0.caliberforge.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import com.laman0.caliberforge.CaliberForge;

/**
 * Client to server request to reload the gun held in the main hand (bound to R by default).
 */
public record ReloadGunPayload() implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<ReloadGunPayload> TYPE = new CustomPacketPayload.Type<>(CaliberForge.id("reload_gun"));

	public static final StreamCodec<RegistryFriendlyByteBuf, ReloadGunPayload> CODEC = StreamCodec.unit(new ReloadGunPayload());

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
