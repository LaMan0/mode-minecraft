package com.laman0.caliberforge.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

import com.laman0.caliberforge.CaliberForge;
import com.laman0.caliberforge.menu.ArmoryBenchMenu;

public class ArmoryBenchScreen extends AbstractContainerScreen<ArmoryBenchMenu> {
	private static final Identifier BACKGROUND_TEXTURE = CaliberForge.id("textures/gui/armory_bench.png");

	public ArmoryBenchScreen(ArmoryBenchMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title);
		this.titleLabelX = (this.imageWidth - this.font.width(this.title)) / 2;
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		super.extractBackground(graphics, mouseX, mouseY, delta);
		graphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND_TEXTURE, this.leftPos, this.topPos, 0.0F, 0.0F, this.imageWidth, this.imageHeight, BACKGROUND_TEXTURE_WIDTH, BACKGROUND_TEXTURE_HEIGHT);
	}
}
