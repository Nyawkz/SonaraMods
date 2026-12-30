package dev.sonara.skindeeprestricted;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import dev.sonara.skindeeprestricted.network.RestrictedNamesPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.server.level.ServerPlayer;

import java.io.IOException;
import java.util.stream.Collectors;

public final class ServerEvents {
    private ServerEvents() {}

    public static void registerCommands(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("skindeeprestricted")
            .requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
            .then(Commands.literal("add")
                .then(Commands.argument("nickname", StringArgumentType.word())
                    .executes(context -> add(context.getSource(),
                        StringArgumentType.getString(context, "nickname")))))
            .then(Commands.literal("remove")
                .then(Commands.argument("nickname", StringArgumentType.word())
                    .executes(context -> remove(context.getSource(),
                        StringArgumentType.getString(context, "nickname")))))
            .then(Commands.literal("list").executes(context -> list(context.getSource())))
            .then(Commands.literal("reload").executes(context -> reload(context.getSource()))));
    }

    private static int add(CommandSourceStack source, String nickname) {
        try {
            if (!RestrictedPlayers.addServerName(nickname)) {
                source.sendFailure(Component.literal(nickname + " is already restricted."));
                return 0;
            }
            syncAll(source.getServer());
            source.sendSuccess(() -> Component.literal("Skin Deep controls disabled for " + nickname + "."), true);
            return 1;
        } catch (IllegalArgumentException exception) {
            source.sendFailure(Component.literal(exception.getMessage()));
            return 0;
        } catch (IOException exception) {
            source.sendFailure(Component.literal("Could not save the restriction file: " + exception.getMessage()));
            return 0;
        }
    }

    private static int remove(CommandSourceStack source, String nickname) {
        try {
            if (!RestrictedPlayers.removeServerName(nickname)) {
                source.sendFailure(Component.literal(nickname + " is not in the restricted list."));
                return 0;
            }
            syncAll(source.getServer());
            source.sendSuccess(() -> Component.literal("Skin Deep controls restored for " + nickname + "."), true);
            return 1;
        } catch (IllegalArgumentException exception) {
            source.sendFailure(Component.literal(exception.getMessage()));
            return 0;
        } catch (IOException exception) {
            source.sendFailure(Component.literal("Could not save the restriction file: " + exception.getMessage()));
            return 0;
        }
    }

    private static int list(CommandSourceStack source) {
        String names = RestrictedPlayers.getServerNames().stream().sorted().collect(Collectors.joining(", "));
        source.sendSuccess(() -> Component.literal(
            names.isEmpty() ? "Restricted players: none." : "Restricted players: " + names), false);
        return RestrictedPlayers.getServerNames().size();
    }

    private static int reload(CommandSourceStack source) {
        try {
            var names = RestrictedPlayers.reloadServerNames();
            syncAll(source.getServer());
            source.sendSuccess(() -> Component.literal(
                "Reloaded " + names.size() + " restricted nickname(s) and synchronized all online clients."), true);
            return names.size();
        } catch (IOException exception) {
            source.sendFailure(Component.literal("Could not reload the restriction file: " + exception.getMessage()));
            return 0;
        }
    }

    public static void syncAll(MinecraftServer server) {
        RestrictedNamesPayload payload = new RestrictedNamesPayload(
            RestrictedPlayers.getServerNames().stream().sorted().toList());
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            ServerPlayNetworking.send(player, payload);
        }
    }

    public static void sync(ServerPlayer player) {
        ServerPlayNetworking.send(player, new RestrictedNamesPayload(
            RestrictedPlayers.getServerNames().stream().sorted().toList()));
    }
}
