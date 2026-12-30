package dev.sonara.skindeeprestricted.mixin.client;

import dev.sonara.skindeeprestricted.RestrictedPlayers;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Inject(method = "method_1507", at = @At("HEAD"), cancellable = true, remap = false)
    private void skindeeprestricted$denySkinDeepScreens(Screen screen, CallbackInfo ci) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null
            && RestrictedPlayers.isClientRestricted(minecraft.player.getGameProfile().name())
            && screen != null
            && screen.getClass().getName().startsWith("fr.skindeep.client.gui.")) {
            ci.cancel();
        }
    }
}
