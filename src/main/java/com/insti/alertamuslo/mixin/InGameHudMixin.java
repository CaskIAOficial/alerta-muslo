package com.insti.alertamuslo.mixin;

import com.insti.alertamuslo.AlertaMusloMod;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public class InGameHudMixin {
	@Inject(method = "renderHotbar", at = @At("TAIL"))
	private void alertaBarra(DrawContext ctx, RenderTickCounter tickCounter, CallbackInfo ci) {
		AlertaMusloMod.dibujarBarra(ctx, MinecraftClient.getInstance());
	}

	@Inject(method = "renderFood", at = @At("TAIL"))
	private void alertaMuslos(DrawContext ctx, PlayerEntity player, int top, int right, CallbackInfo ci) {
		AlertaMusloMod.dibujarMuslos(ctx, MinecraftClient.getInstance(), top, right);
	}
}
