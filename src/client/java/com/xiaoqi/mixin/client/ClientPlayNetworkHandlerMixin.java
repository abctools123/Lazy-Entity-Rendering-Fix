package com.xiaoqi.mixin.client;

import com.xiaoqi.CarpetVisualFixSettings;
import com.xiaoqi.LazyChunkHelper;
import com.xiaoqi.ducks.LazyEntityTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundEntityPositionSyncPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.network.protocol.game.ClientboundTeleportEntityPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public abstract class ClientPlayNetworkHandlerMixin {
	@Shadow private ClientLevel level;

	@Inject(
		method = "handleSetEntityMotion",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/entity/Entity;lerpMotion(Lnet/minecraft/world/phys/Vec3;)V"
		),
		cancellable = true
	)
	private void onEntityVelocityUpdate(ClientboundSetEntityMotionPacket packet, CallbackInfo ci) {
		if (!CarpetVisualFixSettings.isFixEnabled() || this.level == null) {
			return;
		}

		Entity entity = this.level.getEntity(packet.id());
		if (entity != null && !(entity instanceof Player) && isLazy(entity)) {
			ci.cancel();
		}
	}

	@Inject(
		method = "handleEntityPositionSync",
		at = @At("TAIL")
	)
	private void onEntityPositionSync(ClientboundEntityPositionSyncPacket packet, CallbackInfo ci) {
		if (!CarpetVisualFixSettings.isFixEnabled() || this.level == null) {
			return;
		}

		Entity entity = this.level.getEntity(packet.id());
		if (entity != null && !(entity instanceof Player)) {
			Vec3 pos = packet.values().position();
			ChunkPos targetChunk = ChunkPos.containing(BlockPos.containing(pos));
			if (isLazy(entity) || LazyChunkHelper.isLazyChunk(targetChunk.x(), targetChunk.z())) {
				snapEntity(entity, pos, packet.values().yRot(), packet.values().xRot());
			}
		}
	}

	@Inject(
		method = "handleTeleportEntity",
		at = @At("TAIL")
	)
	private void onEntityPosition(ClientboundTeleportEntityPacket packet, CallbackInfo ci) {
		if (!CarpetVisualFixSettings.isFixEnabled() || this.level == null) {
			return;
		}

		Entity entity = this.level.getEntity(packet.id());
		if (entity != null && !(entity instanceof Player)) {
			Vec3 targetPos = packet.relatives().isEmpty() ? packet.change().position() : entity.position();
			ChunkPos targetChunk = ChunkPos.containing(BlockPos.containing(targetPos));
			if (isLazy(entity) || LazyChunkHelper.isLazyChunk(targetChunk.x(), targetChunk.z())) {
				float targetYaw = packet.relatives().contains(Relative.Y_ROT) ? entity.getYRot() : packet.change().yRot();
				float targetPitch = packet.relatives().contains(Relative.X_ROT) ? entity.getXRot() : packet.change().xRot();
				snapEntity(entity, targetPos, targetYaw, targetPitch);
			}
		}
	}

	@Unique
	private boolean isLazy(Entity entity) {
		if (entity instanceof LazyEntityTracker tracker && tracker.carpetVisualFix$isLazy()) {
			return true;
		}
		return LazyChunkHelper.isInLazyChunk(entity);
	}

	@Unique
	private void snapEntity(Entity entity, Vec3 pos, float yaw, float pitch) {
		entity.snapTo(pos, yaw, pitch);
		entity.getInterpolation().cancel();
	}
}
