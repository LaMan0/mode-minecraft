package com.laman0.caliberforge;

import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.laman0.caliberforge.item.GuideBookGiver;
import com.laman0.caliberforge.item.GunService;
import com.laman0.caliberforge.network.ModNetworking;
import com.laman0.caliberforge.registry.ModBlockEntities;
import com.laman0.caliberforge.registry.ModBlocks;
import com.laman0.caliberforge.registry.ModComponents;
import com.laman0.caliberforge.registry.ModEntityTypes;
import com.laman0.caliberforge.registry.ModItems;
import com.laman0.caliberforge.registry.ModMenus;
import com.laman0.caliberforge.registry.ModParticles;
import com.laman0.caliberforge.registry.ModRecipes;
import com.laman0.caliberforge.registry.ModSounds;
import com.laman0.caliberforge.world.ModWorldgen;

public final class CaliberForge implements ModInitializer {
	public static final String MOD_ID = "caliberforge";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		ModComponents.initialize();
		ModBlocks.initialize();
		ModItems.initialize();
		ModBlockEntities.initialize();
		ModRecipes.initialize();
		ModMenus.initialize();
		ModEntityTypes.initialize();
		ModParticles.initialize();
		ModSounds.initialize();
		ModNetworking.initialize();
		ModWorldgen.initialize();
		GuideBookGiver.initialize();
		GunService.registerEvents();
		LOGGER.info("Caliber & Forge loaded.");
	}
}
