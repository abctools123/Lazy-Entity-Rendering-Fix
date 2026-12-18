package com.xiaoqi.util;

import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ChunkLevel;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;

public class ServerLazyChunkHelper {
	/**
	 * Determines if a chunk at the given ChunkPos in ServerLevel is lazy (non-entity-ticking, but accessible/loaded).
	 * In Minecraft 1.21 ticket levels:
	 * Level <= 31: Entity Ticking (Active)
	 * Level == 32: Block Ticking (Lazy chunk: blocks and redstone tick, entities do NOT tick)
	 * Level == 33: Full / Border (Inaccessible for ticks, but loaded)
	 * Level > 33: Inaccessible / Unloaded
	 */
	public static boolean isInLazyChunk(ServerLevel world, ChunkPos chunkPos) {
		ChunkHolder chunkHolder = world.getChunkSource().chunkMap.getUpdatingChunkIfPresent(chunkPos.pack());
		if (chunkHolder == null) {
			return false;
		}
		int level = chunkHolder.getTicketLevel();
		return !ChunkLevel.isEntityTicking(level) && ChunkLevel.isLoaded(level);
	}

	public static boolean isInLazyChunk(Entity entity) {
		if (entity.level() instanceof ServerLevel serverWorld) {
			return isInLazyChunk(serverWorld, entity.chunkPosition());
		}
		return false;
	}
}
