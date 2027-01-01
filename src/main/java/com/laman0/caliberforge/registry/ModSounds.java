package com.laman0.caliberforge.registry;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

import com.laman0.caliberforge.CaliberForge;

/**
 * Sound events of Caliber &amp; Forge: one gunshot and one reload sound per firearm, a dry-fire
 * click, a round-chambered click and a bullet impact sound. The audio files live in
 * {@code assets/caliberforge/sounds} and are mapped in {@code sounds.json}.
 */
public final class ModSounds {
	public static final SoundEvent TACTICAL_PISTOL_SHOOT = register("tactical_pistol.shoot");
	public static final SoundEvent SMG_SHOOT = register("smg.shoot");
	public static final SoundEvent PUMP_SHOTGUN_SHOOT = register("pump_shotgun.shoot");
	public static final SoundEvent SNIPER_RIFLE_SHOOT = register("sniper_rifle.shoot");

	public static final SoundEvent TACTICAL_PISTOL_RELOAD = register("tactical_pistol.reload");
	public static final SoundEvent SMG_RELOAD = register("smg.reload");
	public static final SoundEvent PUMP_SHOTGUN_RELOAD = register("pump_shotgun.reload");
	public static final SoundEvent SNIPER_RIFLE_RELOAD = register("sniper_rifle.reload");

	public static final SoundEvent EMPTY_CLICK = register("empty_click");
	public static final SoundEvent RELOAD_READY = register("reload_ready");
	public static final SoundEvent BULLET_IMPACT = register("bullet_impact");

	private ModSounds() {
	}

	private static SoundEvent register(String name) {
		Identifier id = CaliberForge.id(name);
		return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
	}

	public static void initialize() {
	}
}
