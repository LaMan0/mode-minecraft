package com.laman0.caliberforge.registry;

import java.util.function.Function;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

import com.laman0.caliberforge.CaliberForge;
import com.laman0.caliberforge.block.ArmoryBenchBlock;

public final class ModBlocks {
	public static final Block LEAD_ORE = register("lead_ore", Block::new,
			BlockBehaviour.Properties.of().mapColor(MapColor.STONE).sound(SoundType.STONE).strength(3.0F, 3.0F).requiresCorrectToolForDrops());
	public static final Block DEEPSLATE_LEAD_ORE = register("deepslate_lead_ore", Block::new,
			BlockBehaviour.Properties.of().mapColor(MapColor.DEEPSLATE).sound(SoundType.DEEPSLATE).strength(4.5F, 3.0F).requiresCorrectToolForDrops());
	public static final Block TITANIUM_ORE = register("titanium_ore", Block::new,
			BlockBehaviour.Properties.of().mapColor(MapColor.STONE).sound(SoundType.STONE).strength(4.0F, 4.0F).requiresCorrectToolForDrops());
	public static final Block DEEPSLATE_TITANIUM_ORE = register("deepslate_titanium_ore", Block::new,
			BlockBehaviour.Properties.of().mapColor(MapColor.DEEPSLATE).sound(SoundType.DEEPSLATE).strength(5.0F, 4.0F).requiresCorrectToolForDrops());
	public static final Block SULFUR_ORE = register("sulfur_ore", Block::new,
			BlockBehaviour.Properties.of().mapColor(MapColor.NETHER).sound(SoundType.NETHERRACK).strength(3.0F, 3.0F).requiresCorrectToolForDrops());
	public static final Block NITRE_ORE = register("nitre_ore", Block::new,
			BlockBehaviour.Properties.of().mapColor(MapColor.STONE).sound(SoundType.STONE).strength(3.0F, 3.0F).requiresCorrectToolForDrops());
	public static final Block DEEPSLATE_NITRE_ORE = register("deepslate_nitre_ore", Block::new,
			BlockBehaviour.Properties.of().mapColor(MapColor.DEEPSLATE).sound(SoundType.DEEPSLATE).strength(4.5F, 3.0F).requiresCorrectToolForDrops());

	public static final Block RAW_LEAD_BLOCK = register("raw_lead_block", Block::new,
			BlockBehaviour.Properties.of().mapColor(MapColor.METAL).sound(SoundType.STONE).strength(5.0F, 6.0F).requiresCorrectToolForDrops());
	public static final Block RAW_TITANIUM_BLOCK = register("raw_titanium_block", Block::new,
			BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).sound(SoundType.STONE).strength(5.0F, 6.0F).requiresCorrectToolForDrops());
	public static final Block RAW_SULFUR_BLOCK = register("raw_sulfur_block", Block::new,
			BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).sound(SoundType.STONE).strength(4.0F, 5.0F).requiresCorrectToolForDrops());
	public static final Block RAW_NITRE_BLOCK = register("raw_nitre_block", Block::new,
			BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).sound(SoundType.STONE).strength(4.0F, 5.0F).requiresCorrectToolForDrops());

	public static final Block LEAD_BLOCK = register("lead_block", Block::new,
			BlockBehaviour.Properties.of().mapColor(MapColor.METAL).sound(SoundType.METAL).strength(5.0F, 6.0F).requiresCorrectToolForDrops());
	public static final Block TITANIUM_BLOCK = register("titanium_block", Block::new,
			BlockBehaviour.Properties.of().mapColor(MapColor.METAL).sound(SoundType.METAL).strength(6.0F, 8.0F).requiresCorrectToolForDrops());
	public static final Block SULFUR_BLOCK = register("sulfur_block", Block::new,
			BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).sound(SoundType.METAL).strength(4.0F, 4.0F).requiresCorrectToolForDrops());
	public static final Block NITRE_BLOCK = register("nitre_block", Block::new,
			BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).sound(SoundType.METAL).strength(4.0F, 4.0F).requiresCorrectToolForDrops());

	public static final Block ARMORY_BENCH = register("armory_bench", ArmoryBenchBlock::new,
			BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).sound(SoundType.WOOD).strength(3.5F));

	private ModBlocks() {
	}

	private static Block register(String name, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties properties) {
		ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, CaliberForge.id(name));
		Block block = factory.apply(properties.setId(blockKey));
		Registry.register(BuiltInRegistries.BLOCK, blockKey, block);

		ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, CaliberForge.id(name));
		BlockItem blockItem = new BlockItem(block, new Item.Properties().useBlockDescriptionPrefix().setId(itemKey));
		Registry.register(BuiltInRegistries.ITEM, itemKey, blockItem);

		return block;
	}

	public static void initialize() {
		CaliberForge.LOGGER.info("Registered Caliber & Forge blocks.");
	}
}
