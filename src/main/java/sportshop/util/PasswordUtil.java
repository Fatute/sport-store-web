package sportshop.util;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.HexFormat;

public final class PasswordUtil {
    private static final HexFormat HEX = HexFormat.of();
    private static final int ITERATIONS = 600_000;
    private static final String PREFIX = "pbkdf2-sha256:" + ITERATIONS + ":";

    private PasswordUtil() {}

    public static String hashPassword(String password) {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        return PREFIX + HEX.formatHex(salt) + ":" + HEX.formatHex(derive(password, salt));
    }

    public static boolean verifyPassword(String password, String stored) {
        if (password == null || stored == null) return false;
        try {
            // Giữ khả năng đăng nhập cho tài khoản SHA-256 cũ.
            if (stored.matches("[0-9a-fA-F]{64}")) {
                byte[] old = MessageDigest.getInstance("SHA-256").digest(password.getBytes(StandardCharsets.UTF_8));
                return MessageDigest.isEqual(old, HEX.parseHex(stored));
            }
            if (!stored.startsWith(PREFIX)) return false;
            String[] parts = stored.substring(PREFIX.length()).split(":", -1);
            if (parts.length != 2 || parts[0].length() != 32 || parts[1].length() != 64) return false;
            return MessageDigest.isEqual(derive(password, HEX.parseHex(parts[0])), HEX.parseHex(parts[1]));
        } catch (IllegalArgumentException e) {
            return false;
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }

    private static byte[] derive(String password, byte[] salt) {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, ITERATIONS, 256);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        } finally {
            spec.clearPassword();
        }
    }
}
