package dev.sonara.startrack.mixin;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.sonara.startrack.StartrackMixinBridge;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SectionBufferBuilderPack;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.chunk.SectionCompiler;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.pipeline.VertexConsumerWrapper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Map;

@Mixin(SectionCompiler.class)
public abstract class SectionCompilerMixin {
    @Redirect(method = "compile", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/renderer/block/BlockRenderDispatcher;getBlockModel(Lnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/client/resources/model/BakedModel;"), require = 0)
    private BakedModel startrack$captureBlockState(BlockRenderDispatcher dispatcher, BlockState state) {
        StartrackMixinBridge.setXrayCurrentState(state);
        return dispatcher.getBlockModel(state);
    }

    @Redirect(method = "compile", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/renderer/chunk/SectionCompiler;getOrBeginLayer(Ljava/util/Map;Lnet/minecraft/client/renderer/SectionBufferBuilderPack;Lnet/minecraft/client/renderer/RenderType;)Lcom/mojang/blaze3d/vertex/BufferBuilder;"), require = 0)
    private BufferBuilder startrack$useTranslucentLayer(SectionCompiler compiler, Map<RenderType, BufferBuilder> builders,
            SectionBufferBuilderPack pack, RenderType type) {
        BlockState state = StartrackMixinBridge.currentXrayState();
        if (StartrackMixinBridge.isXrayActive() && state != null && !StartrackMixinBridge.isXrayWhitelisted(state)
                && StartrackMixinBridge.xrayOpacity() > 0) {
            type = RenderType.translucent();
        }
        return ((SectionCompilerAccessor) (Object) compiler).startrack$invokeGetOrBeginLayer(builders, pack, type);
    }

    @Redirect(method = "compile", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/renderer/block/BlockRenderDispatcher;renderBatched(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/BlockAndTintGetter;Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;ZLnet/minecraft/util/RandomSource;)V"), require = 0)
    private void startrack$filterBlocks(BlockRenderDispatcher renderer, BlockState state, BlockPos pos,
            BlockAndTintGetter level, PoseStack pose, VertexConsumer consumer, boolean checkSides, RandomSource random) {
        if (StartrackMixinBridge.isXrayActive() && !StartrackMixinBridge.isXrayWhitelisted(state)) {
            int opacity = StartrackMixinBridge.xrayOpacity();
            if (opacity <= 0) return;
            VertexConsumer faded = new VertexConsumerWrapper(consumer) {
                @Override public VertexConsumer setColor(int red, int green, int blue, int alpha) {
                    return super.setColor(red, green, blue, Math.round(alpha * opacity / 100.0f));
                }
            };
            renderer.renderBatched(state, pos, level, pose, faded, checkSides, random);
            return;
        }
        renderer.renderBatched(state, pos, level, pose, consumer, checkSides, random);
    }
}