package com.xiaoqi.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record EntityLazyStatePayload(int entityId, boolean isLazy) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<EntityLazyStatePayload> ID = new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath("carpet-visualfix", "entity_lazy_state"));
	public static final StreamCodec<FriendlyByteBuf, EntityLazyStatePayload> CODEC = CustomPacketPayload.codec(
		EntityLazyStatePayload::write,
		EntityLazyStatePayload::new
	);

	public EntityLazyStatePayload(FriendlyByteBuf buf) {
		this(buf.readVarInt(), buf.readBoolean());
	}

	public void write(FriendlyByteBuf buf) {
		buf.writeVarInt(this.entityId);
		buf.writeBoolean(this.isLazy);
	}

	@Override
	public CustomPacketPayload.Type<EntityLazyStatePayload> type() {
		return ID;
	}
}
