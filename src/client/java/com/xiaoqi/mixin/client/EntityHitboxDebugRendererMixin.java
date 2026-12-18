package com.xiaoqi.mixin.client;

import com.xiaoqi.CarpetVisualFixSettings;
import com.xiaoqi.ClientTntClusterManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.debug.EntityHitboxDebugRenderer;
import net.minecraft.gizmos.GizmoProperties;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.util.debug.DebugValueAccess;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityHitboxDebugRenderer.class)
public abstract class EntityHitboxDebugRendererMixin {
	@Shadow @Final Minecraft minecraft;

	@Shadow
	private Entity getServerEntity(Entity entity) {
		return null;
	}

	@Redirect(
		method = "showHitboxes",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/gizmos/Gizmos;arrow(Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;I)Lnet/minecraft/gizmos/GizmoProperties;",
			ordinal = 0
		)
	)
	private GizmoProperties onDrawFacingArrow(Vec3 start, Vec3 end, int color) {
		if (CarpetVisualFixSettings.hideFacingArrow) {
			return null;
		}
		return Gizmos.arrow(start, end, color);
	}

	@Inject(
		method = "showHitboxes",
		at = @At("TAIL")
	)
	private void onDrawHitboxTail(Entity entity, float tickProgress, boolean serverSide, CallbackInfo ci) {
		if (!serverSide && CarpetVisualFixSettings.tntMotionArrow && entity instanceof PrimedTnt tnt) {
			Entity target = tnt;
			if (this.minecraft.getSingleplayerServer() != null) {
				Entity serverEntity = getServerEntity(tnt);
				if (serverEntity != null) {
					target = serverEntity;
				}
			}

			Vec3 velocity = target.getDeltaMovement();
			if (velocity.lengthSqr() >= 1.0E-8) {
				Vec3 start = tnt.getPosition(tickProgress);
				Vec3 end = start.add(velocity);
				Gizmos.arrow(start, end, 0xFFFFFF00);
			}
		}
	}

	@Inject(
		method = "emitGizmos",
		at = @At("TAIL")
	)
	private void onRenderTail(double cameraX, double cameraY, double cameraZ, DebugValueAccess dataStore, Frustum frustum, float tickProgress, CallbackInfo ci) {
		if (CarpetVisualFixSettings.tntFuseLabel) {
			ClientTntClusterManager.renderClusters(cameraX, cameraY, cameraZ, frustum);
		}
	}
}
