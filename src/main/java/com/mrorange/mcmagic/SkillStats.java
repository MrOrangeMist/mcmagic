package com.mrorange.mcmagic;

import java.util.Optional;

public enum SkillStats {
	FIREBALL("fireball", 3000, 8.0F, 3.0),
	FROST_NOVA("frost_nova", 6000, 3.0F, 5.0),
	ARC_LIGHTNING("arc_lightning", 4500, 12.0F, 6.0),
	METEOR("meteor", 10000, 18.0F, 4.0),
	MEND("mend", 12000, 0.0F, 0.0);

	private final String id;
	private final int cooldownMillis;
	private final float damage;
	private final double radius;

	SkillStats(String id, int cooldownMillis, float damage, double radius) {
		this.id = id;
		this.cooldownMillis = cooldownMillis;
		this.damage = damage;
		this.radius = radius;
	}

	public String id() {
		return id;
	}

	public int cooldownMillis() {
		return cooldownMillis;
	}

	public float damage() {
		return damage;
	}

	public double radius() {
		return radius;
	}

	public static Optional<SkillStats> byId(String id) {
		for (SkillStats skill : values()) {
			if (skill.id.equals(id)) {
				return Optional.of(skill);
			}
		}
		return Optional.empty();
	}
}
