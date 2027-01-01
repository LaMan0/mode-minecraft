package com.laman0.caliberforge.client;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.event.client.player.ClientPreAttackCallback;

import com.laman0.caliberforge.CaliberForge;
import com.laman0.caliberforge.client.particle.ImpactDustParticle;
import com.laman0.caliberforge.client.particle.ImpactSparkParticle;
import com.laman0.caliberforge.client.particle.MuzzleFlashParticle;
import com.laman0.caliberforge.client.particle.MuzzleSmokeParticle;
import com.laman0.caliberforge.item.GunItem;
import com.laman0.caliberforge.item.GunSpec;
import com.laman0.caliberforge.item.GunState;
import com.laman0.caliberforge.network.FireGunPayload;
import com.laman0.caliberforge.network.GunFeedbackPayload;
import com.laman0.caliberforge.network.ReloadGunPayload;
import com.laman0.caliberforge.registry.ModComponents;
import com.laman0.caliberforge.registry.ModEntityTypes;
import com.laman0.caliberforge.registry.ModMenus;
import com.laman0.caliberforge.registry.ModParticles;

/**
 * Client entrypoint: renderers, armory bench screen, key binding and firearm input.
 *
 * <p>Input model: with a gun in the main hand, holding right click aims (shouldered pose, zoomed
 * field of view and tighter spread while the click is held), left click fires (one shot per click
 * for semi-automatic guns, continuous fire while held for the automatic SMG) and the R key reloads.
 * The left click is captured through {@link ClientPreAttackCallback}: while a gun is held, the
 * vanilla punch and block breaking are cancelled and every click or held press becomes a fire
 * request.</p>
 */
public final class CaliberForgeClient implements ClientModInitializer {
	private static final KeyMapping.Category KEY_CATEGORY = KeyMapping.Category.register(CaliberForge.id("main"));
	public static final KeyMapping RELOAD_KEY = KeyMappingHelper.registerKeyMapping(new KeyMapping(
			"key.caliberforge.reload",
			InputConstants.Type.KEYBOARD,
			InputConstants.KEY_R,
			KEY_CATEGORY
	));

	private static boolean hadGunInHand = false;

	@Override
	public void onInitializeClient() {
		EntityRenderers.register(ModEntityTypes.PISTOL_BULLET, ThrownItemRenderer::new);
		EntityRenderers.register(ModEntityTypes.SMG_BULLET, ThrownItemRenderer::new);
		EntityRenderers.register(ModEntityTypes.SHOTGUN_PELLET, ThrownItemRenderer::new);
		EntityRenderers.register(ModEntityTypes.SNIPER_BULLET, ThrownItemRenderer::new);
		MenuScreens.register(ModMenus.ARMORY_BENCH, ArmoryBenchScreen::new);

		ParticleProviderRegistry registry = ParticleProviderRegistry.getInstance();
		registry.register(ModParticles.MUZZLE_FLASH, MuzzleFlashParticle.Provider::new);
		registry.register(ModParticles.MUZZLE_SMOKE, MuzzleSmokeParticle.Provider::new);
		registry.register(ModParticles.IMPACT_SPARK, ImpactSparkParticle.Provider::new);
		registry.register(ModParticles.IMPACT_DUST, ImpactDustParticle.Provider::new);
		HudElementRegistry.attachElementAfter(VanillaHudElements.HELD_ITEM_TOOLTIP, CaliberForge.id("sniper_scope"), new SniperScopeOverlay());

		ClientPreAttackCallback.EVENT.register(CaliberForgeClient::onPreAttack);
		ClientPlayNetworking.registerGlobalReceiver(GunFeedbackPayload.TYPE, (payload, context) -> RecoilManager.addRecoil(payload.recoilDegrees()));
		ClientTickEvents.END_CLIENT_TICK.register(CaliberForgeClient::onEndClientTick);
		CaliberForge.LOGGER.info("Caliber & Forge client initialized.");
	}

	/**
	 * Runs before every vanilla left click action, every tick while left click is held or pressed.
	 * Returns true when the main hand holds a gun: the vanilla punch, block breaking and attack
	 * swing are skipped, and the click becomes a fire request instead.
	 */
	private static boolean onPreAttack(Minecraft client, LocalPlayer player, int clickCount) {
		ItemStack stack = player.getMainHandItem();

		if (!(stack.getItem() instanceof GunItem gun)) {
			return false;
		}

		if (client.gui.screen() == null) {
			GunSpec spec = gun.spec();
			GunState state = stack.getOrDefault(ModComponents.GUN_STATE, GunState.full(spec));
			boolean attackDown = client.options.keyAttack.isDown() && client.mouseHandler.isMouseGrabbed();
			boolean triggerPulled = gun.automatic() ? attackDown || clickCount > 0 : clickCount > 0;

			if (triggerPulled && !state.isReloading() && state.fireCooldown() <= 0) {
				// Holding the trigger on an empty automatic gun with no spare rounds in the inventory
				// must not resend a fire request every tick; a fresh click still reports the empty gun.
				boolean heldOnEmpty = clickCount == 0 && state.ammo() <= 0 && GunHud.countReserve(player, spec.ammoType()) <= 0;

				if (!heldOnEmpty) {
					ClientPlayNetworking.send(new FireGunPayload(ZoomManager.isAiming(client, player, state)));
				}
			}
		}

		return true;
	}

	private static void onEndClientTick(Minecraft client) {
		LocalPlayer player = client.player;
		boolean screenOpen = client.gui.screen() != null;

		while (RELOAD_KEY.consumeClick()) {
			if (player == null || screenOpen) {
				continue;
			}

			ItemStack stack = player.getMainHandItem();

			if (stack.getItem() instanceof GunItem gun) {
				GunState state = stack.getOrDefault(ModComponents.GUN_STATE, GunState.full(gun.spec()));

				if (!state.isReloading() && state.ammo() < gun.spec().magazineSize()) {
					ClientPlayNetworking.send(new ReloadGunPayload());
				}
			}
		}

		RecoilManager.tick(client);

		if (player == null) {
			ZoomManager.clear();
			hadGunInHand = false;
			return;
		}

		ItemStack heldStack = player.getMainHandItem();

		if (heldStack.getItem() instanceof GunItem gun) {
			GunState state = heldStack.getOrDefault(ModComponents.GUN_STATE, GunState.full(gun.spec()));

			if (!screenOpen) {
				GunHud.show(client, player, gun, state, heldStack);
			}

			ZoomManager.update(client, player, gun, state);
			hadGunInHand = true;
		} else {
			ZoomManager.setInactive();

			if (hadGunInHand) {
				client.gui.hud.setOverlayMessage(Component.empty(), false);
				hadGunInHand = false;
			}
		}

		ZoomManager.tick();
	}
}
