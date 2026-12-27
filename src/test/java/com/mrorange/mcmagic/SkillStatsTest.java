package com.mrorange.mcmagic;

import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SkillStatsTest {
	@Test
	void catalogContainsFiveUniqueSkills() {
		assertEquals(5, SkillStats.values().length);
		assertEquals(5, Arrays.stream(SkillStats.values()).map(SkillStats::id).distinct().count());
		assertTrue(SkillStats.byId("meteor").isPresent());
		assertTrue(SkillStats.byId("unknown").isEmpty());
	}
}
