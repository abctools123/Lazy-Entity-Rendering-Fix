package com.xiaoqi;

import carpet.CarpetSettings;
import com.xiaoqi.ducks.LazyEntityTracker;
import it.unimi.dsi.fastutil.ints.Int2BooleanOpenHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;

public class LazyChunkHelper {
	private static final Int2BooleanOpenHashMap PENDING_STATES = new Int2BooleanOpenHashMap();

	public static synchronized void setEntityLazy(int entityId, boolean isLazy, ClientLevel world) {
		if (world != null) {
			Entity entity = world.getEntity(entityId);
			if (entity instanceof LazyEntityTracker tracker) {
				tracker.carpetVisualFix$setLazy(isLazy);
				return;
			}
		}
		PENDING_STATES.put(entityId, isLazy);
	}

	public static synchronized void onDisconnected() {
		PENDING_STATES.clear();
	}

	public static boolean isLazyChunk(int chunkX, int chunkZ) {
		Minecraft client = Minecraft.getInstance();
		ClientLevel world = client.level;
		LocalPlayer player = client.player;
		
		if (world == null || player == null) {
			return false;
		}
		
		ChunkPos playerChunkPos = player.chunkPosition();
		int simulationDistance = client.options.simulationDistance().get();
		
		int dx = Math.abs(chunkX - playerChunkPos.x());
		int dz = Math.abs(chunkZ - playerChunkPos.z());
		
		boolean inSimulationDistance = dx <= simulationDistance && dz <= simulationDistance;
		LevelChunk chunk = world.getChunkSource().getChunk(chunkX, chunkZ, ChunkStatus.FULL, false);
		boolean chunkLoaded = chunk != null;
		
		boolean playerCanLoadChunks = canPlayerLoadChunks(player);
		return (!inSimulationDistance || !playerCanLoadChunks) && chunkLoaded;
	}

	public static boolean isInLazyChunk(Entity entity) {
		synchronized (LazyChunkHelper.class) {
			if (PENDING_STATES.containsKey(entity.getId())) {
				boolean pending = PENDING_STATES.remove(entity.getId());
				if (entity instanceof LazyEntityTracker tracker) {
					tracker.carpetVisualFix$setLazy(pending);
				}
			}
		}

		if (entity instanceof LazyEntityTracker tracker && tracker.carpetVisualFix$isLazy()) {
			return true;
		}

		Minecraft client = Minecraft.getInstance();
		if (client.level == null || client.player == null) {
			return false;
		}

		ChunkPos entityChunkPos = entity.chunkPosition();
		return isLazyChunk(entityChunkPos.x(), entityChunkPos.z());
	}
	
	private static boolean canPlayerLoadChunks(LocalPlayer player) {
		if (player.isCreative() && !CarpetSettings.creativePlayersLoadChunks) {
			return false;
		}
		return true;
	}
}
