package com.blocomenu;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record GiveBlockPayload(Identifier itemId, int count) implements CustomPayload {
	public static final CustomPayload.Id<GiveBlockPayload> ID =
			new CustomPayload.Id<>(Identifier.of("blocomenu", "give"));

	public static final PacketCodec<RegistryByteBuf, GiveBlockPayload> CODEC = PacketCodec.tuple(
			Identifier.PACKET_CODEC, GiveBlockPayload::itemId,
			PacketCodecs.VAR_INT, GiveBlockPayload::count,
			GiveBlockPayload::new);

	@Override
	public CustomPayload.Id<? extends CustomPayload> getId() {
		return ID;
	}
}
