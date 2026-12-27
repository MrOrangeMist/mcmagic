package com.mrorange.mcmagic.client;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Locale;

public final class SkillHud implements HudElement {
	private static final int SLOT_SIZE = 22;
	private static final int SLOT_GAP = 2;

	private final SkillManager manager;
	private ItemStack[] iconStacks;

	public SkillHud(SkillManager manager) {
		this.manager = manager;
	}

	@Override
	public void update(DeltaTracker deltaTracker) {
		manager.update();
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics) {
		Minecraft client = Minecraft.getInstance();
		if (client.player == null || client.gui.screen() != null) {
			return;
		}

		List<SkillDefinition> skills = manager.skills();
		if (iconStacks == null) {
			iconStacks = new ItemStack[skills.size()];
			for (int i = 0; i < skills.size(); i++) {
				iconStacks[i] = new ItemStack(skills.get(i).icon());
			}
		}
		long now = System.nanoTime();
		int totalWidth = skills.size() * SLOT_SIZE + (skills.size() - 1) * SLOT_GAP;
		int startX = (graphics.guiWidth() - totalWidth) / 2;
		int y = graphics.guiHeight() - 72;

		for (int i = 0; i < skills.size(); i++) {
			SkillDefinition skill = skills.get(i);
			int x = startX + i * (SLOT_SIZE + SLOT_GAP);
			int border = skill.rarity().color();

			graphics.fill(x, y, x + SLOT_SIZE, y + SLOT_SIZE, 0xE0101018);
			graphics.item(iconStacks[i], x + 3, y + 3);
			graphics.outline(x, y, x + SLOT_SIZE, y + SLOT_SIZE, border);

			long remaining = manager.remainingNanos(skill, now);
			if (remaining > 0) {
				float progress = remaining / (skill.cooldownMillis() * 1_000_000.0F);
				int overlayHeight = Math.max(1, Math.round(SLOT_SIZE * progress));
				graphics.fill(x + 1, y + 1, x + SLOT_SIZE - 1, y + overlayHeight, 0xB0000000);
				String seconds = String.format(Locale.ROOT, "%.1f", remaining / 1_000_000_000.0F);
				graphics.centeredText(client.font, seconds, x + SLOT_SIZE / 2, y + 7, 0xFFFFFFFF);
			}

			graphics.text(
				client.font,
				skill.keyMapping().getTranslatedKeyMessage(),
				x + 2,
				y + SLOT_SIZE + 2,
				border & 0xFFFFFF,
				false
			);
		}
	}
}
