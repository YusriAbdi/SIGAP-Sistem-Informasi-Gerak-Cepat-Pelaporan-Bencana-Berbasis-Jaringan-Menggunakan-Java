package manager;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.*;
import java.util.*;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Akun lokal: format lama dimigrasikan ke PBKDF2 saat server dimulai. */
public final class AdminManager {
    private final Path file = Paths.get("data", "admin.txt");
    private static final int ITERATIONS = 210000;
    private static final String PREFIX = "pbkdf2$";
    private static final SecureRandom RANDOM = new SecureRandom();

    public AdminManager() {
        try {
            Files.createDirectories(file.getParent());
            if (Files.notExists(file)) Files.writeString(file, "admin|" + hash("admin123") + System.lineSeparator(), StandardCharsets.UTF_8, StandardOpenOption.CREATE_NEW);
            List<String> rows = Files.readAllLines(file, StandardCharsets.UTF_8);
            List<String> updated = new ArrayList<>();
            for (String row : rows) {
                String[] parts = row.split("\\|", 2);
                if (parts.length == 2 && !parts[1].startsWith(PREFIX)) updated.add(parts[0] + "|" + hash(parts[1]));
                else updated.add(row);
            }
            if (!rows.equals(updated)) {
                Path temp = Files.createTempFile(file.getParent(), "admin-", ".tmp");
                try {
                    Files.write(temp, updated, StandardCharsets.UTF_8);
                    try { Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE); }
                    catch (AtomicMoveNotSupportedException e) { Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING); }
                } finally { Files.deleteIfExists(temp); }
            }
        } catch (IOException | GeneralSecurityException e) {
            throw new IllegalStateException("Tidak dapat menyiapkan akun petugas", e);
        }
    }

    private static byte[] derive(String password, byte[] salt) throws GeneralSecurityException {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, ITERATIONS, 256);
        try { return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded(); }
        finally { spec.clearPassword(); }
    }

    private static String hash(String password) throws GeneralSecurityException {
        byte[] salt = new byte[16]; RANDOM.nextBytes(salt);
        Base64.Encoder encoder = Base64.getEncoder();
        return PREFIX + encoder.encodeToString(salt) + "$" + encoder.encodeToString(derive(password, salt));
    }

    private static boolean matches(String password, String stored) throws GeneralSecurityException {
        String[] parts = stored.split("\\$", -1);
        if (parts.length != 3 || !parts[0].equals("pbkdf2")) return false;
        Base64.Decoder decoder = Base64.getDecoder();
        return MessageDigest.isEqual(decoder.decode(parts[2]), derive(password, decoder.decode(parts[1])));
    }

    public boolean valid(String username, String password) {
        try {
            for (String row : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                String[] parts = row.split("\\|", 2);
                if (parts.length == 2 && parts[0].equals(username) && matches(password, parts[1])) return true;
            }
        } catch (IOException | GeneralSecurityException | IllegalArgumentException e) {
            System.err.println("Gagal memverifikasi akun petugas.");
        }
        return false;
    }
}
