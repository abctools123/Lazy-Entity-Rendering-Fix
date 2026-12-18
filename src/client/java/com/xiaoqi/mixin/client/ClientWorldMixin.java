package com.xiaoqi.mixin.client;

import com.xiaoqi.CarpetVisualFixSettings;
import com.xiaoqi.LazyChunkHelper;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientLevel.class)
public abstract class ClientWorldMixin {
	@Inject(
		method = "tickNonPassenger",
		at = @At("HEAD"),
		cancellable = true
	)
	private void onTickEntity(Entity entity, CallbackInfo ci) {
		if (entity instanceof Player) {
			return;
		}
		
		if (!CarpetVisualFixSettings.isFixEnabled()) {
			return;
		}
		
		if (LazyChunkHelper.isInLazyChunk(entity)) {
			entity.setDeltaMovement(Vec3.ZERO);

			entity.getInterpolation().cancel();

			ci.cancel();
		}
	}

	@Inject(
		method = "tickPassenger",
		at = @At("HEAD"),
		cancellable = true
	)
	private void onTickPassenger(Entity entity, Entity passenger, CallbackInfo ci) {
		if (passenger instanceof Player) {
			return;
		}

		if (!CarpetVisualFixSettings.isFixEnabled()) {
			return;
		}

		if (LazyChunkHelper.isInLazyChunk(passenger)) {
			passenger.setDeltaMovement(Vec3.ZERO);

			passenger.getInterpolation().cancel();

			ci.cancel();
		}
	}
}
