package dev.sonara.startrack.mixin;

import dev.sonara.startrack.StartrackMixinBridge;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {
    @Redirect(method = "turnPlayer", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/player/LocalPlayer;turn(DD)V"))
    private void startrack$turnFreeCamera(LocalPlayer player, double yaw, double pitch) {
        if (StartrackMixinBridge.isFreecamActive() && StartrackMixinBridge.freeCamEntity() != null) {
            StartrackMixinBridge.freeCamEntity().turn(yaw, pitch);
        } else {
            player.turn(yaw, pitch);
        }
    }
}