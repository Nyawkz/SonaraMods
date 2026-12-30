package dev.sonara.skindeeprestricted.mixin.client;

import dev.sonara.skindeeprestricted.RestrictedPlayers;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.lang.reflect.Field;
import java.util.Collection;

@Mixin(KeyMapping.class)
public abstract class KeyMappingMixin {
    @Inject(method = "method_1434", at = @At("HEAD"), cancellable = true, remap = false)
    private void skindeeprestricted$blockSkinDeepClick(CallbackInfoReturnable<Boolean> cir) {
        if (skindeeprestricted$isRestricted() && skindeeprestricted$isSkinDeepBinding()) cir.setReturnValue(false);
    }

    @Inject(method = "method_1436", at = @At("HEAD"), cancellable = true, remap = false)
    private void skindeeprestricted$blockSkinDeepHold(CallbackInfoReturnable<Boolean> cir) {
        if (skindeeprestricted$isRestricted() && skindeeprestricted$isSkinDeepBinding()) cir.setReturnValue(false);
    }

    @Unique
    private boolean skindeeprestricted$isRestricted() {
        Minecraft minecraft = Minecraft.getInstance();
        return minecraft.player != null
            && RestrictedPlayers.isClientRestricted(minecraft.player.getGameProfile().name());
    }

    @Unique
    private boolean skindeeprestricted$isSkinDeepBinding() {
        try {
            Class<?> bindings = Class.forName("fr.skindeep.client.KeyBindings", false, KeyMappingMixin.class.getClassLoader());
            Field allField = bindings.getField("ALL");
            Object all = allField.get(null);
            return all instanceof Collection<?> collection && collection.contains(this);
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return false;
        }
    }
}
