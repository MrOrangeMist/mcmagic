package com.mrorange.mcmagic.client;

import net.minecraft.world.phys.Vec3;

public record MagicEffect(
	EffectKind kind,
	Vec3 origin,
	Vec3 target,
	long startNanos,
	long durationNanos,
	int color,
	long seed
) {
	public float progress(long now) {
		return (now - startNanos) / (float) durationNanos;
	}

	public boolean isAlive(long now) {
		return now < startNanos + durationNanos;
	}
}
