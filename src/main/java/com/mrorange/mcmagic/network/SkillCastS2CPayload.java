package com.mrorange.mcmagic.network;

import com.mrorange.mcmagic.McMagic;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.phys.Vec3;

public record SkillCastS2CPayload(String skillId, Vec3 origin, Vec3 target) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<SkillCastS2CPayload> TYPE = new CustomPacketPayload.Type<>(McMagic.id("skill_cast_s2c"));
	public static final StreamCodec<RegistryFriendlyByteBuf, SkillCastS2CPayload> CODEC = CustomPacketPayload.codec(
		(payload, buf) -> {
			buf.writeUtf(payload.skillId());
			writeVec(buf, payload.origin());
			writeVec(buf, payload.target());
		},
		buf -> new SkillCastS2CPayload(buf.readUtf(), readVec(buf), readVec(buf))
	);

	private static void writeVec(FriendlyByteBuf buf, Vec3 vec) {
		buf.writeDouble(vec.x());
		buf.writeDouble(vec.y());
		buf.writeDouble(vec.z());
	}

	private static Vec3 readVec(FriendlyByteBuf buf) {
		return new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble());
	}

	@Override
	public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
