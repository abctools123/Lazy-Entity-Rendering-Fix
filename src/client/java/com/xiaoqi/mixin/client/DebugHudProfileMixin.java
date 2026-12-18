package com.xiaoqi.mixin.client;

import com.xiaoqi.network.C2SF3BStatePayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.gui.components.debug.DebugScreenEntryStatus;
import net.minecraft.client.gui.components.debug.DebugScreenEntryList;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DebugScreenEntryList.class)
public abstract class DebugHudProfileMixin {
	@Shadow public abstract boolean isCurrentlyEnabled(Identifier id);

	@Inject(method = "toggleStatus", at = @At("RETURN"))
	private void onToggleVisibility(Identifier id, CallbackInfoReturnable<Boolean> cir) {
		if (DebugScreenEntries.ENTITY_HITBOXES.equals(id)) {
			boolean visible = cir.getReturnValueZ();
			if (ClientPlayNetworking.canSend(C2SF3BStatePayload.ID)) {
				ClientPlayNetworking.send(new C2SF3BStatePayload(visible));
			}
		}
	}

	@Inject(method = "setStatus", at = @At("RETURN"))
	private void onSetEntryVisibility(Identifier id, DebugScreenEntryStatus visibility, CallbackInfo ci) {
		if (DebugScreenEntries.ENTITY_HITBOXES.equals(id)) {
			boolean visible = isCurrentlyEnabled(id);
			if (ClientPlayNetworking.canSend(C2SF3BStatePayload.ID)) {
				ClientPlayNetworking.send(new C2SF3BStatePayload(visible));
			}
		}
	}
}
