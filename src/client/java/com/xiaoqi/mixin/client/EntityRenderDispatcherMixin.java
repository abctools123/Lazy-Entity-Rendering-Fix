package com.xiaoqi.mixin.client;

import com.xiaoqi.CarpetVisualFixSettings;
import com.xiaoqi.network.C2SF3BStatePayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexRendering;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderDispatcher.class)
public abstract class EntityRenderDispatcherMixin {
	@Inject(method = "setRenderHitboxes", at = @At("HEAD"))
	private void onSetRenderHitboxes(boolean renderHitboxes, CallbackInfo ci) {
		if (ClientPlayNetworking.canSend(C2SF3BStatePayload.ID)) {
			ClientPlayNetworking.send(new C2SF3BStatePayload(renderHitboxes));
		}
	}

	@Redirect(
		method = "renderHitbox",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/render/VertexRendering;drawVector(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumer;Lorg/joml/Vector3f;Lnet/minecraft/util/math/Vec3d;I)V"
		)
	)
	private static void onDrawFacingArrow(MatrixStack matrices, VertexConsumer consumer, Vector3f offset, Vec3d direction, int color) {
		if (!CarpetVisualFixSettings.hideFacingArrow) {
			VertexRendering.drawVector(matrices, consumer, offset, direction, color);
		}
	}
}
