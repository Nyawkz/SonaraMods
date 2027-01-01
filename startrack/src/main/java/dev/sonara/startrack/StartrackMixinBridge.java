package dev.sonara.startrack;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.decoration.ArmorStand;

/** Public, minimal bridge between the mod's main package and isolated Mixin package. */
public final class StartrackMixinBridge {
    private StartrackMixinBridge() {}

    public static boolean isFreecamActive() { return StartrackState.isFreecamActive(); }
    public static ArmorStand freeCamEntity() { return StartrackState.freeCamEntity(); }
    public static void setXrayCurrentState(BlockState state) { StartrackState.setXrayCurrentState(state); }
    public static BlockState currentXrayState() { return StartrackState.currentXrayState(); }
    public static boolean isXrayActive() { return StartrackState.isXrayActive(); }
    public static boolean isXrayWhitelisted(BlockState state) { return StartrackState.isXrayWhitelisted(state); }
    public static int xrayOpacity() { return StartrackState.xrayOpacity(); }
}