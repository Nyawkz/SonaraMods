package dev.sonara.skindeeprestricted.mixin;

import dev.sonara.skindeeprestricted.RestrictedPlayers;
import com.mojang.brigadier.ParseResults;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Arrays;
import java.util.Locale;

@Mixin(Commands.class)
public abstract class CommandsMixin {
    @Inject(method = "method_9249", at = @At("HEAD"), cancellable = true, remap = false)
    private void skindeeprestricted$denySkinDeepCommands(
        ParseResults<CommandSourceStack> parseResults, String command,
        CallbackInfoReturnable<Integer> cir
    ) {
        if (parseResults == null || command == null) return;
        if (parseResults.getContext().getSource().getEntity() instanceof ServerPlayer player
            && RestrictedPlayers.isServerRestricted(player.getGameProfile().name())
            && containsSkinDeepRoot(command)) {
            player.sendSystemMessage(Component.literal("Skin Deep controls are disabled for this player."));
            cir.setReturnValue(0);
        }
    }

    private static boolean containsSkinDeepRoot(String command) {
        return Arrays.stream(command.toLowerCase(Locale.ROOT).split("[\\s/]+"))
            .anyMatch("skindeep"::equals);
    }
}
