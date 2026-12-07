package com.insti.alertamuslo;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;

public class AlertaMusloMod implements ClientModInitializer {
	/** Por debajo de este hambre (en puntos, 18 = 9 muslos) la vida deja de regenerarse sola. */
	public static final int HAMBRE_MINIMA_REGENERAR = 18;

	@Override
	public void onInitializeClient() {
	}

	/** Vida incompleta (aunque sea medio corazon) y hambre < 18. No en creativo ni espectador. */
	public static boolean debeAvisar(MinecraftClient mc) {
		ClientPlayerEntity p = mc.player;
		if (p == null || !p.isAlive() || p.isCreative() || p.isSpectator()) return false;
		return p.getHealth() < p.getMaxHealth()
				&& p.getHungerManager().getFoodLevel() < HAMBRE_MINIMA_REGENERAR;
	}

	/** Comida = item con el componente FOOD, que da hambre (nutricion > 0) y sin efectos daninos. Sin lista fija. */
	public static boolean esComida(ItemStack s) {
		if (s.isEmpty()) return false;
		FoodComponent f = s.get(DataComponentTypes.FOOD);
		if (f == null || f.nutrition() <= 0) return false;
		for (FoodComponent.StatusEffectEntry e : f.effects()) {
			if (e.effect().getEffectType().value().getCategory() == StatusEffectCategory.HARMFUL) return false;
		}
		return true;
	}

	public static boolean hayComidaEnBarra(ClientPlayerEntity p) {
		for (int i = 0; i < 9; i++) {
			if (esComida(p.getInventory().getStack(i))) return true;
		}
		return false;
	}

	/** Pulso suave 0..1, ciclo de ~1,4 s. */
	public static float pulso() {
		double t = (System.currentTimeMillis() % 1400) / 1400.0;
		return (float) (0.5 - 0.5 * Math.cos(t * Math.PI * 2));
	}

	/** Fuerza maxima del tinte rojo de los muslos (0 a 1). */
	public static final float MUSLOS_ALFA_MAX = 0.45f;
	/** Duracion de un ciclo completo del parpadeo de los muslos, en ms. */
	public static final long MUSLOS_CICLO_MS = 1000L;

	/** Onda suave 0..1 con el reloj real: 0 = muslos normales, 1 = tinte maximo. */
	public static float muslosOnda() {
		double t = (System.currentTimeMillis() % MUSLOS_CICLO_MS) / (double) MUSLOS_CICLO_MS;
		return (float) (0.5 - 0.5 * Math.cos(t * Math.PI * 2));
	}

	private static int rojo(float alfa) {
		return (Math.round(alfa * 255) << 24) | 0xFF2020;
	}

	/** Borde rojo suave en los slots con comida; marco de seleccion mas marcado si la comida esta seleccionada. */
	public static void dibujarBarra(DrawContext ctx, MinecraftClient mc) {
		if (!debeAvisar(mc)) return;
		ClientPlayerEntity p = mc.player;
		int w = ctx.getScaledWindowWidth();
		int h = ctx.getScaledWindowHeight();
		float pulso = pulso();
		int sel = p.getInventory().selectedSlot;
		for (int i = 0; i < 9; i++) {
			if (!esComida(p.getInventory().getStack(i))) continue;
			if (i == sel) {
				int c = rojo(0.45f + 0.5f * pulso);
				int x = w / 2 - 92 + sel * 20;
				ctx.drawBorder(x, h - 23, 24, 24, c);
				ctx.drawBorder(x + 1, h - 22, 22, 22, c);
			} else {
				ctx.drawBorder(w / 2 - 90 + i * 20, h - 21, 20, 20, rojo(0.20f + 0.40f * pulso));
			}
		}
	}

	/** Siempre que se cumpla la condicion (con o sin comida en la barra): vuelve a pintar los muslos con un tinte rojo que late suave. */
	public static void dibujarMuslos(DrawContext ctx, MinecraftClient mc, int top, int right) {
		if (!debeAvisar(mc)) return;
		int hambre = mc.player.getHungerManager().getFoodLevel();
		// Parpadeo suave: el tinte sube de 0 a MUSLOS_ALFA_MAX y baja a 0 (onda suave, ciclo de 1 s). Pasa por "normal" en cada ciclo, nunca queda fijo.
		float alfa = MUSLOS_ALFA_MAX * muslosOnda();
		if (alfa < 0.01f) return;
		// Vanilla termina renderFood con disableBlend(); nuestro codigo corre despues, asi que sin blend
		// el alfa se ignoraba y el tinte salia opaco. Hay que activar el blend a mano.
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		ctx.setShaderColor(1f, 0.12f, 0.12f, alfa);
		for (int i = 0; i < 10; i++) {
			int x = right - i * 8 - 9;
			int punto = i * 2 + 1;
			if (punto < hambre) {
				ctx.drawGuiTexture(Identifier.ofVanilla("hud/food_full"), x, top, 9, 9);
			} else if (punto == hambre) {
				ctx.drawGuiTexture(Identifier.ofVanilla("hud/food_half"), x, top, 9, 9);
			}
		}
		ctx.setShaderColor(1f, 1f, 1f, 1f);
		RenderSystem.disableBlend(); // mismo estado en que vanilla deja el HUD
	}
}
