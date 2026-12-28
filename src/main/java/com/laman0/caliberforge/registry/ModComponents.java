package com.laman0.caliberforge.registry;

import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;

import net.fabricmc.fabric.api.item.v1.ItemComponentTooltipProviderRegistry;

import com.laman0.caliberforge.CaliberForge;
import com.laman0.caliberforge.item.GunSpec;
import com.laman0.caliberforge.item.GunState;

public final class ModComponents {
	public static final DataComponentType<GunSpec> GUN_SPEC = Registry.register(
			BuiltInRegistries.DATA_COMPONENT_TYPE,
			CaliberForge.id("gun_spec"),
			DataComponentType.<GunSpec>builder()
					.persistent(GunSpec.CODEC)
					.networkSynchronized(GunSpec.STREAM_CODEC)
					.build()
	);

	public static final DataComponentType<GunState> GUN_STATE = Registry.register(
			BuiltInRegistries.DATA_COMPONENT_TYPE,
			CaliberForge.id("gun_state"),
			DataComponentType.<GunState>builder()
					.persistent(GunState.CODEC)
					.networkSynchronized(GunState.STREAM_CODEC)
					.build()
	);

	private ModComponents() {
	}

	public static void initialize() {
		ItemComponentTooltipProviderRegistry.addAfter(DataComponents.DAMAGE, GUN_SPEC);
		ItemComponentTooltipProviderRegistry.addAfter(GUN_SPEC, GUN_STATE);
		CaliberForge.LOGGER.info("Registered Caliber & Forge data components.");
	}
}
