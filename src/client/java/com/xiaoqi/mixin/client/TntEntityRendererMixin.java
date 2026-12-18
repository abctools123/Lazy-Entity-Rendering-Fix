package com.xiaoqi.mixin.client;

import com.xiaoqi.CarpetVisualFixSettings;
import net.minecraft.client.renderer.entity.TntRenderer;
import net.minecraft.client.renderer.entity.state.TntRenderState;
import net.minecraft.world.entity.item.PrimedTnt;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;
import java.util.WeakHashMap;

@Mixin(TntRenderer.class)
public abstract class TntEntityRendererMixin {
	@Unique
	private static final float NEUTRAL_FUSE = 85.0F;

	@Unique
	private static final Map<PrimedTnt, Integer> LAST_FUSE = new WeakHashMap<>();

	@Inject(
		method = "extractRenderState(Lnet/minecraft/world/entity/item/PrimedTnt;Lnet/minecraft/client/renderer/entity/state/TntRenderState;F)V",
		at = @At("TAIL")
	)
	private void onUpdateRenderState(PrimedTnt entity, TntRenderState state, float tickProgress, CallbackInfo ci) {
		int fuse = entity.getFuse();

		if (CarpetVisualFixSettings.tntNoFlashScale) {
			state.fuseRemainingInTicks = NEUTRAL_FUSE;
			return;
		}

		Integer last = LAST_FUSE.get(entity);
		if (last != null && last.intValue() == fuse) {
			state.fuseRemainingInTicks = fuse + 1.0F;
		}
		LAST_FUSE.put(entity, fuse);
	}
}
