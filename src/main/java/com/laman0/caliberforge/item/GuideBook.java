package com.laman0.caliberforge.item;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.item.component.WrittenBookContent;

/**
 * Content of the Caliber &amp; Forge guide book, the written book given to every player in their
 * inventory the first time they join a world.
 *
 * <p>Each page is built from two translation keys, {@code book.caliberforge.guide.pN.title} and
 * {@code book.caliberforge.guide.pN.body}, so the book follows the player's language. The title
 * is drawn bold dark red above the body text. Pages are kept short enough to fit the vanilla
 * book screen (14 lines of 114 pixels) without being cut off.</p>
 */
public final class GuideBook {
	/** Number of pages in the guide; every page must have a title and a body in both lang files. */
	public static final int PAGE_COUNT = 21;
	/** Book title shown in the book screen header (32 characters at most). */
	public static final String TITLE = "Caliber & Forge";
	/** Author shown in the item tooltip. */
	public static final String AUTHOR = "Caliber & Forge";

	private GuideBook() {
	}

	/**
	 * Builds the written book content: one page per guide page, with a styled title, a line break
	 * and the localized body text. Marked as resolved because the pages contain no selector or
	 * score components to resolve on the server.
	 */
	public static WrittenBookContent content() {
		List<Filterable<Component>> pages = new ArrayList<>(PAGE_COUNT);

		for (int page = 1; page <= PAGE_COUNT; page++) {
			String base = "book.caliberforge.guide.p" + page;
			Component text = Component.empty()
					.append(Component.translatable(base + ".title").withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD))
					.append(Component.literal("\n"))
					.append(Component.translatable(base + ".body"));
			pages.add(Filterable.passThrough(text));
		}

		return new WrittenBookContent(Filterable.passThrough(TITLE), AUTHOR, 0, pages, true);
	}
}
