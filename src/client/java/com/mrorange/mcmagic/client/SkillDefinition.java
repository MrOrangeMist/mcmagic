package com.mrorange.mcmagic.client;

import net.minecraft.client.KeyMapping;
import net.minecraft.world.item.Item;

public record SkillDefinition(
	String id,
	String nameKey,
	Item icon,
	int cooldownMillis,
	SkillRarity rarity,
	int effectColor,
	KeyMapping keyMapping,
	EffectKind effectKind
) {
}
