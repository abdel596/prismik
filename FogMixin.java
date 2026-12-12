package com.abdel.prism.mixin;

import com.abdel.prism.config.Config;
import com.abdel.prism.render.Colors;
import com.abdel.prism.render.Sky;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BackgroundRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Fog;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BackgroundRenderer.class)
public class FogMixin {
    @Inject(method = "applyFog", at = @At("RETURN"), cancellable = true)
    private static void prism$fog(Camera camera, BackgroundRenderer.FogType fogType, Vector4f color, float viewDistance,
                                  boolean thickenFog, float tickDelta, CallbackInfoReturnable<Fog> cir) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!Config.FOG.enabled) {
            prism$blend(client, fogType, tickDelta, cir);
            return;
        }
        // в воде и лаве оставляем игровой туман, чтобы настройка не давала лишнего обзора
        if (client.player == null || client.player.isSubmergedInWater() || client.player.isInLava()) return;
        int[] presets = {Colors.theme(0), 0xE8EEF5, 0x050508, 0xFF9AC8, 0x2A55C8, 0x6A0612};
        int rgb = presets[Config.FOG.idx(0)];
        float start = Config.FOG.get(1);
        float end = Math.max(start + 4, Config.FOG.get(2));
        cir.setReturnValue(new Fog(start, end, cir.getReturnValue().shape(),
                ((rgb >> 16) & 255) / 255f, ((rgb >> 8) & 255) / 255f, (rgb & 255) / 255f, Config.FOG.get(3)));
    }

    /** Туман у горизонта берёт цвет купола неба, иначе на стыке видна полоса. */
    private static void prism$blend(MinecraftClient client, BackgroundRenderer.FogType fogType, float tickDelta,
                                    CallbackInfoReturnable<Fog> cir) {
        if (fogType != BackgroundRenderer.FogType.FOG_TERRAIN || client.player == null || client.world == null
                || client.player.isSubmergedInWater() || client.player.isInLava()) return;
        float amount = Sky.domeAmount(client, tickDelta);
        if (amount < 0.01f) return;
        int rgb = Sky.domeHorizon();
        Fog fog = cir.getReturnValue();
        cir.setReturnValue(new Fog(fog.start(), fog.end(), fog.shape(),
                fog.red() + (((rgb >> 16) & 255) / 255f - fog.red()) * amount,
                fog.green() + (((rgb >> 8) & 255) / 255f - fog.green()) * amount,
                fog.blue() + ((rgb & 255) / 255f - fog.blue()) * amount, fog.alpha()));
    }
}
