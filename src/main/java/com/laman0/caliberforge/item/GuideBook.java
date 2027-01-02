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
 * is drawn bold dark red above the body text. Pages are kept short enough to fit the illustrated
 * book screen ({@code GuideBookScreen}): a title line, at most eight body lines of 114 pixels and
 * an illustration strip of {@link #imageHeight(int)} pixels drawn below the text, so every page
 * fits the 128 pixel page height without being cut off.</p>
 */
public final class GuideBook {
	/** Number of pages in the guide; every page must have a title, a body and an illustration. */
	public static final int PAGE_COUNT = 23;
	/** Book title shown in the book screen header (32 characters at most). */
	public static final String TITLE = "Caliber & Forge";
	/** Author shown in the item tooltip. */
	public static final String AUTHOR = "Caliber & Forge";

	/**
	 * Height in logical pixels of each page illustration ({@code textures/gui/guide/page_NN.png},
	 * always 114 pixels wide), in page order. The book screen places the strip right below the
	 * wrapped text, and the guide pages are written so that nine text lines plus the strip fit in
	 * the page.
	 */
	private static final int[] PAGE_IMAGE_HEIGHTS = {
		40, 54, 34, 34, 34, 34, 56, 40, 34, 40, 56, 76, 54, 34, 54, 54, 54, 54, 34, 40, 34, 34, 34
	};

	private GuideBook() {
	}

	/**
	 * Text of one guide page as shown in the book: the bold dark red title, a line break and the
	 * localized body. The server resolves this text for the written book item.
	 */
	public static Component pageText(int page) {
		String base = "book.caliberforge.guide.p" + page;
		return Component.empty()
				.append(Component.translatable(base + ".title").withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD))
				.append(Component.literal("\n"))
				.append(Component.translatable(base + ".body"));
	}

	/**
	 * Height in logical pixels of the illustration of the given page (1-based).
	 */
	public static int imageHeight(int page) {
		return PAGE_IMAGE_HEIGHTS[page - 1];
	}

	/**
	 * Builds the written book content: one page per guide page, with a styled title, a line break
	 * and the localized body text. Marked as resolved because the pages contain no selector or
	 * score components to resolve on the server.
	 */
	public static WrittenBookContent content() {
		List<Filterable<Component>> pages = new ArrayList<>(PAGE_COUNT);

		for (int page = 1; page <= PAGE_COUNT; page++) {
			pages.add(Filterable.passThrough(pageText(page)));
		}

		return new WrittenBookContent(Filterable.passThrough(TITLE), AUTHOR, 0, pages, true);
	}
}
