package com.mrorange.mcmagic.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.mrorange.mcmagic.CooldownTracker;
import com.mrorange.mcmagic.McMagic;
import com.mrorange.mcmagic.SkillStats;
import com.mrorange.mcmagic.network.SkillCastC2SPayload;
import com.mrorange.mcmagic.network.SkillCastS2CPayload;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingContext;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class SkillManager {
	private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(McMagic.id("skills"));

	private final List<SkillDefinition> skills;
	private final CooldownTracker cooldowns = new CooldownTracker();
	private final List<MagicEffect> effects = new ArrayList<>();

	public SkillManager() {
		skills = List.of(
			new SkillDefinition(
				SkillStats.FIREBALL.id(),
				"mcmagic.skill.fireball",
				Items.FIRE_CHARGE,
				SkillStats.FIREBALL.cooldownMillis(),
				SkillRarity.RARE,
				0xFFFF7A1A,
				key("fireball", InputConstants.KEY_R),
				EffectKind.FIREBALL
			),
			new SkillDefinition(
				SkillStats.FROST_NOVA.id(),
				"mcmagic.skill.frost_nova",
				Items.SNOWBALL,
				SkillStats.FROST_NOVA.cooldownMillis(),
				SkillRarity.UNCOMMON,
				0xFF66D9FF,
				key("frost_nova", InputConstants.KEY_F),
				EffectKind.FROST_NOVA
			),
			new SkillDefinition(
				SkillStats.ARC_LIGHTNING.id(),
				"mcmagic.skill.arc_lightning",
				Items.BLAZE_ROD,
				SkillStats.ARC_LIGHTNING.cooldownMillis(),
				SkillRarity.EPIC,
				0xFFC06CFF,
				key("arc_lightning", InputConstants.KEY_V),
				EffectKind.ARC_LIGHTNING
			),
			new SkillDefinition(
				SkillStats.METEOR.id(),
				"mcmagic.skill.meteor",
				Items.NETHER_STAR,
				SkillStats.METEOR.cooldownMillis(),
				SkillRarity.LEGENDARY,
				0xFFFF3D00,
				key("meteor", InputConstants.KEY_C),
				EffectKind.METEOR
			),
			new SkillDefinition(
				SkillStats.MEND.id(),
				"mcmagic.skill.mend",
				Items.GOLDEN_APPLE,
				SkillStats.MEND.cooldownMillis(),
				SkillRarity.RARE,
				0xFF55FF77,
				key("mend", InputConstants.KEY_G),
				EffectKind.MEND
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
			cooldowns.clear();
			return;
		}
		if (client.gui.screen() != null) {
			return;
		}

		for (SkillDefinition skill : skills) {
			if (skill.keyMapping().consumeClick()) {
				cast(skill);
			}
		}
	}

	private void cast(SkillDefinition skill) {
		ClientPlayNetworking.send(new SkillCastC2SPayload(skill.id()));
	}

	public void receiveCast(SkillCastS2CPayload payload) {
		SkillDefinition skill = find(payload.skillId());
		if (skill == null) {
			return;
		}

		long now = System.nanoTime();
		cooldowns.start(skill.id(), now, skill.cooldownMillis());
		effects.add(new MagicEffect(
			skill.effectKind(),
			payload.origin(),
			payload.target(),
			now,
			durationNanos(skill.effectKind()),
			skill.effectColor(),
			now
		));

		Minecraft client = Minecraft.getInstance();
		if (client.player == null) {
			return;
		}
		switch (skill.effectKind()) {
			case FIREBALL, METEOR -> client.player.playSound(SoundEvents.FIREWORK_ROCKET_LAUNCH, 0.8F, 1.2F);
			case FROST_NOVA -> client.player.playSound(SoundEvents.END_GATEWAY_SPAWN, 0.6F, 1.5F);
			case ARC_LIGHTNING -> client.player.playSound(SoundEvents.LIGHTNING_BOLT_THUNDER, 0.6F, 1.7F);
			case MEND -> client.player.playSound(SoundEvents.END_GATEWAY_SPAWN, 0.5F, 1.8F);
		}
	}

	private SkillDefinition find(String id) {
		for (SkillDefinition skill : skills) {
			if (skill.id().equals(id)) {
				return skill;
			}
		}
		return null;
	}

	private static long durationNanos(EffectKind kind) {
		return switch (kind) {
			case FIREBALL -> 1_000_000_000L;
			case FROST_NOVA -> 1_400_000_000L;
			case ARC_LIGHTNING -> 800_000_000L;
			case METEOR -> 1_600_000_000L;
			case MEND -> 1_200_000_000L;
		};
	}

	public long remainingNanos(SkillDefinition skill, long now) {
		return cooldowns.remainingNanos(skill.id(), now);
	}

	public List<SkillDefinition> skills() {
		return skills;
	}

	public List<MagicEffect> effects() {
		return Collections.unmodifiableList(effects);
	}
}
