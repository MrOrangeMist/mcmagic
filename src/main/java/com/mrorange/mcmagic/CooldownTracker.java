package com.mrorange.mcmagic;

import java.util.HashMap;
import java.util.Map;

public final class CooldownTracker {
	private final Map<String, Long> cooldownUntil = new HashMap<>();

	public void start(String id, long nowNanos, long cooldownMillis) {
		cooldownUntil.put(id, nowNanos + cooldownMillis * 1_000_000L);
	}

	public long remainingNanos(String id, long nowNanos) {
		return Math.max(0L, cooldownUntil.getOrDefault(id, 0L) - nowNanos);
	}

	public void clear() {
		cooldownUntil.clear();
	}
}
