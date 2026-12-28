package com.laman0.caliberforge.registry;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.inventory.MenuType;

import com.laman0.caliberforge.CaliberForge;
import com.laman0.caliberforge.menu.ArmoryBenchMenu;

public final class ModMenus {
	public static final MenuType<ArmoryBenchMenu> ARMORY_BENCH = Registry.register(
			BuiltInRegistries.MENU,
			CaliberForge.id("armory_bench"),
			new MenuType<>(ArmoryBenchMenu::new, FeatureFlagSet.of())
	);

	private ModMenus() {
	}

	public static void initialize() {
		CaliberForge.LOGGER.info("Registered Caliber & Forge menus.");
	}
}
