package dev.customcrosshair.mixin;

import dev.customcrosshair.Config;
import dev.customcrosshair.Crosshair;
import dev.customcrosshair.CrosshairMod;
import dev.customcrosshair.Renderer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.function.Function;

@Mixin(InGameHud.class)
public class InGameHudMixin {
    @Unique
    private float customcrosshair$spread;
    @Unique
    private long customcrosshair$last;

    // Podmieniamy tylko sam obrazek celownika, wskaznik ataku zostaje.
    @Redirect(method = "renderCrosshair", at = @At(value = "INVOKE", ordinal = 0,
            target = "Lnet/minecraft/client/gui/DrawContext;drawGuiTexture(Ljava/util/function/Function;Lnet/minecraft/util/Identifier;IIII)V"))
    private void customcrosshair$draw(DrawContext ctx, Function<Identifier, RenderLayer> layers,
                                      Identifier sprite, int x, int y, int width, int height) {
        Config config = CrosshairMod.config;
        if (!config.enabled) {
            ctx.drawGuiTexture(layers, sprite, x, y, width, height);
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        Crosshair ch = config.current();
        int color = Renderer.color(ch);
        if (ch.targetColor && client.targetedEntity instanceof LivingEntity) {
            color = (ch.a << 24) | (ch.targetR << 16) | (ch.targetG << 8) | ch.targetB;
        }

        boolean moving = client.player != null
                && (client.player.getVelocity().horizontalLengthSquared() > 0.001 || !client.player.isOnGround());
        float wanted = ch.dynamic && moving ? ch.dynamicStrength : 0;
        long now = System.currentTimeMillis();
        float step = Math.min(1f, (now - customcrosshair$last) / 80f);
        customcrosshair$last = now;
        customcrosshair$spread += (wanted - customcrosshair$spread) * step;

        Renderer.draw(ctx, ch, client.getWindow().getFramebufferWidth() / 2,
                client.getWindow().getFramebufferHeight() / 2, color,
                ch.dynamic ? Math.round(customcrosshair$spread) : 0);
    }
}
