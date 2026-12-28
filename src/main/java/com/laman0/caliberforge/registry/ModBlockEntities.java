package com.laman0.caliberforge.registry;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;

import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;

import com.laman0.caliberforge.CaliberForge;
import com.laman0.caliberforge.block.ArmoryBenchBlockEntity;

public final class ModBlockEntities {
	public static final BlockEntityType<ArmoryBenchBlockEntity> ARMORY_BENCH = Registry.register(
			BuiltInRegistries.BLOCK_ENTITY_TYPE,
			CaliberForge.id("armory_bench"),
			FabricBlockEntityTypeBuilder.create(ArmoryBenchBlockEntity::new, ModBlocks.ARMORY_BENCH).build()
	);

	private ModBlockEntities() {
	}

	public static void initialize() {
		CaliberForge.LOGGER.info("Registered Caliber & Forge block entities.");
	}
}
