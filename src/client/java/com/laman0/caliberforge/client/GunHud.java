package com.laman0.caliberforge.client;

import java.util.Locale;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;

import com.laman0.caliberforge.item.AmmoType;
import com.laman0.caliberforge.item.GunItem;
import com.laman0.caliberforge.item.GunSpec;
import com.laman0.caliberforge.item.GunState;

/**
 * Draws the action bar readout of the held firearm: rounds in the magazine, reserve ammunition,
 * reload progress and a warning when the gun runs dry.
 */
public final class GunHud {
	private GunHud() {
	}

	public static void show(Minecraft client, LocalPlayer player, GunItem gun, GunState state, ItemStack stack) {
		GunSpec spec = gun.spec();
		Component line;

		if (state.isReloading()) {
			String seconds = String.format(Locale.ROOT, "%.1f", state.reloadTicks() / 20.0F);
			line = Component.translatable("hud.caliberforge.reloading", seconds).withStyle(ChatFormatting.YELLOW);
		} else {
			int reserve = countReserve(player, spec.ammoType());
			ChatFormatting ammoColor = GunState.ammoColor(state.ammo(), spec.magazineSize());
			Component ammoText = Component.literal(state.ammo() + " / " + spec.magazineSize()).withStyle(ammoColor);
			MutableComponent text = Component.translatable("hud.caliberforge.ammo", stack.getHoverName(), ammoText);

			if (state.ammo() <= 0) {
				text.append(Component.literal("  —  ").withStyle(ChatFormatting.DARK_GRAY));

				if (reserve > 0) {
					text.append(Component.translatable("hud.caliberforge.press_reload").withStyle(ChatFormatting.GOLD));
				} else {
					text.append(Component.translatable("hud.caliberforge.no_ammo").withStyle(ChatFormatting.RED));
				}
			} else {
				text.append(Component.literal("  |  ").withStyle(ChatFormatting.DARK_GRAY));
				text.append(Component.translatable("hud.caliberforge.reserve", Component.literal(Integer.toString(reserve)).withStyle(ChatFormatting.GRAY)).withStyle(ChatFormatting.GRAY));
			}

			line = text;
		}

		client.gui.hud.setOverlayMessage(line, false);
	}

	public static int countReserve(LocalPlayer player, AmmoType ammoType) {
		int total = 0;

		for (ItemStack stack : player.getInventory().getNonEquipmentItems()) {
			if (!stack.isEmpty() && stack.getItem() == ammoType.item()) {
				total += stack.getCount();
			}
		}

		return total;
	}
}
