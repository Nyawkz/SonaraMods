package dev.sonara.startrack.mixin;

import com.mojang.blaze3d.vertex.BufferBuilder;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SectionBufferBuilderPack;
import net.minecraft.client.renderer.chunk.SectionCompiler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
import java.util.Map;

@Mixin(SectionCompiler.class)
public interface SectionCompilerAccessor {
    @Invoker("getOrBeginLayer")
    BufferBuilder startrack$invokeGetOrBeginLayer(Map<RenderType, BufferBuilder> builders, SectionBufferBuilderPack pack, RenderType type);
}