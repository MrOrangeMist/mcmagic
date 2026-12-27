package com.mrorange.mcmagic;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CooldownTrackerTest {
	@Test
	void startsAndExpiresCooldown() {
		CooldownTracker tracker = new CooldownTracker();
		long now = 1_000_000_000L;

		tracker.start("fireball", now, 3000);

		assertEquals(3_000_000_000L, tracker.remainingNanos("fireball", now));
		assertEquals(1_000_000_000L, tracker.remainingNanos("fireball", now + 2_000_000_000L));
		assertEquals(0L, tracker.remainingNanos("fireball", now + 3_000_000_000L));
	}

	@Test
	void unknownAndClearedSkillsHaveNoCooldown() {
		CooldownTracker tracker = new CooldownTracker();

		assertEquals(0L, tracker.remainingNanos("unknown", 0L));
		tracker.start("blink", 0L, 1000);
		tracker.clear();
		assertEquals(0L, tracker.remainingNanos("blink", 0L));
	}
}
