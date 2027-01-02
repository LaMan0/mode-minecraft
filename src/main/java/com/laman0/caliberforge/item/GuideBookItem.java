package com.laman0.caliberforge.item;

import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.WrittenBookItem;
import net.minecraft.world.level.Level;

/**
 * The illustrated guide book item: a written book that never opens the vanilla book screen.
 *
 * <p>Vanilla {@code WrittenBookItem#use} calls {@code Player#openItemGui}, which on the server
 * sends the open-book packet; the client then replaces the current screen with the vanilla
 * {@code BookViewScreen}, which can only show text. This item awards the "item used" statistic
 * and returns SUCCESS without calling {@code openItemGui} on either side, so no open-book packet
 * is ever sent: the vanilla screen never replaces the illustrated one, in single-player as well
 * as on a dedicated server. The client opens the illustrated {@code GuideBookScreen} through the
 * client-installed {@link GuideBookOpener}.</p>
 */
public class GuideBookItem extends WrittenBookItem {
	public GuideBookItem(Item.Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		player.awardStat(Stats.ITEM_USED.get(this));

		if (level.isClientSide()) {
			GuideBookOpener.open();
		}

		return InteractionResult.SUCCESS;
	}
}
