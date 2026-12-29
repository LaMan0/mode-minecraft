package com.laman0.caliberforge.client;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

import com.laman0.caliberforge.CaliberForge;
import com.laman0.caliberforge.item.GunClientHooks;
import com.laman0.caliberforge.item.GunItem;
import com.laman0.caliberforge.item.GunSpec;
import com.laman0.caliberforge.item.GunState;
import com.laman0.caliberforge.network.FireGunPayload;
import com.laman0.caliberforge.network.GunFeedbackPayload;
import com.laman0.caliberforge.network.ReloadGunPayload;
import com.laman0.caliberforge.registry.ModComponents;
import com.laman0.caliberforge.registry.ModEntityTypes;
import com.laman0.caliberforge.registry.ModMenus;

/**
 * Client entrypoint: renderers, armory bench screen, key binding and firearm input.
 *
 * <p>Input model: every physical right click is handled once ({@link #triggerHandledThisPress}).
 * Semi-automatic guns send exactly one fire request per click, the SMG sends one request per tick
 * while the same click is held and was accepted by the game as an item use, and sneak + right
 * click reloads (except on a loaded scoped rifle, which fires so it can shoot while crouched and
 * zoomed). The R key reloads at any time.</p>
 */
public final class CaliberForgeClient implements ClientModInitializer {
	private static final KeyMapping.Category KEY_CATEGORY = KeyMapping.Category.register(CaliberForge.id("main"));
	public static final KeyMapping RELOAD_KEY = KeyMappingHelper.registerKeyMapping(new KeyMapping(
			"key.caliberforge.reload",
			InputConstants.Type.KEYBOARD,
			InputConstants.KEY_R,
			KEY_CATEGORY
	));

	private static boolean triggerHandledThisPress = false;
	private static boolean hadGunInHand = false;

	@Override
	public void onInitializeClient() {
		EntityRenderers.register(ModEntityTypes.PISTOL_BULLET, ThrownItemRenderer::new);
		EntityRenderers.register(ModEntityTypes.SMG_BULLET, ThrownItemRenderer::new);
		EntityRenderers.register(ModEntityTypes.SHOTGUN_PELLET, ThrownItemRenderer::new);
		EntityRenderers.register(ModEntityTypes.SNIPER_BULLET, ThrownItemRenderer::new);
		MenuScreens.register(ModMenus.ARMORY_BENCH, ArmoryBenchScreen::new);

		GunClientHooks.setUseHandler(CaliberForgeClient::handleClientUse);
		ClientPlayNetworking.registerGlobalReceiver(GunFeedbackPayload.TYPE, (payload, context) -> RecoilManager.addRecoil(payload.recoilDegrees()));
		ClientTickEvents.END_CLIENT_TICK.register(CaliberForgeClient::onEndClientTick);
		CaliberForge.LOGGER.info("Caliber & Forge client initialized.");
	}

	private static int handId(InteractionHand hand) {
		return hand == InteractionHand.OFF_HAND ? FireGunPayload.OFF_HAND : FireGunPayload.MAIN_HAND;
	}

	/**
	 * Called once for every accepted item use (right click) before the client tick handler runs.
	 */
	private static void handleClientUse(InteractionHand hand) {
		if (triggerHandledThisPress) {
			return;
		}

		triggerHandledThisPress = true;
		Minecraft client = Minecraft.getInstance();
		LocalPlayer player = client.player;

		if (player == null || client.gui.screen() != null) {
			return;
		}

		ItemStack stack = player.getItemInHand(hand);

		if (!(stack.getItem() instanceof GunItem gun)) {
			return;
		}

		GunSpec spec = gun.spec();
		GunState state = stack.getOrDefault(ModComponents.GUN_STATE, GunState.full(spec));
		boolean crouchFiresScopedRifle = gun.hasScope() && state.ammo() > 0;

		if (player.isShiftKeyDown() && !crouchFiresScopedRifle) {
			if (!state.isReloading() && state.ammo() < spec.magazineSize()) {
				ClientPlayNetworking.send(new ReloadGunPayload(handId(hand)));
			}

			return;
		}

		if (gun.automatic()) {
			// The tick handler below sends the automatic fire requests while the click is held.
			return;
		}

		if (!state.isReloading() && state.fireCooldown() <= 0) {
			ClientPlayNetworking.send(new FireGunPayload(handId(hand)));
		}
	}

	private static void onEndClientTick(Minecraft client) {
		LocalPlayer player = client.player;
		boolean useDown = client.options.keyUse.isDown();

		while (RELOAD_KEY.consumeClick()) {
			if (player == null || client.gui.screen() != null) {
				continue;
			}

			ItemStack stack = player.getMainHandItem();

			if (stack.getItem() instanceof GunItem gun) {
				GunState state = stack.getOrDefault(ModComponents.GUN_STATE, GunState.full(gun.spec()));

				if (!state.isReloading() && state.ammo() < gun.spec().magazineSize()) {
					ClientPlayNetworking.send(new ReloadGunPayload(FireGunPayload.MAIN_HAND));
				}
			}
		}

		RecoilManager.tick(client);

		if (player == null) {
			ZoomManager.clear();
			hadGunInHand = false;

			if (!useDown) {
				triggerHandledThisPress = false;
			}

			return;
		}

		ItemStack heldStack = player.getMainHandItem();

		if (heldStack.getItem() instanceof GunItem gun) {
			GunState state = heldStack.getOrDefault(ModComponents.GUN_STATE, GunState.full(gun.spec()));

			if (gun.automatic() && triggerHandledThisPress && useDown && !player.isShiftKeyDown()
					&& client.gui.screen() == null && !state.isReloading() && state.fireCooldown() <= 0) {
				ClientPlayNetworking.send(new FireGunPayload(FireGunPayload.MAIN_HAND));
			}

			if (client.gui.screen() == null) {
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

		if (!useDown) {
			triggerHandledThisPress = false;
		}
	}
}
