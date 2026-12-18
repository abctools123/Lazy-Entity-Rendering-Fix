package com.xiaoqi;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexRendering;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.TntEntity;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector3f;

public class TntDebugRenderer {
	public static void render(WorldRenderContext context) {
		MinecraftClient client = MinecraftClient.getInstance();
		if (client.world == null || client.player == null) {
			return;
		}
		if (!client.getEntityRenderDispatcher().shouldRenderHitboxes()) {
			return;
		}

		MatrixStack matrices = context.matrixStack();
		VertexConsumerProvider consumers = context.consumers();
		Vec3d cameraPos = context.camera().getPos();
		float tickDelta = context.tickCounter().getTickDelta(false);

		if (CarpetVisualFixSettings.tntMotionArrow) {
			VertexConsumer lines = consumers.getBuffer(RenderLayer.getLines());
			for (Entity entity : client.world.getEntities()) {
				if (entity instanceof TntEntity tnt) {
					Vec3d velocity = tnt.getVelocity();
					if (velocity.lengthSquared() >= 1.0E-8) {
						Vec3d start = tnt.getLerpedPos(tickDelta);
						matrices.push();
						matrices.translate(start.x - cameraPos.x, start.y - cameraPos.y, start.z - cameraPos.z);
						VertexRendering.drawVector(matrices, lines, new Vector3f(0.0F, 0.0F, 0.0F), velocity, 0xFFFFFF00);
						matrices.pop();
					}
				}
			}
			if (consumers instanceof VertexConsumerProvider.Immediate immediate) {
				immediate.draw();
			}
		}

		if (CarpetVisualFixSettings.tntFuseLabel) {
			ClientTntClusterManager.renderClusters(matrices, consumers, cameraPos.x, cameraPos.y, cameraPos.z);
		}
	}
}
