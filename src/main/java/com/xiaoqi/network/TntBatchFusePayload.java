package com.xiaoqi.network;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record TntBatchFusePayload(
	List<TntBatchEntry> activeBatches,
	List<TntBatchEntry> lazyBatches,
	boolean hasLazyUpdate
) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<TntBatchFusePayload> ID = new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath("carpet-visualfix", "tnt_batch_fuse"));
	public static final StreamCodec<FriendlyByteBuf, TntBatchFusePayload> CODEC = CustomPacketPayload.codec(
		TntBatchFusePayload::write,
		TntBatchFusePayload::new
	);

	public record TntBatchEntry(double x, double y, double z, int fuse, int count) {
		public void write(FriendlyByteBuf buf) {
			buf.writeDouble(this.x);
			buf.writeDouble(this.y);
			buf.writeDouble(this.z);
			buf.writeVarInt(this.fuse);
			buf.writeVarInt(this.count);
		}

		public static TntBatchEntry read(FriendlyByteBuf buf) {
			return new TntBatchEntry(
				buf.readDouble(),
				buf.readDouble(),
				buf.readDouble(),
				buf.readVarInt(),
				buf.readVarInt()
			);
		}
	}

	public TntBatchFusePayload(FriendlyByteBuf buf) {
		this(readBatches(buf), readBatches(buf), buf.readBoolean());
	}

	private static List<TntBatchEntry> readBatches(FriendlyByteBuf buf) {
		int size = buf.readVarInt();
		List<TntBatchEntry> list = new ArrayList<>(size);
		for (int i = 0; i < size; i++) {
			list.add(TntBatchEntry.read(buf));
		}
		return list;
	}

	public void write(FriendlyByteBuf buf) {
		writeBatches(buf, this.activeBatches);
		writeBatches(buf, this.lazyBatches);
		buf.writeBoolean(this.hasLazyUpdate);
	}

	private static void writeBatches(FriendlyByteBuf buf, List<TntBatchEntry> list) {
		if (list == null) {
			buf.writeVarInt(0);
			return;
		}
		buf.writeVarInt(list.size());
		for (TntBatchEntry entry : list) {
			entry.write(buf);
		}
	}

	@Override
	public CustomPacketPayload.Type<TntBatchFusePayload> type() {
		return ID;
	}
}
