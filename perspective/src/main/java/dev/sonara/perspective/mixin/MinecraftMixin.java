package dev.sonara.perspective.mixin;
import dev.sonara.perspective.PerspectiveController;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Inject(method="handleKeybinds",at=@At("HEAD"))
    private void perspective$cycle(CallbackInfo ci){
        Minecraft mc=Minecraft.getInstance();
        while(mc.options.keyTogglePerspective.consumeClick())PerspectiveController.next();
    }
}
