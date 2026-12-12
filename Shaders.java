package com.abdel.prism.render;

import com.abdel.prism.config.Config;
import com.abdel.prism.mixin.GameRendererInvoker;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Identifier;

/** Включает выбранный пост-шейдер. Чужие эффекты игры (крипер, паук) не трогает. */
public final class Shaders {
    private static final String NAMESPACE = "prismvisuals";
    private static Config.Module active;

    public static void tick(MinecraftClient client) {
        // новый включённый шейдер вытесняет предыдущий
        Config.Module chosen = null;
        for (Config.Module m : Config.SHADERS) {
            if (m.enabled && (chosen == null || m != active)) chosen = m;
        }
        for (Config.Module m : Config.SHADERS) if (m != chosen) m.enabled = false;
        active = chosen;

        if (client.world == null) return;
        GameRendererInvoker renderer = (GameRendererInvoker) client.gameRenderer;
        Identifier current = renderer.prism$getPostProcessorId();
        if (chosen == null) {
            if (current != null && current.getNamespace().equals(NAMESPACE)) renderer.prism$clearPostProcessor();
            return;
        }
        Identifier wanted = Identifier.of(NAMESPACE, chosen.id.substring(3));
        if (!wanted.equals(current)) renderer.prism$setPostProcessor(wanted);
    }
}
