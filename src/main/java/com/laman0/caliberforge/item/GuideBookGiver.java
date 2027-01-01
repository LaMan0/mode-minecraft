package com.laman0.caliberforge.item;

import com.mojang.serialization.Codec;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;

import com.laman0.caliberforge.CaliberForge;
import com.laman0.caliberforge.registry.ModItems;

/**
 * Gives the Caliber &amp; Forge guide book to every player when they first join a world.
 *
 * <p>A persistent player attachment records that the book was given: the guide is handed out once
 * per player and per world, on the first join (including the first join of a newly created
 * world). The attachment is copied on death, so dying does not hand out a second copy. If the
 * inventory is full the book is dropped at the player's feet instead of being lost.</p>
 */
public final class GuideBookGiver {
	/** Persistent per-player flag: true once the guide book was given in this world. */
	private static final AttachmentType<Boolean> GUIDE_BOOK_GIVEN = AttachmentRegistry.create(
			CaliberForge.id("guide_book_given"),
			builder -> builder.persistent(Codec.BOOL).copyOnDeath());

	private GuideBookGiver() {
	}

	public static void initialize() {
		ServerPlayerEvents.JOIN.register(GuideBookGiver::onPlayerJoin);
	}

	private static void onPlayerJoin(ServerPlayer player) {
		if (player.getAttachedOrElse(GUIDE_BOOK_GIVEN, false)) {
			return;
		}

		player.setAttached(GUIDE_BOOK_GIVEN, true);
		ItemStack book = new ItemStack(ModItems.GUIDE_BOOK);

		if (!player.addItem(book)) {
			player.spawnAtLocation(player.level(), book);
		}
	}
}
