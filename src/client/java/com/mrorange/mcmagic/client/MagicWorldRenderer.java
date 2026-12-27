package com.mrorange.mcmagic.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelSubmitContext;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3fc;

public final class MagicWorldRenderer {
	private MagicWorldRenderer() {
	}

	public static void render(LevelSubmitContext context, SkillManager manager) {
		if (manager.effects().isEmpty() || context.poseStack() == null) {
			return;
		}

		Vec3 cameraPosition = context.levelState().cameraRenderState.pos;
		if (cameraPosition == null) {
			return;
		}

		Camera camera = Minecraft.getInstance().gameRenderer.mainCamera();
		Vec3 right = vec(camera.leftVector()).scale(-1);
		Vec3 up = vec(camera.upVector());
		Vec3 view = vec(camera.forwardVector());
		long now = System.nanoTime();

		for (MagicEffect effect : manager.effects()) {
			float progress = effect.progress(now);
			if (progress < 0 || progress > 1) {
				continue;
			}

			RenderState state = new RenderState(
				effect,
				progress,
				(now - effect.startNanos()) / 1_000_000_000.0F,
				cameraPosition,
				right,
				up,
				view
			);
			context.submitNodeCollector().submitCustomGeometry(
				context.poseStack(),
				RenderTypes.debugQuads(),
				(pose, consumer) -> renderEffect(state, pose, consumer)
			);
		}
	}

	private static void renderEffect(RenderState state, PoseStack.Pose pose, VertexConsumer consumer) {
		switch (state.effect().kind()) {
			case FIREBALL -> renderFireball(state, pose, consumer);
			case FROST_NOVA -> renderFrostNova(state, pose, consumer);
			case ARC_LIGHTNING -> renderArcLightning(state, pose, consumer);
			case METEOR -> renderMeteor(state, pose, consumer);
			case MEND -> renderMend(state, pose, consumer);
		}
	}

	private static void renderFireball(RenderState state, PoseStack.Pose pose, VertexConsumer consumer) {
		MagicEffect effect = state.effect();
		float movement = Math.min(1.0F, state.progress() * 1.35F);
		Vec3 position = effect.origin().lerp(effect.target(), movement);
		position = position.add(0, (float) Math.sin(movement * Math.PI) * 1.1, 0);

		for (int i = 6; i >= 1; i--) {
			float trailMovement = movement - i * 0.035F;
			if (trailMovement <= 0) {
				continue;
			}
			Vec3 trail = effect.origin().lerp(effect.target(), trailMovement);
			trail = trail.add(0, (float) Math.sin(trailMovement * Math.PI) * 1.1, 0);
			float trailAlpha = 0.35F * (1.0F - i / 7.0F);
			billboard(state, pose, consumer, trail, 0.16F * (1.0F - i / 7.0F), fade(effect.color(), trailAlpha));
		}

		billboard(state, pose, consumer, position, 0.75F, fade(0xFF441100, 0.38F));
		float pulse = 0.32F + 0.06F * (float) Math.sin(state.seconds() * 18);
		billboard(state, pose, consumer, position, pulse, fade(effect.color(), 0.95F));

		for (int i = 0; i < 3; i++) {
			double angle = state.seconds() * 6 + i * Math.PI * 2 / 3;
			Vec3 offset = new Vec3(Math.cos(angle) * 0.55, Math.sin(angle * 2) * 0.22, Math.sin(angle) * 0.55);
			billboard(state, pose, consumer, position.add(offset), 0.16F, fade(0xFFFFD25A, 0.95F));
		}

		if (state.progress() > 0.55F) {
			float impact = (state.progress() - 0.55F) / 0.45F;
			groundRune(
				state,
				pose,
				consumer,
				effect.target(),
				0.6F + impact * 3.4F,
				state.seconds() * 2,
				fade(effect.color(), 1.0F - impact)
			);
		}
	}

	private static void renderFrostNova(RenderState state, PoseStack.Pose pose, VertexConsumer consumer) {
		MagicEffect effect = state.effect();
		float alpha = 1.0F - state.progress();
		float radius = 0.8F + state.progress() * 5.5F;

		groundRune(state, pose, consumer, effect.origin(), radius, state.seconds() * 1.5, fade(effect.color(), alpha));
		billboard(
			state,
			pose,
			consumer,
			effect.origin().add(0, 0.6, 0),
			1.5F + state.progress() * 1.5F,
			fade(effect.color(), 0.16F * alpha)
		);

		for (int i = 0; i < 8; i++) {
			double angle = i * Math.PI / 4 + state.seconds() * 0.8;
			Vec3 offset = new Vec3(Math.cos(angle) * radius * 0.75, 0.35 + 0.4 * Math.sin(state.progress() * Math.PI), Math.sin(angle) * radius * 0.75);
			billboard(
				state,
				pose,
				consumer,
				effect.origin().add(offset),
				0.25F + 0.45F * alpha,
				fade(0xFFBDEFFF, 0.8F * alpha)
			);
		}
	}

	private static void renderArcLightning(RenderState state, PoseStack.Pose pose, VertexConsumer consumer) {
		MagicEffect effect = state.effect();
		float alpha = 1.0F - state.progress();
		Vec3 direction = effect.target().subtract(effect.origin()).normalize();
		Vec3 side = direction.cross(new Vec3(0, 1, 0));
		if (side.lengthSqr() < 1.0E-4) {
			side = state.right();
		}
		side = side.normalize();
		Vec3 up = side.cross(direction).normalize();
		float seed = (effect.seed() % 100_000L) * 0.01F;
		Vec3 previous = effect.origin();

		for (int i = 1; i <= 14; i++) {
			float fraction = i / 14.0F;
			Vec3 point = effect.origin().lerp(effect.target(), fraction);
			if (i < 14) {
				float jitter = (float) Math.sin(i * 12.9898 + seed) * 0.28F;
				float jitterUp = (float) Math.cos(i * 78.233 + seed) * 0.28F;
				point = point.add(side.scale(jitter)).add(up.scale(jitterUp));
			}

			ribbon(state, pose, consumer, previous, point, 0.14F, fade(effect.color(), 0.25F * alpha));
			ribbon(state, pose, consumer, previous, point, 0.055F, fade(0xFFF4E5FF, 0.95F * alpha));
			previous = point;
		}

		billboard(state, pose, consumer, effect.origin(), 0.25F, fade(effect.color(), alpha));
		groundRune(state, pose, consumer, effect.target(), 0.6F + state.progress() * 2.6F, state.seconds() * 3, fade(effect.color(), alpha));
	}

	private static void renderMeteor(RenderState state, PoseStack.Pose pose, VertexConsumer consumer) {
		MagicEffect effect = state.effect();
		float movement = Math.min(1.0F, state.progress() * 1.2F);
		Vec3 start = effect.origin().add(0, 12, 0);
		Vec3 position = start.lerp(effect.target(), movement);

		for (int i = 8; i >= 1; i--) {
			float trailMovement = movement - i * 0.035F;
			if (trailMovement <= 0) {
				continue;
			}
			Vec3 trail = start.lerp(effect.target(), trailMovement);
			float trailAlpha = 0.45F * (1.0F - i / 9.0F);
			billboard(state, pose, consumer, trail, 0.35F * (1.0F - i / 9.0F), fade(effect.color(), trailAlpha));
		}

		billboard(state, pose, consumer, position, 1.1F, fade(0xFF551100, 0.4F));
		billboard(state, pose, consumer, position, 0.65F, fade(effect.color(), 0.95F));

		for (int i = 0; i < 5; i++) {
			double angle = state.seconds() * 5 + i * Math.PI * 2 / 5;
			Vec3 offset = new Vec3(Math.cos(angle), Math.sin(angle * 2) * 0.4, Math.sin(angle));
			billboard(state, pose, consumer, position.add(offset), 0.18F, fade(0xFFFFB03D, 0.95F));
		}

		if (state.progress() > 0.45F) {
			float impact = (state.progress() - 0.45F) / 0.55F;
			groundRune(
				state,
				pose,
				consumer,
				effect.target(),
				1.0F + impact * 4.5F,
				state.seconds() * 2.5,
				fade(effect.color(), 1.0F - impact)
			);
		}
	}

	private static void renderMend(RenderState state, PoseStack.Pose pose, VertexConsumer consumer) {
		MagicEffect effect = state.effect();
		float alpha = 1.0F - state.progress();

		groundRune(state, pose, consumer, effect.origin(), 1.0F + state.progress() * 2.5F, state.seconds() * 2, fade(effect.color(), alpha));
		billboard(
			state,
			pose,
			consumer,
			effect.origin().add(0, 0.8 + state.progress(), 0),
			1.2F,
			fade(effect.color(), 0.18F * alpha)
		);

		for (int i = 0; i < 12; i++) {
			double angle = i * Math.PI / 6 + state.seconds();
			double radius = 0.5 + (i % 3) * 0.35;
			double height = state.progress() * 2.5 + (i % 4) * 0.25;
			Vec3 offset = new Vec3(Math.cos(angle) * radius, height, Math.sin(angle) * radius);
			billboard(
				state,
				pose,
				consumer,
				effect.origin().add(offset),
				0.16F + 0.12F * alpha,
				fade(0xFFB6FFB6, alpha)
			);
		}
	}

	private static void billboard(RenderState state, PoseStack.Pose pose, VertexConsumer consumer, Vec3 center, float size, int color) {
		Vec3 horizontal = state.right().scale(size);
		Vec3 vertical = state.up().scale(size);
		quad(
			state,
			pose,
			consumer,
			center.subtract(horizontal).add(vertical),
			center.add(horizontal).add(vertical),
			center.add(horizontal).subtract(vertical),
			center.subtract(horizontal).subtract(vertical),
			color
		);
	}

	private static void groundRune(RenderState state, PoseStack.Pose pose, VertexConsumer consumer, Vec3 center, float radius, double rotation, int color) {
		groundRing(state, pose, consumer, center, radius, rotation, color, 40, 0.05F);
		groundRing(state, pose, consumer, center, radius * 0.72F, -rotation * 1.5, color, 32, 0.035F);

		for (int i = 0; i < 8; i++) {
			double angle = rotation + i * Math.PI / 4;
			Vec3 inner = center.add(Math.cos(angle) * radius * 0.78, 0.07, Math.sin(angle) * radius * 0.78);
			Vec3 outer = center.add(Math.cos(angle) * radius, 0.07, Math.sin(angle) * radius);
			groundSegment(state, pose, consumer, inner, outer, color, 0.04F);
		}
	}

	private static void groundRing(RenderState state, PoseStack.Pose pose, VertexConsumer consumer, Vec3 center, float radius, double rotation, int color, int segments, float width) {
		for (int i = 0; i < segments; i++) {
			double first = rotation + i * Math.PI * 2 / segments;
			double second = rotation + (i + 1) * Math.PI * 2 / segments;
			Vec3 firstPoint = center.add(Math.cos(first) * radius, 0.06, Math.sin(first) * radius);
			Vec3 secondPoint = center.add(Math.cos(second) * radius, 0.06, Math.sin(second) * radius);
			groundSegment(state, pose, consumer, firstPoint, secondPoint, color, width);
		}
	}

	private static void groundSegment(RenderState state, PoseStack.Pose pose, VertexConsumer consumer, Vec3 first, Vec3 second, int color, float width) {
		Vec3 delta = second.subtract(first);
		if (delta.lengthSqr() < 1.0E-8) {
			return;
		}
		Vec3 side = new Vec3(-delta.z(), 0, delta.x()).normalize().scale(width * 0.5);
		quad(state, pose, consumer, first.add(side), second.add(side), second.subtract(side), first.subtract(side), color);
	}

	private static void ribbon(RenderState state, PoseStack.Pose pose, VertexConsumer consumer, Vec3 first, Vec3 second, float width, int color) {
		Vec3 direction = second.subtract(first).normalize();
		Vec3 side = direction.cross(state.view());
		if (side.lengthSqr() < 1.0E-4) {
			side = state.right();
		}
		side = side.normalize().scale(width);
		quad(state, pose, consumer, first.add(side), second.add(side), second.subtract(side), first.subtract(side), color);
	}

	private static void quad(RenderState state, PoseStack.Pose pose, VertexConsumer consumer, Vec3 first, Vec3 second, Vec3 third, Vec3 fourth, int color) {
		vertex(state, pose, consumer, first, color);
		vertex(state, pose, consumer, second, color);
		vertex(state, pose, consumer, third, color);
		vertex(state, pose, consumer, fourth, color);
	}

	private static void vertex(RenderState state, PoseStack.Pose pose, VertexConsumer consumer, Vec3 point, int color) {
		consumer.addVertex(
			pose,
			(float) (point.x() - state.camera().x()),
			(float) (point.y() - state.camera().y()),
			(float) (point.z() - state.camera().z())
		).setColor(
			(color >>> 16) & 0xFF,
			(color >>> 8) & 0xFF,
			color & 0xFF,
			(color >>> 24) & 0xFF
		);
	}

	private static int fade(int color, float alpha) {
		int alphaByte = Math.round(((color >>> 24) & 0xFF) * Math.max(0.0F, Math.min(1.0F, alpha)));
		return (color & 0x00FFFFFF) | (alphaByte << 24);
	}

	private static Vec3 vec(Vector3fc vector) {
		return new Vec3(vector.x(), vector.y(), vector.z());
	}

	private record RenderState(
		MagicEffect effect,
		float progress,
		float seconds,
		Vec3 camera,
		Vec3 right,
		Vec3 up,
		Vec3 view
	) {
	}
}
