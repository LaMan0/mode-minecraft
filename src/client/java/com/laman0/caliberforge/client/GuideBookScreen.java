package com.laman0.caliberforge.client;

import java.util.Collections;
import java.util.List;
import java.util.Locale;

import net.minecraft.client.gui.ActiveTextCollector;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.TextAlignment;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.PageButton;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;

import com.laman0.caliberforge.CaliberForge;
import com.laman0.caliberforge.item.GuideBook;

/**
 * Illustrated screen of the Caliber &amp; Forge guide book. It uses the vanilla book layout and
 * page buttons, but reads its pages directly from {@link GuideBook} instead of the written book
 * item component, so every page can show a picture: below the wrapped text the screen draws the
 * illustration strip {@code textures/gui/guide/page_NN.png} (114 pixels wide, as many pixels high
 * as {@link GuideBook#imageHeight(int)} says), centred in the space left under the text.
 */
public class GuideBookScreen extends Screen {
	private static final Identifier BOOK_LOCATION = Identifier.withDefaultNamespace("textures/gui/book.png");
	private static final Style PAGE_TEXT_STYLE = Style.EMPTY.withoutShadow().withColor(-16777216);
	private static final int BACKGROUND_WIDTH = 192;
	private static final int BACKGROUND_HEIGHT = 192;
	private static final int BACKGROUND_TOP = 2;
	private static final int TEXT_X_OFFSET = 36;
	private static final int TEXT_Y_OFFSET = 30;
	private static final int TEXT_WIDTH = 114;
	private static final int LINE_HEIGHT = 9;
	/** Bottom of the text and illustration area inside the page, above the page buttons. */
	private static final int CONTENT_BOTTOM = 154;
	private static final int PAGE_INDICATOR_X_OFFSET = 148;
	private static final int PAGE_INDICATOR_Y_OFFSET = 16;
	private static final int PAGE_BUTTON_Y = 157;
	private static final int BACK_BUTTON_X = 43;
	private static final int FORWARD_BUTTON_X = 116;
	private static final int DONE_BUTTON_Y = 194;
	private static final int DONE_BUTTON_WIDTH = 200;

	private int currentPage;
	private int cachedPage = -1;
	private List<FormattedCharSequence> cachedLines = Collections.emptyList();
	private Identifier cachedIllustration = CaliberForge.id("textures/gui/guide/page_01.png");
	private Component pageMsg = CommonComponents.EMPTY;
	private PageButton forwardButton;
	private PageButton backButton;

	public GuideBookScreen() {
		super(Component.literal(GuideBook.TITLE));
	}

	@Override
	protected void init() {
		this.createMenuControls();
		this.createPageControlButtons();
	}

	@Override
	public Component getNarrationMessage() {
		return CommonComponents.joinLines(super.getNarrationMessage(), this.getPageNumberMessage(), GuideBook.pageText(this.currentPage + 1));
	}

	private Component getPageNumberMessage() {
		return Component.translatable("book.pageIndicator", this.currentPage + 1, GuideBook.PAGE_COUNT).withStyle(PAGE_TEXT_STYLE);
	}

	private void createMenuControls() {
		this.addRenderableWidget(
				Button.builder(CommonComponents.GUI_DONE, button -> this.onClose())
						.pos((this.width - DONE_BUTTON_WIDTH) / 2, this.backgroundTop() + DONE_BUTTON_Y)
						.width(DONE_BUTTON_WIDTH)
						.build()
		);
	}

	private void createPageControlButtons() {
		int left = this.backgroundLeft();
		int top = this.backgroundTop();
		this.forwardButton = this.addRenderableWidget(new PageButton(left + FORWARD_BUTTON_X, top + PAGE_BUTTON_Y, true, button -> this.pageForward(), true));
		this.backButton = this.addRenderableWidget(new PageButton(left + BACK_BUTTON_X, top + PAGE_BUTTON_Y, false, button -> this.pageBack(), true));
		this.updateButtonVisibility();
	}

	private void pageBack() {
		if (this.currentPage > 0) {
			this.currentPage--;
		}

		this.updateButtonVisibility();
	}

	private void pageForward() {
		if (this.currentPage < GuideBook.PAGE_COUNT - 1) {
			this.currentPage++;
		}

		this.updateButtonVisibility();
	}

	private void updateButtonVisibility() {
		this.forwardButton.visible = this.currentPage < GuideBook.PAGE_COUNT - 1;
		this.backButton.visible = this.currentPage > 0;
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (super.keyPressed(event)) {
			return true;
		}

		return switch (event.shortcutKey()) {
			case 1073741899 -> {
				this.backButton.onPress(event);
				yield true;
			}
			case 1073741902 -> {
				this.forwardButton.onPress(event);
				yield true;
			}
			default -> false;
		};
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
		super.extractBackground(graphics, mouseX, mouseY, a);
		graphics.blit(RenderPipelines.GUI_TEXTURED, BOOK_LOCATION, this.backgroundLeft(), this.backgroundTop(), 0.0F, 0.0F, BACKGROUND_WIDTH, BACKGROUND_HEIGHT, 256, 256);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
		super.extractRenderState(graphics, mouseX, mouseY, a);

		if (this.cachedPage != this.currentPage) {
			FormattedText pageText = ComponentUtils.mergeStyles(GuideBook.pageText(this.currentPage + 1), PAGE_TEXT_STYLE);
			this.cachedLines = this.font.split(pageText, TEXT_WIDTH);
			this.pageMsg = this.getPageNumberMessage();
			this.cachedIllustration = CaliberForge.id("textures/gui/guide/page_" + String.format(Locale.ROOT, "%02d", this.currentPage + 1) + ".png");
			this.cachedPage = this.currentPage;
		}

		int left = this.backgroundLeft();
		int top = this.backgroundTop();
		int textBottom = top + TEXT_Y_OFFSET + this.cachedLines.size() * LINE_HEIGHT;
		int contentBottom = top + CONTENT_BOTTOM;
		int imageHeight = GuideBook.imageHeight(this.currentPage + 1);
		this.extractIllustration(graphics, left + TEXT_X_OFFSET, textBottom, contentBottom, imageHeight);

		ActiveTextCollector collector = graphics.textRenderer(GuiGraphicsExtractor.HoveredTextEffects.TOOLTIP_AND_CURSOR);
		collector.accept(TextAlignment.RIGHT, left + PAGE_INDICATOR_X_OFFSET, top + PAGE_INDICATOR_Y_OFFSET, this.pageMsg);

		int shownLines = Math.min((contentBottom - top - TEXT_Y_OFFSET) / LINE_HEIGHT, this.cachedLines.size());

		for (int i = 0; i < shownLines; i++) {
			collector.accept(left + TEXT_X_OFFSET, top + TEXT_Y_OFFSET + i * LINE_HEIGHT, this.cachedLines.get(i));
		}
	}

	/**
	 * Draws the illustration strip of the page in the space left between the last text line and the
	 * bottom of the page content, centred when there is room to spare. A strip taller than that
	 * space is aligned to the bottom of the content area instead of running over the buttons.
	 */
	private void extractIllustration(GuiGraphicsExtractor graphics, int x, int textBottom, int contentBottom, int imageHeight) {
		int spare = contentBottom - textBottom - imageHeight;
		int imageTop = textBottom + Math.max(0, spare / 2);

		if (imageTop + imageHeight > contentBottom) {
			imageTop = Math.max(textBottom, contentBottom - imageHeight);
		}

		graphics.blit(RenderPipelines.GUI_TEXTURED, this.cachedIllustration, x, imageTop, 0.0F, 0.0F, TEXT_WIDTH, imageHeight, TEXT_WIDTH, imageHeight);
	}

	@Override
	public boolean isInGameUi() {
		return true;
	}

	private int backgroundLeft() {
		return (this.width - BACKGROUND_WIDTH) / 2;
	}

	private int backgroundTop() {
		return BACKGROUND_TOP;
	}
}
