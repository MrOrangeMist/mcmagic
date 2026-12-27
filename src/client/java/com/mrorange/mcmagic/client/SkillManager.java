package com.mrorange.mcmagic.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.mrorange.mcmagic.McMagic;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingContext;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class SkillManager {
	private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(McMagic.id("skills"));

	private final List<SkillDefinition> skills;
	private final Map<String, Long> cooldownUntil = new HashMap<>();
	private final List<MagicEffect> effects = new ArrayList<>();

	public SkillManager() {
		skills = List.of(
			new SkillDefinition(
				"fireball",
				"mcmagic.skill.fireball",
				Items.FIRE_CHARGE,
				3000,
				SkillRarity.RARE,
				0xFFFF7A1A,
				key("fireball", InputConstants.KEY_R),
				EffectKind.FIREBALL
			),
			new SkillDefinition(
				"frost_nova",
				"mcmagic.skill.frost_nova",
				Items.SNOWBALL,
				6000,
				SkillRarity.UNCOMMON,
				0xFF66D9FF,
				key("frost_nova", InputConstants.KEY_F),
				EffectKind.FROST_NOVA
			),
			new SkillDefinition(
				"arc_lightning",
				"mcmagic.skill.arc_lightning",
				Items.BLAZE_ROD,
				4500,
				SkillRarity.EPIC,
				0xFFC06CFF,
				key("arc_lightning", InputConstants.KEY_V),
				EffectKind.ARC_LIGHTNING
			)
		);
	}

	private static KeyMapping key(String id, int keyCode) {
		KeyMapping mapping = new KeyMapping(
			"key.mcmagic." + id,
			InputConstants.Type.KEYBOARD,
			keyCode,
			CATEGORY
		);
		return KeyMappingHelper.registerKeyMapping(mapping, KeyMappingContext.IN_GAME);
	}

	public void update() {
		long now = System.nanoTime();
		effects.removeIf(effect -> !effect.isAlive(now));

		Minecraft client = Minecraft.getInstance();
		if (client.player == null || client.level == null) {
			effects.clear();
			cooldownUntil.clear();
			return;
		}
		if (client.gui.screen() != null) {
			return;
		}

		for (SkillDefinition skill : skills) {
			if (skill.keyMapping().consumeClick()) {
				cast(skill, client.player, now);
			}
		}
	}

	private void cast(SkillDefinition skill, LocalPlayer player, long now) {
		if (now < cooldownUntil.getOrDefault(skill.id(), 0L)) {
			return;
		}

		cooldownUntil.put(skill.id(), now + skill.cooldownMillis() * 1_000_000L);

		Vec3 origin = player.getEyePosition();
		Vec3 target = player.pick(32.0, 1.0F, false).getLocation();
		if (skill.effectKind() == EffectKind.FROST_NOVA) {
			origin = player.position();
			target = origin;
		}

		effects.add(new MagicEffect(
			skill.effectKind(),
			origin,
			target,
			now,
			durationNanos(skill.effectKind()),
			skill.effectColor(),
			now
		));

		switch (skill.effectKind()) {
			case FIREBALL -> player.playSound(SoundEvents.FIREWORK_ROCKET_LAUNCH, 0.7F, 1.3F);
			case FROST_NOVA -> player.playSound(SoundEvents.END_GATEWAY_SPAWN, 0.5F, 1.6F);
			case ARC_LIGHTNING -> player.playSound(SoundEvents.LIGHTNING_BOLT_THUNDER, 0.5F, 1.8F);
		}
	}

	private static long durationNanos(EffectKind kind) {
		return switch (kind) {
			case FIREBALL -> 1_000_000_000L;
			case FROST_NOVA -> 1_400_000_000L;
			case ARC_LIGHTNING -> 800_000_000L;
		};
	}

	public long remainingNanos(SkillDefinition skill, long now) {
		return Math.max(0L, cooldownUntil.getOrDefault(skill.id(), 0L) - now);
	}

	public List<SkillDefinition> skills() {
		return skills;
	}

	public List<MagicEffect> effects() {
		return Collections.unmodifiableList(effects);
	}
}
