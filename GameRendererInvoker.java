package com.abdel.prism.mixin;

import net.minecraft.client.render.GameRenderer;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(GameRenderer.class)
public interface GameRendererInvoker {
    @Invoker("setPostProcessor")
    void prism$setPostProcessor(Identifier id);

    @Invoker("clearPostProcessor")
    void prism$clearPostProcessor();

    @Invoker("getPostProcessorId")
    Identifier prism$getPostProcessorId();
}
