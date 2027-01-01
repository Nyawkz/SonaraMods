package dev.sonara.startrack.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.chunk.SectionCompiler;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.pipeline.VertexConsumerWrapper;
import dev.sonara.startrack.StartrackState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(SectionCompiler.class)
public abstract class SectionCompilerMixin {
    @Redirect(
        method = "compile",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/block/BlockRenderDispatcher;renderBatched(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/BlockAndTintGetter;Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;ZLnet/minecraft/util/RandomSource;)V"
        )
    )
    private void startrack$filterBlocks(
        BlockRenderDispatcher renderer,
        BlockState state,
        BlockPos pos,
        BlockAndTintGetter level,
        PoseStack pose,
        VertexConsumer consumer,
        boolean checkSides,
        RandomSource random
    ) {
        if (StartrackState.isXrayActive() && !StartrackState.isXrayWhitelisted(state)) {
            int opacity = StartrackState.xrayOpacity();
            if (opacity <= 0) return;
            VertexConsumer faded = new VertexConsumerWrapper(consumer) {
                @Override
                public VertexConsumer setColor(int red, int green, int blue, int alpha) {
                    return super.setColor(red, green, blue, Math.round(alpha * opacity / 100.0f));
                }
            };
            renderer.renderBatched(state, pos, level, pose, faded, checkSides, random);
            return;
        }
        renderer.renderBatched(state, pos, level, pose, consumer, checkSides, random);
    }
}
