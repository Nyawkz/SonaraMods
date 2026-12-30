package dev.sonara.skindeeprestricted;

import net.neoforged.fml.loading.FMLPaths;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;

public final class RestrictedPlayers {
    private static final Pattern VALID_NAME = Pattern.compile("[A-Za-z0-9_]{1,16}");
    private static final Path FILE = FMLPaths.CONFIGDIR.get().resolve("skindeeprestricted-players.txt");

    private static volatile Set<String> serverNames = Set.of();
    private static volatile Set<String> clientNames = Set.of();

    private RestrictedPlayers() {}

    public static synchronized void load() {
        try {
            ensureFile();
            Set<String> names = readFile();
            serverNames = Set.copyOf(names);
            clientNames = Set.copyOf(names);
            logLoaded(names.size());
        } catch (IOException exception) {
            System.getLogger(SkinDeepRestricted.MOD_ID).log(
                System.Logger.Level.ERROR, "Could not load restricted player list from " + FILE, exception
            );
            serverNames = Set.of();
            clientNames = Set.of();
        }
    }

    public static synchronized Set<String> reloadServerNames() throws IOException {
        ensureFile();
        Set<String> names = readFile();
        serverNames = Set.copyOf(names);
        return serverNames;
    }

    public static synchronized boolean addServerName(String name) throws IOException {
        String normalized = normalizeAndValidate(name);
        TreeSet<String> updated = new TreeSet<>(serverNames);
        if (!updated.add(normalized)) return false;
        writeFile(updated);
        serverNames = Set.copyOf(updated);
        return true;
    }

    public static synchronized boolean removeServerName(String name) throws IOException {
        String normalized = normalizeAndValidate(name);
        TreeSet<String> updated = new TreeSet<>(serverNames);
        if (!updated.remove(normalized)) return false;
        writeFile(updated);
        serverNames = Set.copyOf(updated);
        return true;
    }

    public static Set<String> getServerNames() {
        return serverNames;
    }

    public static boolean isServerRestricted(String playerName) {
        return playerName != null && serverNames.contains(playerName.toLowerCase(Locale.ROOT));
    }

    public static boolean isClientRestricted(String playerName) {
        return playerName != null && clientNames.contains(playerName.toLowerCase(Locale.ROOT));
    }

    public static void setClientNames(Iterable<String> names) {
        TreeSet<String> normalized = new TreeSet<>();
        for (String name : names) {
            if (name != null && VALID_NAME.matcher(name).matches()) {
                normalized.add(name.toLowerCase(Locale.ROOT));
            }
        }
        clientNames = Set.copyOf(normalized);
    }

    public static String normalizeAndValidate(String name) {
        if (name == null || !VALID_NAME.matcher(name).matches()) {
            throw new IllegalArgumentException("Nickname must contain 1–16 Latin letters, digits or underscores.");
        }
        return name.toLowerCase(Locale.ROOT);
    }

    private static Set<String> readFile() throws IOException {
        TreeSet<String> names = new TreeSet<>();
        for (String line : Files.readAllLines(FILE, StandardCharsets.UTF_8)) {
            String value = line.split("#", 2)[0].trim();
            if (value.isEmpty()) continue;
            try {
                names.add(normalizeAndValidate(value));
            } catch (IllegalArgumentException exception) {
                System.getLogger(SkinDeepRestricted.MOD_ID).log(
                    System.Logger.Level.WARNING, "Ignoring invalid nickname in " + FILE + ": " + value
                );
            }
        }
        return names;
    }

    private static void writeFile(Set<String> names) throws IOException {
        ensureFile();
        ArrayList<String> lines = new ArrayList<>();
        lines.add("# Minecraft nicknames (not UUIDs), one per line.");
        lines.add("# Listed players can see Skin Deep visuals but cannot use Skin Deep controls.");
        lines.add("# Nicknames are case-insensitive. Use /skindeeprestricted reload after manual edits.");
        lines.addAll(names);
        Files.write(FILE, lines, StandardCharsets.UTF_8);
    }

    private static void ensureFile() throws IOException {
        Files.createDirectories(FILE.getParent());
        if (Files.notExists(FILE)) {
            Files.writeString(FILE,
                "# Minecraft nicknames (not UUIDs), one per line.\n" +
                "# Listed players can see Skin Deep visuals but cannot use Skin Deep controls.\n" +
                "# Nicknames are case-insensitive.\n",
                StandardCharsets.UTF_8
            );
        }
    }

    private static void logLoaded(int count) {
        System.getLogger(SkinDeepRestricted.MOD_ID).log(
            System.Logger.Level.INFO, "Loaded " + count + " restricted Minecraft nickname(s)."
        );
    }
}
