package com.xiaoqi.mixin;

import com.xiaoqi.CarpetVisualFixSettings;
import com.xiaoqi.network.EntityLazyStatePayload;
import com.xiaoqi.util.ServerF3BTracker;
import com.xiaoqi.util.ServerLazyChunkHelper;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundEntityPositionSyncPacket;
import net.minecraft.network.protocol.game.ClientboundMoveEntityPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.UpdateInterval;
import net.minecraft.world.entity.item.PrimedTnt;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Consumer;

@Mixin(ServerEntity.class)
public abstract class EntityTrackerEntryMixin {
	@Shadow @Final private Entity entity;
	@Shadow @Final private ServerLevel level;
	@Shadow @Final private ServerEntity.Synchronizer synchronizer;

	@Unique private double lastTrackedX;
	@Unique private double lastTrackedY;
	@Unique private double lastTrackedZ;
	@Unique private boolean coordsInitialized = false;
	@Unique private boolean lastLazyState = false;

	@Inject(
		method = "<init>",
		at = @At("RETURN")
	)
	private void onInit(ServerLevel level, Entity entity, UpdateInterval updateInterval, boolean trackDelta, ServerEntity.Synchronizer synchronizer, CallbackInfo ci) {
		this.lastTrackedX = entity.getX();
		this.lastTrackedY = entity.getY();
		this.lastTrackedZ = entity.getZ();
		this.coordsInitialized = true;
		this.lastLazyState = CarpetVisualFixSettings.isFixEnabled() && isInLazyChunk();
	}

	@Inject(
		method = "sendPairingData",
		at = @At("TAIL")
	)
	private void onSendPackets(ServerPlayer player, Consumer<Packet<ClientGamePacketListener>> sender, CallbackInfo ci) {
		if (CarpetVisualFixSettings.isFixEnabled() && isInLazyChunk()) {
			ServerPlayNetworking.send(player, new EntityLazyStatePayload(this.entity.getId(), true));
		}
	}

	@Inject(
		method = "sendChanges",
		at = @At("TAIL")
	)
	private void onTick(CallbackInfo ci) {
		if (!this.coordsInitialized) {
			this.lastTrackedX = this.entity.getX();
			this.lastTrackedY = this.entity.getY();
			this.lastTrackedZ = this.entity.getZ();
			this.coordsInitialized = true;
			this.lastLazyState = CarpetVisualFixSettings.isFixEnabled() && isInLazyChunk();
			return;
		}

		boolean isLazy = CarpetVisualFixSettings.isFixEnabled() && isInLazyChunk();
		if (isLazy != this.lastLazyState) {
			this.lastLazyState = isLazy;
			this.synchronizer.sendToTrackingPlayers(ServerPlayNetworking.createClientboundPacket(new EntityLazyStatePayload(this.entity.getId(), isLazy)));
		}

		if (!isLazy) {
			this.lastTrackedX = this.entity.getX();
			this.lastTrackedY = this.entity.getY();
			this.lastTrackedZ = this.entity.getZ();
			return;
		}

		boolean movedThisTick = this.entity.getX() != this.lastTrackedX
			|| this.entity.getY() != this.lastTrackedY
			|| this.entity.getZ() != this.lastTrackedZ;

		if (movedThisTick) {
			this.synchronizer.sendToTrackingPlayers(ClientboundEntityPositionSyncPacket.of(this.entity));
			this.lastTrackedX = this.entity.getX();
			this.lastTrackedY = this.entity.getY();
			this.lastTrackedZ = this.entity.getZ();
			this.entity.needsSync = false;
		} else {
			this.entity.needsSync = false;
		}
	}

	@Redirect(
		method = "sendChanges",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/server/level/ServerEntity$Synchronizer;sendToTrackingPlayers(Lnet/minecraft/network/protocol/Packet;)V"
		)
	)
	private void onSendToListeners(ServerEntity.Synchronizer sender, Packet<? super ClientGamePacketListener> packet) {
		if (CarpetVisualFixSettings.isFixEnabled() && isInLazyChunk()) {
			if (packet instanceof ClientboundMoveEntityPacket || packet instanceof ClientboundSetEntityMotionPacket) {
				return;
			}
		}
		sender.sendToTrackingPlayers(packet);
	}

	@Redirect(
		method = "sendChanges",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/server/level/ServerEntity$Synchronizer;sendToTrackingPlayersAndSelf(Lnet/minecraft/network/protocol/Packet;)V"
		)
	)
	private void onSendToSelfAndListeners(ServerEntity.Synchronizer sender, Packet<? super ClientGamePacketListener> packet) {
		if (CarpetVisualFixSettings.isFixEnabled() && isInLazyChunk()) {
			if (packet instanceof ClientboundSetEntityMotionPacket) {
				return;
			}
		}
		if (this.entity instanceof PrimedTnt && (CarpetVisualFixSettings.isFixEnabled() || CarpetVisualFixSettings.tntFuseLabel)) {
			if (packet instanceof ClientboundSetEntityDataPacket) {
				sender.sendToTrackingPlayersFiltered(packet, player -> !ServerF3BTracker.hasF3B(player));
				return;
			}
		}
		sender.sendToTrackingPlayersAndSelf(packet);
	}

	@Redirect(
		method = "sendDirtyEntityData",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/server/level/ServerEntity$Synchronizer;sendToTrackingPlayersAndSelf(Lnet/minecraft/network/protocol/Packet;)V"
		)
	)
	private void onSendDirtyEntityData(ServerEntity.Synchronizer sender, Packet<? super ClientGamePacketListener> packet) {
		if (this.entity instanceof PrimedTnt && (CarpetVisualFixSettings.isFixEnabled() || CarpetVisualFixSettings.tntFuseLabel)) {
			if (packet instanceof ClientboundSetEntityDataPacket) {
				sender.sendToTrackingPlayersFiltered(packet, player -> !ServerF3BTracker.hasF3B(player));
				return;
			}
		}
		sender.sendToTrackingPlayersAndSelf(packet);
	}

	private boolean isInLazyChunk() {
		return ServerLazyChunkHelper.isInLazyChunk(this.level, this.entity.chunkPosition());
	}
}
