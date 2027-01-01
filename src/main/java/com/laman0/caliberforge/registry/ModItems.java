package com.laman0.caliberforge.registry;

import java.util.function.Function;

import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.WrittenBookItem;

import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;

import com.laman0.caliberforge.CaliberForge;
import com.laman0.caliberforge.item.GuideBook;
import com.laman0.caliberforge.item.PumpShotgunItem;
import com.laman0.caliberforge.item.SmgItem;
import com.laman0.caliberforge.item.SniperRifleItem;
import com.laman0.caliberforge.item.TacticalPistolItem;

public final class ModItems {
	public static final Item RAW_LEAD = register("raw_lead", Item::new, new Item.Properties());
	public static final Item RAW_TITANIUM = register("raw_titanium", Item::new, new Item.Properties());
	public static final Item RAW_SULFUR = register("raw_sulfur", Item::new, new Item.Properties());
	public static final Item RAW_NITRE = register("raw_nitre", Item::new, new Item.Properties());

	public static final Item LEAD_INGOT = register("lead_ingot", Item::new, new Item.Properties());
	public static final Item TITANIUM_INGOT = register("titanium_ingot", Item::new, new Item.Properties().rarity(Rarity.UNCOMMON));
	public static final Item SULFUR_INGOT = register("sulfur_ingot", Item::new, new Item.Properties());
	public static final Item NITRE_INGOT = register("nitre_ingot", Item::new, new Item.Properties());

	public static final Item LEAD_NUGGET = register("lead_nugget", Item::new, new Item.Properties());
	public static final Item TITANIUM_NUGGET = register("titanium_nugget", Item::new, new Item.Properties());
	public static final Item SULFUR_NUGGET = register("sulfur_nugget", Item::new, new Item.Properties());
	public static final Item NITRE_NUGGET = register("nitre_nugget", Item::new, new Item.Properties());

	public static final Item ENHANCED_GUNPOWDER = register("enhanced_gunpowder", Item::new, new Item.Properties());

	public static final Item LIGHT_ROUNDS = register("light_rounds", Item::new, new Item.Properties());
	public static final Item SHOTGUN_SHELLS = register("shotgun_shells", Item::new, new Item.Properties());
	public static final Item HEAVY_ROUNDS = register("heavy_rounds", Item::new, new Item.Properties().rarity(Rarity.UNCOMMON));

	public static final Item TACTICAL_PISTOL = register("tactical_pistol", TacticalPistolItem::new,
			new Item.Properties().stacksTo(1).rarity(Rarity.COMMON));
	public static final Item SMG = register("smg", SmgItem::new,
			new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON));
	public static final Item PUMP_SHOTGUN = register("pump_shotgun", PumpShotgunItem::new,
			new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON));
	public static final Item SNIPER_RIFLE = register("sniper_rifle", SniperRifleItem::new,
			new Item.Properties().stacksTo(1).rarity(Rarity.RARE));
	public static final Item GUIDE_BOOK = register("guide_book", WrittenBookItem::new,
			new Item.Properties().stacksTo(1).component(DataComponents.WRITTEN_BOOK_CONTENT, GuideBook.content()));

	public static final ResourceKey<CreativeModeTab> CREATIVE_TAB_KEY = ResourceKey.create(
			BuiltInRegistries.CREATIVE_MODE_TAB.key(), CaliberForge.id("caliberforge"));

	public static final CreativeModeTab CREATIVE_TAB = FabricCreativeModeTab.builder()
			.icon(() -> new ItemStack(ModItems.SNIPER_RIFLE))
			.title(Component.translatable("itemGroup.caliberforge"))
			.displayItems((parameters, output) -> {
				output.accept(ModBlocks.ARMORY_BENCH);
				output.accept(ModBlocks.LEAD_ORE);
				output.accept(ModBlocks.DEEPSLATE_LEAD_ORE);
				output.accept(ModBlocks.TITANIUM_ORE);
				output.accept(ModBlocks.DEEPSLATE_TITANIUM_ORE);
				output.accept(ModBlocks.SULFUR_ORE);
				output.accept(ModBlocks.NITRE_ORE);
				output.accept(ModBlocks.DEEPSLATE_NITRE_ORE);
				output.accept(ModBlocks.RAW_LEAD_BLOCK);
				output.accept(ModBlocks.RAW_TITANIUM_BLOCK);
				output.accept(ModBlocks.RAW_SULFUR_BLOCK);
				output.accept(ModBlocks.RAW_NITRE_BLOCK);
				output.accept(ModBlocks.LEAD_BLOCK);
				output.accept(ModBlocks.TITANIUM_BLOCK);
				output.accept(ModBlocks.SULFUR_BLOCK);
				output.accept(ModBlocks.NITRE_BLOCK);
				output.accept(RAW_LEAD);
				output.accept(RAW_TITANIUM);
				output.accept(RAW_SULFUR);
				output.accept(RAW_NITRE);
				output.accept(LEAD_INGOT);
				output.accept(TITANIUM_INGOT);
				output.accept(SULFUR_INGOT);
				output.accept(NITRE_INGOT);
				output.accept(LEAD_NUGGET);
				output.accept(TITANIUM_NUGGET);
				output.accept(SULFUR_NUGGET);
				output.accept(NITRE_NUGGET);
				output.accept(ENHANCED_GUNPOWDER);
				output.accept(LIGHT_ROUNDS);
				output.accept(SHOTGUN_SHELLS);
				output.accept(HEAVY_ROUNDS);
				output.accept(TACTICAL_PISTOL);
				output.accept(SMG);
				output.accept(PUMP_SHOTGUN);
				output.accept(SNIPER_RIFLE);
				output.accept(GUIDE_BOOK);
			})
			.build();

	private ModItems() {
	}

	private static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, CaliberForge.id(name));
		return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
	}

	public static void initialize() {
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, CREATIVE_TAB_KEY, CREATIVE_TAB);
		CaliberForge.LOGGER.info("Registered Caliber & Forge items and creative tab.");
	}
}
