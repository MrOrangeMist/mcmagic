package com.mrorange.mcmagic.client;

import com.mrorange.mcmagic.McMagic;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;

public class McMagicClient implements ClientModInitializer {
	private SkillManager skillManager;

	@Override
	public void onInitializeClient() {
		skillManager = new SkillManager();
		HudElementRegistry.attachElementAfter(
			VanillaHudElements.HOTBAR,
			McMagic.id("skill_slots"),
			new SkillHud(skillManager)
		);
		LevelRenderEvents.COLLECT_SUBMITS.register(context -> MagicWorldRenderer.render(context, skillManager));
	}
}
