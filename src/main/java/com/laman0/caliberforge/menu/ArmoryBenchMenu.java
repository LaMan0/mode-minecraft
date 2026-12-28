package com.laman0.caliberforge.menu;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeHolder;

import com.laman0.caliberforge.recipe.GunsmithingRecipe;
import com.laman0.caliberforge.registry.ModBlocks;
import com.laman0.caliberforge.registry.ModMenus;
import com.laman0.caliberforge.registry.ModRecipes;

/**
 * Server-authoritative menu of the Armory Bench. The nine input slots form a 3x3 grid that is
 * matched against recipes of type {@code caliberforge:gunsmithing}.
 */
public class ArmoryBenchMenu extends AbstractContainerMenu {
	public static final int INPUT_SLOT_COUNT = 9;
	private static final int RESULT_SLOT_INDEX = 9;
	private static final int INVENTORY_START = 10;
	private static final int INVENTORY_END = 46;
	private static final int HOTBAR_START = 37;
	private static final int GRID_X = 30;
	private static final int GRID_Y = 17;
	private static final int GRID_SIZE = 3;
	private static final int SLOT_SPACING = 18;
	private static final int RESULT_X = 124;
	private static final int RESULT_Y = 35;

	private final Container input;
	private final ResultContainer output = new ResultContainer();
	private final ContainerLevelAccess access;

	/**
	 * Client-side constructor.
	 */
	public ArmoryBenchMenu(int containerId, Inventory inventory) {
		this(containerId, inventory, new SimpleContainer(INPUT_SLOT_COUNT), ContainerLevelAccess.NULL);
	}

	/**
	 * Server-side constructor.
	 */
	public ArmoryBenchMenu(int containerId, Inventory inventory, Container input, ContainerLevelAccess access) {
		super(ModMenus.ARMORY_BENCH, containerId);
		checkContainerSize(input, INPUT_SLOT_COUNT);
		this.input = input;
		this.access = access;

		for (int row = 0; row < GRID_SIZE; row++) {
			for (int column = 0; column < GRID_SIZE; column++) {
				int slot = column + row * GRID_SIZE;
				this.addSlot(new InputSlot(input, slot, GRID_X + column * SLOT_SPACING, GRID_Y + row * SLOT_SPACING));
			}
		}

		this.addSlot(new GunsmithingResultSlot(this, this.output, 0, RESULT_X, RESULT_Y));
		this.addStandardInventorySlots(inventory, 8, 84);
		// Shows the result immediately when the bench already contains a valid layout.
		this.refreshResult();
	}

	@Override
	public void slotsChanged(Container container) {
		if (container == this.input) {
			this.refreshResult();
		}

		super.slotsChanged(container);
	}

	private List<ItemStack> copyInputs() {
		List<ItemStack> items = new ArrayList<>(INPUT_SLOT_COUNT);

		for (int slot = 0; slot < INPUT_SLOT_COUNT; slot++) {
			items.add(this.input.getItem(slot));
		}

		return items;
	}

	private void refreshResult() {
		this.access.execute((level, pos) -> {
			if (!(level instanceof ServerLevel serverLevel)) {
				return;
			}

			ItemStack result = ItemStack.EMPTY;
			CraftingInput craftingInput = CraftingInput.ofPositioned(GRID_SIZE, GRID_SIZE, this.copyInputs()).input();

			if (!craftingInput.isEmpty()) {
				Optional<RecipeHolder<GunsmithingRecipe>> recipe = serverLevel.recipeAccess()
						.getRecipeFor(ModRecipes.GUNSMITHING_TYPE, craftingInput, serverLevel);

				if (recipe.isPresent()) {
					this.output.setRecipeUsed(recipe.get());
					result = recipe.get().value().assemble(craftingInput);
				} else {
					this.output.setRecipeUsed(null);
				}
			} else {
				this.output.setRecipeUsed(null);
			}

			this.output.setItem(0, result);
		});
	}

	void onResultTaken(Player player, ItemStack carried) {
		this.access.execute((level, pos) -> {
			if (!(level instanceof ServerLevel serverLevel)) {
				return;
			}

			List<ItemStack> items = this.copyInputs();
			CraftingInput craftingInput = CraftingInput.ofPositioned(GRID_SIZE, GRID_SIZE, items).input();
			Optional<RecipeHolder<GunsmithingRecipe>> recipe = serverLevel.recipeAccess()
					.getRecipeFor(ModRecipes.GUNSMITHING_TYPE, craftingInput, serverLevel);

			if (recipe.isEmpty()) {
				return;
			}

			carried.onCraftedBy(player, carried.getCount());
			this.output.awardUsedRecipes(player, items);

			for (int slot = 0; slot < INPUT_SLOT_COUNT; slot++) {
				if (!this.input.getItem(slot).isEmpty()) {
					this.input.removeItem(slot, 1);
				}
			}
		});

		// recomputes the result and broadcasts all changed slots to the client
		super.slotsChanged(this.input);
	}

	@Override
	public ItemStack quickMoveStack(Player player, int slotIndex) {
		Slot slot = this.slots.get(slotIndex);

		if (!slot.hasItem()) {
			return ItemStack.EMPTY;
		}

		ItemStack stack = slot.getItem();
		ItemStack original = stack.copy();

		if (slotIndex == RESULT_SLOT_INDEX) {
			// Only craft when the whole result stack fits into the player inventory.
			if (!canFitAll(player, stack) || !this.moveItemStackTo(stack, INVENTORY_START, INVENTORY_END, true)) {
				return ItemStack.EMPTY;
			}

			slot.setByPlayer(ItemStack.EMPTY);
			slot.onTake(player, original);
			return original;
		}

		if (slotIndex >= INVENTORY_START) {
			if (!this.moveItemStackTo(stack, 0, INPUT_SLOT_COUNT, false)) {
				if (slotIndex < HOTBAR_START) {
					if (!this.moveItemStackTo(stack, HOTBAR_START, INVENTORY_END, false)) {
						return ItemStack.EMPTY;
					}
				} else if (!this.moveItemStackTo(stack, INVENTORY_START, HOTBAR_START, false)) {
					return ItemStack.EMPTY;
				}
			}
		} else if (!this.moveItemStackTo(stack, INVENTORY_START, INVENTORY_END, false)) {
			return ItemStack.EMPTY;
		}

		if (stack.isEmpty()) {
			slot.setByPlayer(ItemStack.EMPTY);
		} else {
			slot.setChanged();
		}

		if (stack.getCount() == original.getCount()) {
			return ItemStack.EMPTY;
		}

		slot.onTake(player, stack);
		return original;
	}

	/**
	 * Checks whether every item of {@code stack} can be merged into the player's 36 inventory slots.
	 */
	private static boolean canFitAll(Player player, ItemStack stack) {
		int remaining = stack.getCount();

		for (ItemStack inventoryStack : player.getInventory().getNonEquipmentItems()) {
			if (inventoryStack.isEmpty()) {
				remaining -= Math.min(remaining, stack.getMaxStackSize());
			} else if (ItemStack.isSameItemSameComponents(inventoryStack, stack)) {
				remaining -= Math.min(remaining, Math.max(0, inventoryStack.getMaxStackSize() - inventoryStack.getCount()));
			}

			if (remaining <= 0) {
				return true;
			}
		}

		return remaining <= 0;
	}

	@Override
	public boolean canTakeItemForPickAll(ItemStack carried, Slot target) {
		return target.container != this.output && super.canTakeItemForPickAll(carried, target);
	}

	@Override
	public void removed(Player player) {
		super.removed(player);
		this.access.execute((level, pos) -> this.clearContainer(player, this.input));
	}

	@Override
	public boolean stillValid(Player player) {
		return stillValid(this.access, player, ModBlocks.ARMORY_BENCH);
	}

	/**
	 * Input slot that tells the menu to refresh the result whenever its content changes.
	 */
	private class InputSlot extends Slot {
		InputSlot(Container container, int slot, int x, int y) {
			super(container, slot, x, y);
		}

		@Override
		public void setChanged() {
			super.setChanged();
			ArmoryBenchMenu.this.slotsChanged(ArmoryBenchMenu.this.input);
		}
	}

	/**
	 * Read-only result slot: taking the result consumes one item of every occupied input slot.
	 */
	private static final class GunsmithingResultSlot extends Slot {
		private final ArmoryBenchMenu menu;

		GunsmithingResultSlot(ArmoryBenchMenu menu, Container container, int slot, int x, int y) {
			super(container, slot, x, y);
			this.menu = menu;
		}

		@Override
		public boolean mayPlace(ItemStack stack) {
			return false;
		}

		@Override
		public boolean isFake() {
			return true;
		}

		@Override
		public void onTake(Player player, ItemStack carried) {
			this.menu.onResultTaken(player, carried);
		}
	}
}
