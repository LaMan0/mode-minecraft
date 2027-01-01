package com.laman0.caliberforge.item;

import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwingAnimationType;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import com.laman0.caliberforge.entity.AbstractBulletEntity;
import com.laman0.caliberforge.registry.ModComponents;
import com.laman0.caliberforge.registry.ModParticles;

/**
 * Base item for every firearm of Caliber &amp; Forge.
 * Holding right click aims the gun, left click fires it; the server validates every shot
 * (cooldown, magazine, reload state). The remaining rounds are shown in the action bar, on the
 * durability bar and in the item tooltip.
 */
public abstract class GunItem extends Item {
	/**
	 * Firearms must not play the vanilla arm swing: a 3D gun posed in first person would dive on every shot.
	 */
	private static final SwingAnimation NO_SWING = new SwingAnimation(SwingAnimationType.NONE, 0);

	private final GunSpec spec;

	protected GunItem(GunSpec spec, Item.Properties properties) {
		super(properties
				.component(ModComponents.GUN_SPEC, spec)
				.component(ModComponents.GUN_STATE, GunState.full(spec))
				.component(DataComponents.INTERACT_ANIMATION, NO_SWING)
				.component(DataComponents.ATTACK_ANIMATION, NO_SWING));
		this.spec = spec;
	}

	public GunSpec spec() {
		return this.spec;
	}

	/**
	 * A gun is automatic when its fire cooldown is at most two ticks (the SMG).
	 */
	public boolean automatic() {
		return this.spec.fireCooldownTicks() <= 2;
	}

	/**
	 * Field-of-view multiplier applied while aiming (right click held). Scoped guns override this
	 * with a stronger zoom.
	 */
	public float aimFovMultiplier() {
		return 0.85F;
	}

	/**
	 * View-space transform applied to the first-person gun model while aiming.
	 *
	 * @param leftArm true when the player's main arm is the left one
	 */
	public AimPose aimPose(boolean leftArm) {
		return leftArm ? this.aimPoseLeft() : this.aimPoseRight();
	}

	/**
	 * Shouldered pose for a right-handed player (main arm is the right arm).
	 */
	public abstract AimPose aimPoseRight();

	/**
	 * Shouldered pose for a left-handed player (main arm is the left arm).
	 */
	public abstract AimPose aimPoseLeft();

	/**
	 * Gunshot sound played for every shot; each firearm has its own sound.
	 */
	public abstract SoundEvent fireSound();

	/**
	 * Mechanical reload sound played when a reload starts (magazine, bolt or pump action).
	 */
	public abstract SoundEvent reloadSound();

	/**
	 * Base volume of the gunshot sound.
	 */
	public abstract float fireVolume();

	/**
	 * Number of muzzle flash particles spawned per shot.
	 */
	public int muzzleFlashCount() {
		return 1;
	}

	/**
	 * Number of muzzle smoke particles spawned per shot.
	 */
	public int muzzleSmokeCount() {
		return 2;
	}

	public abstract AbstractBulletEntity createBullet(ServerLevel level, LivingEntity owner, Vec3 spawnPosition, ItemStack ammoStack);

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		// Right click is the aim input: swallow the click so it cannot fall through to off-hand items.
		// The client reads aiming in its tick handler and turns left clicks into fire requests in its
		// pre-attack callback; a client mixin skips the hand dip vanilla normally plays on use.
		return InteractionResult.SUCCESS;
	}

	@Override
	public boolean isBarVisible(ItemStack stack) {
		GunState state = stack.getOrDefault(ModComponents.GUN_STATE, GunState.full(this.spec));
		return state.isReloading() || state.ammo() < this.spec.magazineSize();
	}

	@Override
	public int getBarWidth(ItemStack stack) {
		GunState state = stack.getOrDefault(ModComponents.GUN_STATE, GunState.full(this.spec));

		if (state.isReloading()) {
			int elapsed = this.spec.reloadTicks() - state.reloadTicks();
			return Mth.clamp(Math.round(13.0F * elapsed / this.spec.reloadTicks()), 1, 13);
		}

		return Mth.clamp(Math.round(13.0F * state.ammo() / this.spec.magazineSize()), 0, 13);
	}

	@Override
	public int getBarColor(ItemStack stack) {
		GunState state = stack.getOrDefault(ModComponents.GUN_STATE, GunState.full(this.spec));

		if (state.isReloading()) {
			return Mth.hsvToRgb(0.13F, 0.9F, 1.0F);
		}

		float loadedFraction = (float) state.ammo() / this.spec.magazineSize();
		return Mth.hsvToRgb(Mth.clamp(loadedFraction, 0.0F, 1.0F) * 0.33F, 0.85F, 0.95F);
	}

	/**
	 * Spawns the small muzzle effects of one shot at the given position: a tiny flash at the barrel
	 * tip and a few short-lived smoke wisps just ahead of it. The gun's own counts decide how many
	 * particles a single shot emits.
	 */
	protected void spawnMuzzleEffects(ServerLevel level, Vec3 position, Vec3 look) {
		Vec3 muzzle = position.add(look.scale(0.06));
		level.sendParticles(ModParticles.MUZZLE_FLASH, muzzle.x, muzzle.y, muzzle.z,
				this.muzzleFlashCount(), 0.012, 0.012, 0.012, 0.0);
		level.sendParticles(ModParticles.MUZZLE_SMOKE, muzzle.x, muzzle.y, muzzle.z,
				this.muzzleSmokeCount(), 0.02, 0.02, 0.02, 0.012);
	}
}
