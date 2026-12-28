package com.laman0.caliberforge.item;

import java.util.Locale;
import java.util.function.Consumer;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipProvider;

import com.laman0.caliberforge.registry.ModComponents;

/**
 * Mutable part of a firearm stack: rounds in the magazine, remaining reload time and fire cooldown.
 * Synced to the owning client through the inventory slot that holds the gun.
 */
public record GunState(int ammo, int reloadTicks, int fireCooldown) implements TooltipProvider {
	public static final Codec<GunState> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Codec.INT.optionalFieldOf("ammo", 0).forGetter(GunState::ammo),
			Codec.INT.optionalFieldOf("reload_ticks", 0).forGetter(GunState::reloadTicks),
			Codec.INT.optionalFieldOf("fire_cooldown", 0).forGetter(GunState::fireCooldown)
	).apply(instance, GunState::new));

	public static final StreamCodec<RegistryFriendlyByteBuf, GunState> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT,
			GunState::ammo,
			ByteBufCodecs.VAR_INT,
			GunState::reloadTicks,
			ByteBufCodecs.VAR_INT,
			GunState::fireCooldown,
			GunState::new
	);

	public static GunState full(GunSpec spec) {
		return new GunState(spec.magazineSize(), 0, 0);
	}

	public boolean isReloading() {
		return this.reloadTicks > 0;
	}

	@Override
	public void addToTooltip(Item.TooltipContext context, Consumer<Component> tooltip, TooltipFlag flag, DataComponentGetter components) {
		GunSpec spec = components.get(ModComponents.GUN_SPEC);
		int magazineSize = spec != null ? spec.magazineSize() : Math.max(this.ammo, 0);

		if (this.isReloading()) {
			tooltip.accept(Component.translatable("tooltip.caliberforge.state.reloading",
					String.format(Locale.ROOT, "%.1f", this.reloadTicks / 20.0F)).withStyle(ChatFormatting.YELLOW));
		} else {
			ChatFormatting color = ammoColor(this.ammo, magazineSize);
			tooltip.accept(Component.translatable("tooltip.caliberforge.state.ammo",
					Component.literal(this.ammo + " / " + magazineSize).withStyle(color)).withStyle(ChatFormatting.GRAY));
		}
	}

	public static ChatFormatting ammoColor(int ammo, int magazineSize) {
		if (ammo <= 0) {
			return ChatFormatting.RED;
		}

		if (ammo * 4 <= magazineSize) {
			return ChatFormatting.GOLD;
		}

		return ChatFormatting.GREEN;
	}
}
