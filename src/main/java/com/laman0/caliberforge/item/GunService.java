package com.laman0.caliberforge.item;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import com.laman0.caliberforge.entity.AbstractBulletEntity;
import com.laman0.caliberforge.network.GunFeedbackPayload;
import com.laman0.caliberforge.registry.ModComponents;

/**
 * Server-side firearm logic: shooting, reloading, cooldown and reload countdowns.
 */
public final class GunService {
	private static final int RELOAD_SOUND_INTERVAL_TICKS = 10;
	/** Spread is multiplied by this factor while the shooter aims (right click held). */
	private static final float AIM_SPREAD_MULTIPLIER = 0.5F;

	private GunService() {
	}

	public static void registerEvents() {
		ServerTickEvents.END_SERVER_TICK.register(GunService::onEndServerTick);
	}

	/**
	 * Fires one shot from the gun held in the given hand, if it is ready.
	 *
	 * @param aiming true when the shooter holds right click, which halves the spread
	 */
	public static void fire(ServerLevel level, ServerPlayer player, InteractionHand hand, boolean aiming) {
		ItemStack stack = player.getItemInHand(hand);

		if (!(stack.getItem() instanceof GunItem gun)) {
			return;
		}

		GunSpec spec = gun.spec();
		GunState state = stack.getOrDefault(ModComponents.GUN_STATE, GunState.full(spec));

		if (state.isReloading() || state.fireCooldown() > 0) {
			return;
		}

		if (state.ammo() <= 0) {
			startReload(level, player, hand);
			return;
		}

		int remainingAmmo = player.hasInfiniteMaterials() ? spec.magazineSize() : state.ammo() - 1;
		stack.set(ModComponents.GUN_STATE, new GunState(remainingAmmo, 0, spec.fireCooldownTicks()));

		Vec3 look = player.getLookAngle();
		Vec3 spawnPosition = player.getEyePosition().add(look.scale(0.75)).add(0.0, -0.08, 0.0);
		ItemStack ammoStack = new ItemStack(spec.ammoType().item());
		RandomSource random = player.getRandom();
		float spread = aiming ? spec.spreadDegrees() * AIM_SPREAD_MULTIPLIER : spec.spreadDegrees();

		for (int pellet = 0; pellet < spec.pellets(); pellet++) {
			Vec3 direction = spreadDirection(look, spread, random);
			AbstractBulletEntity bullet = gun.createBullet(level, player, spawnPosition, ammoStack);
			bullet.shoot(direction.x, direction.y, direction.z, spec.projectileSpeed(), 0.0F);
			level.addFreshEntity(bullet);
		}

		boolean heavy = spec.pellets() > 1 || spec.ammoType() == AmmoType.HEAVY;
		GunItem.spawnMuzzleEffects(level, spawnPosition, heavy);
		level.playSound(null, player.getX(), player.getEyeY(), player.getZ(), gun.fireSound(), SoundSource.PLAYERS, gun.fireVolume(), spec.soundPitch());
		ServerPlayNetworking.send(player, new GunFeedbackPayload(spec.recoilDegrees()));
		player.swing(hand, stack.getInteractAnimation(), true);
		syncHeldItem(player);
	}

	/**
	 * Starts a reload if the magazine is not full and at least one matching round is available.
	 */
	public static void startReload(ServerLevel level, ServerPlayer player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);

		if (!(stack.getItem() instanceof GunItem gun)) {
			return;
		}

		GunSpec spec = gun.spec();
		GunState state = stack.getOrDefault(ModComponents.GUN_STATE, GunState.full(spec));

		if (state.isReloading() || state.ammo() >= spec.magazineSize()) {
			return;
		}

		if (!player.hasInfiniteMaterials() && countAmmo(player, spec.ammoType()) <= 0) {
			level.playSound(null, player.getX(), player.getEyeY(), player.getZ(), SoundEvents.LEVER_CLICK, SoundSource.PLAYERS, 0.5F, 0.7F);
			return;
		}

		stack.set(ModComponents.GUN_STATE, new GunState(state.ammo(), spec.reloadTicks(), 0));
		level.playSound(null, player.getX(), player.getEyeY(), player.getZ(), SoundEvents.CROSSBOW_LOADING_START.value(), SoundSource.PLAYERS, 1.0F, 1.0F);
		syncHeldItem(player);
	}

	private static void onEndServerTick(MinecraftServer server) {
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			tickHand(player, InteractionHand.MAIN_HAND);
			tickHand(player, InteractionHand.OFF_HAND);
		}
	}

	private static void tickHand(ServerPlayer player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);

		if (!(stack.getItem() instanceof GunItem gun)) {
			return;
		}

		GunSpec spec = gun.spec();
		GunState state = stack.getOrDefault(ModComponents.GUN_STATE, GunState.full(spec));

		if (!state.isReloading() && state.fireCooldown() <= 0) {
			return;
		}

		int ammo = state.ammo();
		int reloadTicks = state.reloadTicks();
		int fireCooldown = state.fireCooldown();
		ServerLevel level = player.level();

		if (fireCooldown > 0) {
			fireCooldown--;
		}

		if (reloadTicks > 0) {
			reloadTicks--;
			int elapsed = spec.reloadTicks() - reloadTicks;

			if (reloadTicks > 0 && elapsed > 0 && elapsed % RELOAD_SOUND_INTERVAL_TICKS == 0) {
				level.playSound(null, player.getX(), player.getEyeY(), player.getZ(), SoundEvents.CROSSBOW_LOADING_MIDDLE.value(), SoundSource.PLAYERS, 0.8F, 1.0F);
			}

			if (reloadTicks == 0) {
				int needed = spec.magazineSize() - ammo;
				int loaded = player.hasInfiniteMaterials() ? needed : consumeAmmo(player, spec.ammoType(), needed);
				ammo += loaded;
				level.playSound(null, player.getX(), player.getEyeY(), player.getZ(), SoundEvents.CROSSBOW_LOADING_END.value(), SoundSource.PLAYERS, 1.0F, 1.0F);

				if (spec.ammoType() == AmmoType.SHELL) {
					level.playSound(null, player.getX(), player.getEyeY(), player.getZ(), SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.PLAYERS, 0.7F, 0.9F);
				}
			}
		}

		stack.set(ModComponents.GUN_STATE, new GunState(ammo, reloadTicks, fireCooldown));
		syncHeldItem(player);
	}

	private static void syncHeldItem(ServerPlayer player) {
		player.inventoryMenu.broadcastChanges();

		if (player.containerMenu != player.inventoryMenu) {
			player.containerMenu.broadcastChanges();
		}
	}

	private static int countAmmo(ServerPlayer player, AmmoType ammoType) {
		int total = 0;

		for (ItemStack stack : player.getInventory().getNonEquipmentItems()) {
			if (!stack.isEmpty() && stack.getItem() == ammoType.item()) {
				total += stack.getCount();
			}
		}

		return total;
	}

	private static int consumeAmmo(ServerPlayer player, AmmoType ammoType, int wanted) {
		if (wanted <= 0) {
			return 0;
		}

		int remaining = wanted;
		int consumed = 0;

		for (ItemStack stack : player.getInventory().getNonEquipmentItems()) {
			if (remaining <= 0) {
				break;
			}

			if (stack.isEmpty() || stack.getItem() != ammoType.item()) {
				continue;
			}

			int taken = Math.min(remaining, stack.getCount());
			stack.shrink(taken);
			remaining -= taken;
			consumed += taken;
		}

		return consumed;
	}

	/**
	 * Rotates the look vector inside a cone whose half angle is {@code spreadDegrees}.
	 */
	private static Vec3 spreadDirection(Vec3 look, float spreadDegrees, RandomSource random) {
		if (spreadDegrees <= 0.0F) {
			return look;
		}

		double coneRadius = Math.tan(Math.toRadians(spreadDegrees));
		double angle = random.nextDouble() * Math.PI * 2.0;
		double distance = Math.sqrt(random.nextDouble()) * coneRadius;
		Vec3 up = Math.abs(look.y) > 0.99 ? new Vec3(1.0, 0.0, 0.0) : new Vec3(0.0, 1.0, 0.0);
		Vec3 right = look.cross(up).normalize();
		Vec3 trueUp = right.cross(look).normalize();
		return look.add(right.scale(Math.cos(angle) * distance)).add(trueUp.scale(Math.sin(angle) * distance)).normalize();
	}
}
