package com.mrorange.mcmagic.network;

import com.mrorange.mcmagic.McMagic;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record SkillCastC2SPayload(String skillId) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<SkillCastC2SPayload> TYPE = new CustomPacketPayload.Type<>(McMagic.id("skill_cast_c2s"));
	public static final StreamCodec<RegistryFriendlyByteBuf, SkillCastC2SPayload> CODEC = CustomPacketPayload.codec(
		(payload, buf) -> buf.writeUtf(payload.skillId()),
		buf -> new SkillCastC2SPayload(buf.readUtf())
	);

	@Override
	public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
