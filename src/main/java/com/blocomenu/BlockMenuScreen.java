package com.blocomenu;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.block.Block;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class BlockMenuScreen extends Screen {
	private static final int CELL = 20;

	private final List<ItemStack> all = new ArrayList<>();
	private List<ItemStack> filtered = new ArrayList<>();
	private TextFieldWidget search;
	private String query = "";
	private int scrollRow = 0;
	private int cols, rows, startX, startY;

	public BlockMenuScreen() {
		super(Text.translatable("screen.blocomenu.title"));
		Set<Item> seen = new LinkedHashSet<>();
		for (Block b : Registries.BLOCK) {
			Item item = b.asItem();
			if (item != Items.AIR && seen.add(item)) {
				all.add(new ItemStack(item));
			}
		}
		filtered = new ArrayList<>(all);
	}

	@Override
	protected void init() {
		cols = Math.max(1, Math.min(14, (width - 40) / CELL));
		startX = (width - cols * CELL) / 2;
		startY = 40;
		rows = Math.max(1, (height - startY - 20) / CELL);

		search = new TextFieldWidget(textRenderer, width / 2 - 100, 10, 160, 18, Text.literal(""));
		search.setPlaceholder(Text.translatable("screen.blocomenu.search"));
		search.setText(query);
		search.setChangedListener(s -> {
			query = s;
			refilter();
		});
		addDrawableChild(search);
		setInitialFocus(search);

		addDrawableChild(ButtonWidget.builder(Text.literal("^"), b -> scroll(-(rows - 1)))
				.dimensions(width / 2 + 66, 10, 20, 18).build());
		addDrawableChild(ButtonWidget.builder(Text.literal("v"), b -> scroll(rows - 1))
				.dimensions(width / 2 + 88, 10, 20, 18).build());
		refilter();
	}

	private void refilter() {
		String q = query.toLowerCase().trim();
		filtered = new ArrayList<>();
		for (ItemStack s : all) {
			if (q.isEmpty()
					|| s.getName().getString().toLowerCase().contains(q)
					|| Registries.ITEM.getId(s.getItem()).getPath().contains(q)) {
				filtered.add(s);
			}
		}
		scrollRow = 0;
	}

	private void scroll(int delta) {
		int totalRows = (filtered.size() + cols - 1) / cols;
		int max = Math.max(0, totalRows - rows);
		scrollRow = Math.max(0, Math.min(max, scrollRow + delta));
	}

	@Override
	public void render(DrawContext ctx, int mx, int my, float delta) {
		super.render(ctx, mx, my, delta);
		ItemStack hovered = ItemStack.EMPTY;
		for (int r = 0; r < rows; r++) {
			for (int c = 0; c < cols; c++) {
				int i = (scrollRow + r) * cols + c;
				if (i >= filtered.size()) break;
				int x = startX + c * CELL;
				int y = startY + r * CELL;
				ItemStack s = filtered.get(i);
				if (mx >= x && mx < x + CELL && my >= y && my < y + CELL) {
					ctx.fill(x, y, x + CELL, y + CELL, 0x80FFFFFF);
					hovered = s;
				}
				ctx.drawItem(s, x + 2, y + 2);
			}
		}
		if (!hovered.isEmpty()) {
			ctx.drawItemTooltip(textRenderer, hovered, mx, my);
		}
	}

	@Override
	public boolean mouseClicked(double mx, double my, int button) {
		if (super.mouseClicked(mx, my, button)) return true;
		if (mx < startX || my < startY) return false;
		int c = (int) ((mx - startX) / CELL);
		int r = (int) ((my - startY) / CELL);
		if (c >= cols || r >= rows) return false;
		int i = (scrollRow + r) * cols + c;
		if (i >= filtered.size()) return false;
		ItemStack s = filtered.get(i);
		give(s, button == 1 ? 1 : s.getMaxCount());
		return true;
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
		scroll(verticalAmount > 0 ? -2 : 2);
		return true;
	}

	private void give(ItemStack s, int count) {
		MinecraftClient mc = MinecraftClient.getInstance();
		if (mc.player == null) return;
		Identifier id = Registries.ITEM.getId(s.getItem());
		mc.player.networkHandler.sendChatCommand("give @s " + id + " " + count);
	}

	@Override
	public boolean shouldPause() {
		return false;
	}
}
