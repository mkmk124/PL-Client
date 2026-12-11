package pi.terrainrestore;

import com.sun.jna.Platform;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;
import java.security.*;
import java.util.HexFormat;
import net.fabricmc.loader.api.FabricLoader;

/** Install the bundled release into each game directory on first use. */
final class DiscordRuntime {
    private static final String SDK = "0688b44b738148cb0df9beca00a64f2b8b351f87a7af39035bc378008df34f0d";
    private static final String KRISP = "edcac3de31ba90c7569b7a1c1395f1ac7895f0739d58ab041032a9b24419c351";

    static Path prepare() throws IOException, NoSuchAlgorithmException {
        if (!Platform.isWindows() || !Platform.is64Bit() || !Platform.isIntel())
            throw new IOException("Unsupported Discord runtime architecture");
        Path dir = FabricLoader.getInstance().getGameDir().resolve(".pl-native/discord")
            .resolve(SDK.substring(0,16) + "-" + KRISP.substring(0,16)).toAbsolutePath();
        Files.createDirectories(dir);
        install(dir, "discord_krisp.dll", KRISP);
        return install(dir, "discord_partner_sdk.dll", SDK);
    }

    private static boolean matches(Path file, String hash) throws IOException, NoSuchAlgorithmException {
        if (!Files.isRegularFile(file)) return false;
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        try (InputStream stream = new DigestInputStream(Files.newInputStream(file), digest)) {
            stream.transferTo(java.io.OutputStream.nullOutputStream());
        }
        return HexFormat.of().formatHex(digest.digest()).equals(hash);
    }

    private static Path install(Path dir, String name, String hash) throws IOException, NoSuchAlgorithmException {
        Path dest = dir.resolve(name);
        if (matches(dest, hash)) return dest;
        Path temp = Files.createTempFile(dir, name, ".tmp");
        try (InputStream input = DiscordRuntime.class.getResourceAsStream("/pl-native/discord/win-x86_64/" + name)) {
            if (input == null) throw new IOException("Missing bundled Discord runtime");
            Files.copy(input, temp, StandardCopyOption.REPLACE_EXISTING);
            if (!matches(temp, hash)) throw new IOException("Discord runtime checksum mismatch");
            try {
                Files.move(temp, dest, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException race) {
                if (!matches(dest, hash)) {
                    if (!(race instanceof AtomicMoveNotSupportedException)) throw race;
                    Files.move(temp, dest, StandardCopyOption.REPLACE_EXISTING);
                }
            }
        } finally { Files.deleteIfExists(temp); }
        return dest;
    }
}
