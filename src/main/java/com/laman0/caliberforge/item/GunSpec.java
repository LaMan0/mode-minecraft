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

/**
 * Immutable description of a firearm: caliber, magazine, damage, cadence and handling.
 * Stored as a data component on every gun stack so tooltips stay data-driven.
 */
public record GunSpec(
		AmmoType ammoType,
		int magazineSize,
		float damage,
		int pellets,
		int fireCooldownTicks,
		int reloadTicks,
		float projectileSpeed,
		float spreadDegrees,
		float recoilDegrees,
		float soundPitch
) implements TooltipProvider {
	public static final Codec<GunSpec> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Codec.STRING.xmap(AmmoType::valueOf, AmmoType::name).fieldOf("ammo_type").forGetter(GunSpec::ammoType),
			Codec.INT.fieldOf("magazine_size").forGetter(GunSpec::magazineSize),
			Codec.FLOAT.fieldOf("damage").forGetter(GunSpec::damage),
			Codec.INT.fieldOf("pellets").forGetter(GunSpec::pellets),
			Codec.INT.fieldOf("fire_cooldown").forGetter(GunSpec::fireCooldownTicks),
			Codec.INT.fieldOf("reload_ticks").forGetter(GunSpec::reloadTicks),
			Codec.FLOAT.fieldOf("projectile_speed").forGetter(GunSpec::projectileSpeed),
			Codec.FLOAT.fieldOf("spread_degrees").forGetter(GunSpec::spreadDegrees),
			Codec.FLOAT.fieldOf("recoil_degrees").forGetter(GunSpec::recoilDegrees),
			Codec.FLOAT.fieldOf("sound_pitch").forGetter(GunSpec::soundPitch)
	).apply(instance, GunSpec::new));

	public static final StreamCodec<RegistryFriendlyByteBuf, GunSpec> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.STRING_UTF8,
			spec -> spec.ammoType().name(),
			ByteBufCodecs.VAR_INT,
			GunSpec::magazineSize,
			ByteBufCodecs.FLOAT,
			GunSpec::damage,
			ByteBufCodecs.VAR_INT,
			GunSpec::pellets,
			ByteBufCodecs.VAR_INT,
			GunSpec::fireCooldownTicks,
			ByteBufCodecs.VAR_INT,
			GunSpec::reloadTicks,
			ByteBufCodecs.FLOAT,
			GunSpec::projectileSpeed,
			ByteBufCodecs.FLOAT,
			GunSpec::spreadDegrees,
			ByteBufCodecs.FLOAT,
			GunSpec::recoilDegrees,
			ByteBufCodecs.FLOAT,
			GunSpec::soundPitch,
			(ammoTypeName, magazineSize, damage, pellets, fireCooldownTicks, reloadTicks, projectileSpeed, spreadDegrees, recoilDegrees, soundPitch) ->
					new GunSpec(AmmoType.valueOf(ammoTypeName), magazineSize, damage, pellets, fireCooldownTicks, reloadTicks, projectileSpeed, spreadDegrees, recoilDegrees, soundPitch)
	);

	public String traitKey() {
		if (this.pellets > 1) {
			return "tooltip.caliberforge.trait.cone";
		}

		if (this.ammoType == AmmoType.HEAVY) {
			return "tooltip.caliberforge.trait.scope";
		}

		return this.fireCooldownTicks <= 2 ? "tooltip.caliberforge.trait.auto" : "tooltip.caliberforge.trait.semi_auto";
	}

	@Override
	public void addToTooltip(Item.TooltipContext context, Consumer<Component> tooltip, TooltipFlag flag, DataComponentGetter components) {
		if (this.pellets > 1) {
			tooltip.accept(Component.translatable("tooltip.caliberforge.gun.damage_pellets",
					formatNumber(this.damage), String.valueOf(this.pellets), formatNumber(this.damage * this.pellets)).withStyle(ChatFormatting.GRAY));
		} else {
			tooltip.accept(Component.translatable("tooltip.caliberforge.gun.damage", formatNumber(this.damage)).withStyle(ChatFormatting.GRAY));
		}

		tooltip.accept(Component.translatable("tooltip.caliberforge.gun.ammo", this.ammoType.displayName()).withStyle(ChatFormatting.GRAY));
		tooltip.accept(Component.translatable("tooltip.caliberforge.gun.magazine", String.valueOf(this.magazineSize)).withStyle(ChatFormatting.GRAY));
		tooltip.accept(Component.translatable("tooltip.caliberforge.gun.fire_rate", formatNumber(20.0F / this.fireCooldownTicks)).withStyle(ChatFormatting.GRAY));
		tooltip.accept(Component.translatable("tooltip.caliberforge.gun.reload", formatNumber(this.reloadTicks / 20.0F)).withStyle(ChatFormatting.GRAY));
		tooltip.accept(Component.translatable(this.traitKey()).withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
		tooltip.accept(Component.translatable("tooltip.caliberforge.gun.controls").withStyle(ChatFormatting.DARK_GRAY));
	}

	public static String formatNumber(float value) {
		if (Math.abs(value - Math.round(value)) < 0.05F) {
			return Integer.toString(Math.round(value));
		}

		return String.format(Locale.ROOT, "%.1f", value);
	}
}
