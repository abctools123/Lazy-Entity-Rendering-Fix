package com.xiaoqi.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record SyncVisualFixPayload(
	boolean lazyEntityRenderingFix,
	boolean tntMotionArrow,
	boolean tntNoFlashScale,
	boolean tntFuseLabel,
	boolean hideFacingArrow
) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<SyncVisualFixPayload> ID = new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath("carpet-visualfix", "sync"));
	public static final StreamCodec<FriendlyByteBuf, SyncVisualFixPayload> CODEC = CustomPacketPayload.codec(
		SyncVisualFixPayload::write,
		SyncVisualFixPayload::new
	);

	public SyncVisualFixPayload(FriendlyByteBuf buf) {
		this(
			buf.readBoolean(),
			buf.readBoolean(),
			buf.readBoolean(),
			buf.readBoolean(),
			buf.readBoolean()
		);
	}

	public void write(FriendlyByteBuf buf) {
		buf.writeBoolean(this.lazyEntityRenderingFix);
		buf.writeBoolean(this.tntMotionArrow);
		buf.writeBoolean(this.tntNoFlashScale);
		buf.writeBoolean(this.tntFuseLabel);
		buf.writeBoolean(this.hideFacingArrow);
	}

	@Override
	public CustomPacketPayload.Type<SyncVisualFixPayload> type() {
		return ID;
	}
}
