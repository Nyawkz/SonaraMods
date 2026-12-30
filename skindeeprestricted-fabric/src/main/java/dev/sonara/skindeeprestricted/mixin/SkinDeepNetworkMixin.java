package dev.sonara.skindeeprestricted.mixin;

import dev.sonara.skindeeprestricted.RestrictedPlayers;
import fr.skindeep.network.SkinDeepNetwork;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = SkinDeepNetwork.class, remap = false)
public abstract class SkinDeepNetworkMixin {
    @Inject(
        method = "handle(Lnet/minecraft/server/level/ServerPlayer;Lfr/skindeep/network/ModPayload;)V",
        at = @At("HEAD"),
        cancellable = true,
        remap = true
    )
    private static void skindeeprestricted$denyServerboundControls(
        ServerPlayer player, @Coerce Object payload, CallbackInfo ci
    ) {
        if (RestrictedPlayers.isServerRestricted(player.getGameProfile().name())) ci.cancel();
    }
}
