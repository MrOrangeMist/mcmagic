package com.mrorange.mcmagic;

import com.mrorange.mcmagic.network.SkillCastS2CPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public final class SkillServer {
	private static final Map<UUID, CooldownTracker> COOLDOWNS = new HashMap<>();

	private SkillServer() {
	}

	public static void handleCast(ServerPlayer player, String skillId) {
		Optional<SkillStats> optional = SkillStats.byId(skillId);
		if (optional.isEmpty()) {
			return;
		}

		SkillStats skill = optional.get();
		long now = System.nanoTime();
		CooldownTracker cooldowns = COOLDOWNS.computeIfAbsent(player.getUUID(), ignored -> new CooldownTracker());
		if (cooldowns.remainingNanos(skillId, now) > 0) {
			return;
		}
		cooldowns.start(skillId, now, skill.cooldownMillis());

		ServerLevel level = player.level();
		Vec3 origin = player.getEyePosition();
		Vec3 target = player.pick(48.0, 1.0F, false).getLocation();

		switch (skill) {
			case FIREBALL -> damageArea(player, target, skill.radius(), skill.damage(), true);
			case FROST_NOVA -> frostNova(player, skill);
			case ARC_LIGHTNING -> arcLightning(player, target, skill);
			case METEOR -> damageArea(player, target, skill.radius(), skill.damage(), true);
			case MEND -> player.heal(6.0F);
		}

		SkillCastS2CPayload payload = new SkillCastS2CPayload(skillId, origin, target);
		for (ServerPlayer viewer : level.players()) {
			ServerPlayNetworking.send(viewer, payload);
		}
	}

	private static void frostNova(ServerPlayer player, SkillStats skill) {
		for (LivingEntity target : targets(player, player.position(), skill.radius())) {
			target.hurtServer(player.level(), player.damageSources().indirectMagic(player, player), skill.damage());
			target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 100, 2), player);
		}
	}

	private static void arcLightning(ServerPlayer player, Vec3 center, SkillStats skill) {
		List<LivingEntity> targets = targets(player, center, skill.radius());
		targets.sort(Comparator.comparingDouble(entity -> entity.distanceToSqr(center)));
		int hits = 0;
		for (LivingEntity target : targets) {
			float damage = hits == 0 ? skill.damage() : skill.damage() * 0.5F;
			target.hurtServer(player.level(), player.damageSources().indirectMagic(player, player), damage);
			hits++;
			if (hits >= 3) {
				break;
			}
		}
	}

	private static void damageArea(ServerPlayer player, Vec3 center, double radius, float damage, boolean fire) {
		for (LivingEntity target : targets(player, center, radius)) {
			target.hurtServer(player.level(), player.damageSources().indirectMagic(player, player), damage);
			if (fire) {
				target.setRemainingFireTicks(80);
			}
		}
	}

	private static List<LivingEntity> targets(ServerPlayer player, Vec3 center, double radius) {
		AABB box = new AABB(
			center.x() - radius,
			center.y() - radius,
			center.z() - radius,
			center.x() + radius,
			center.y() + radius,
			center.z() + radius
		);
		List<LivingEntity> targets = new ArrayList<>(player.level().getEntitiesOfClass(LivingEntity.class, box));
		targets.removeIf(entity -> entity == player || !entity.isAlive());
		return targets;
	}
}
