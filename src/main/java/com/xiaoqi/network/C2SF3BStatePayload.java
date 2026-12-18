package com.xiaoqi.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record C2SF3BStatePayload(boolean enabled) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<C2SF3BStatePayload> ID = new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath("carpet-visualfix", "f3b_state"));
	public static final StreamCodec<FriendlyByteBuf, C2SF3BStatePayload> CODEC = CustomPacketPayload.codec(
		C2SF3BStatePayload::write,
		C2SF3BStatePayload::new
	);

	public C2SF3BStatePayload(FriendlyByteBuf buf) {
		this(buf.readBoolean());
	}

	public void write(FriendlyByteBuf buf) {
		buf.writeBoolean(this.enabled);
	}

	@Override
	public CustomPacketPayload.Type<C2SF3BStatePayload> type() {
		return ID;
	}
}
