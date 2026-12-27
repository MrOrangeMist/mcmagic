package com.mrorange.mcmagic.client;

public enum SkillRarity {
	COMMON(0xFFB8B8B8),
	UNCOMMON(0xFF55FF77),
	RARE(0xFF55AAFF),
	EPIC(0xFFC06CFF),
	LEGENDARY(0xFFFFC83D);

	private final int color;

	SkillRarity(int color) {
		this.color = color;
	}

	public int color() {
		return color;
	}
}
