package dev.sonara.skindeeprestricted;

import net.neoforged.fml.loading.FMLPaths;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public final class RestrictedPlayers {
    private static volatile Set<UUID> restricted = Set.of();
    private RestrictedPlayers() {}

    public static void load() {
        Path file = FMLPaths.CONFIGDIR.get().resolve("skindeeprestricted-players.txt");
        try {
            Files.createDirectories(file.getParent());
            if (Files.notExists(file)) {
                Files.writeString(file,
                    "# One Minecraft player UUID per line. Listed players can see Skin Deep visuals,\n" +
                    "# but cannot use Skin Deep controls. Lines beginning with # are comments.\n" +
                    "# Example: 01234567-89ab-cdef-0123-456789abcdef\n",
                    StandardCharsets.UTF_8);
            }
            Set<UUID> parsed = new HashSet<>();
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                String value = line.split("#", 2)[0].trim();
                if (value.isEmpty()) continue;
                try { parsed.add(UUID.fromString(value)); }
                catch (IllegalArgumentException exception) {
                    System.getLogger(SkinDeepRestricted.MOD_ID).log(System.Logger.Level.WARNING,
                        "Ignoring invalid UUID in " + file + ": " + value);
                }
            }
            restricted = Set.copyOf(parsed);
            System.getLogger(SkinDeepRestricted.MOD_ID).log(System.Logger.Level.INFO,
                "Loaded " + restricted.size() + " restricted Skin Deep player UUID(s).");
        } catch (IOException exception) {
            System.getLogger(SkinDeepRestricted.MOD_ID).log(System.Logger.Level.ERROR,
                "Could not load restricted player list from " + file, exception);
            restricted = Set.of();
        }
    }

    public static boolean isRestricted(UUID uuid) {
        return uuid != null && restricted.contains(uuid);
    }
}
