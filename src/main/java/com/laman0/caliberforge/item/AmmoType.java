package com.laman0.caliberforge.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;

import com.laman0.caliberforge.registry.ModItems;

/**
 * The three calibers used by the firearms of Caliber &amp; Forge.
 */
public enum AmmoType {
	LIGHT("tooltip.caliberforge.ammo.light"),
	SHELL("tooltip.caliberforge.ammo.shell"),
	HEAVY("tooltip.caliberforge.ammo.heavy");

	private final String translationKey;

	AmmoType(String translationKey) {
		this.translationKey = translationKey;
	}

	public String translationKey() {
		return this.translationKey;
	}

	public Component displayName() {
		return Component.translatable(this.translationKey);
	}

	public Item item() {
		return switch (this) {
			case LIGHT -> ModItems.LIGHT_ROUNDS;
			case SHELL -> ModItems.SHOTGUN_SHELLS;
			case HEAVY -> ModItems.HEAVY_ROUNDS;
		};
	}
}
