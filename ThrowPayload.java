package dev.voidguillotine;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client to server: "the attack button was clicked". Carries no data; the server decides everything. */
public record ThrowPayload() implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<ThrowPayload> TYPE = new CustomPacketPayload.Type<>(VoidGuillotine.id("throw"));
	public static final StreamCodec<RegistryFriendlyByteBuf, ThrowPayload> CODEC = StreamCodec.unit(new ThrowPayload());

	@Override
	public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
