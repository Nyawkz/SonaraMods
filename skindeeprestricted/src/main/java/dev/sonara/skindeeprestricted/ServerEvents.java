package dev.sonara.skindeeprestricted;

import com.mojang.brigadier.arguments.StringArgumentType;
import dev.sonara.skindeeprestricted.network.RestrictedNamesPayload;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.io.IOException;
import java.util.stream.Collectors;

@EventBusSubscriber(modid = SkinDeepRestricted.MOD_ID, bus = EventBusSubscriber.Bus.GAME)
public final class ServerEvents {
    private ServerEvents() {}

    @SubscribeEvent
    public static void registerCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(
            Commands.literal("skindeeprestricted")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("add")
                    .then(Commands.argument("nickname", StringArgumentType.word())
                        .executes(context -> add(context.getSource(), StringArgumentType.getString(context, "nickname")))))
                .then(Commands.literal("remove")
                    .then(Commands.argument("nickname", StringArgumentType.word())
                        .executes(context -> remove(context.getSource(), StringArgumentType.getString(context, "nickname")))))
                .then(Commands.literal("list")
                    .executes(context -> list(context.getSource())))
                .then(Commands.literal("reload")
                    .executes(context -> reload(context.getSource())))
        );
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            sync(player);
        }
    }

    private static int add(net.minecraft.commands.CommandSourceStack source, String nickname) {
        try {
            boolean changed = RestrictedPlayers.addServerName(nickname);
            if (!changed) {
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

    private static int remove(net.minecraft.commands.CommandSourceStack source, String nickname) {
        try {
            boolean changed = RestrictedPlayers.removeServerName(nickname);
            if (!changed) {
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

    private static int list(net.minecraft.commands.CommandSourceStack source) {
        String names = RestrictedPlayers.getServerNames().stream().sorted().collect(Collectors.joining(", "));
        source.sendSuccess(() -> Component.literal(
            names.isEmpty() ? "Restricted players: none." : "Restricted players: " + names
        ), false);
        return RestrictedPlayers.getServerNames().size();
    }

    private static int reload(net.minecraft.commands.CommandSourceStack source) {
        try {
            var names = RestrictedPlayers.reloadServerNames();
            syncAll(source.getServer());
            source.sendSuccess(() -> Component.literal(
                "Reloaded " + names.size() + " restricted nickname(s) and synchronized all online clients."
            ), true);
            return names.size();
        } catch (IOException exception) {
            source.sendFailure(Component.literal("Could not reload the restriction file: " + exception.getMessage()));
            return 0;
        }
    }

    private static void syncAll(net.minecraft.server.MinecraftServer server) {
        RestrictedNamesPayload payload = new RestrictedNamesPayload(
            RestrictedPlayers.getServerNames().stream().sorted().toList()
        );
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            PacketDistributor.sendToPlayer(player, payload);
        }
    }

    private static void sync(ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, new RestrictedNamesPayload(
            RestrictedPlayers.getServerNames().stream().sorted().toList()
        ));
    }
}
