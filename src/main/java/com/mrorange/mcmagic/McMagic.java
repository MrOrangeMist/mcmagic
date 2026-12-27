package com.mrorange.mcmagic;

import com.mrorange.mcmagic.network.SkillCastC2SPayload;
import com.mrorange.mcmagic.network.SkillCastS2CPayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.resources.Identifier;

public class McMagic implements ModInitializer {
	public static final String MOD_ID = "mcmagic";

	@Override
	public void onInitialize() {
		PayloadTypeRegistry.serverboundPlay().register(SkillCastC2SPayload.TYPE, SkillCastC2SPayload.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(SkillCastS2CPayload.TYPE, SkillCastS2CPayload.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(
			SkillCastC2SPayload.TYPE,
			(payload, context) -> SkillServer.handleCast(context.player(), payload.skillId())
		);
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
