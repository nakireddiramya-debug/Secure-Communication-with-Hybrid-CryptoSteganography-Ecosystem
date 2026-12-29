package securesteganographybackend.util;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;

public class AESUtil {

    // Convert user's password into a 16-byte AES key
    private static SecretKeySpec getKey(String password) throws Exception {

        MessageDigest sha = MessageDigest.getInstance("SHA-256");

        byte[] key = sha.digest(
                password.getBytes(StandardCharsets.UTF_8)
        );

        // AES-128 key = first 16 bytes
        byte[] aesKey = new byte[16];

        System.arraycopy(key, 0, aesKey, 0, 16);

        return new SecretKeySpec(aesKey, "AES");
    }

    // Encrypt using password
    public static String encrypt(String message, String password)
            throws Exception {

        SecretKeySpec key = getKey(password);

        Cipher cipher = Cipher.getInstance("AES");

        cipher.init(Cipher.ENCRYPT_MODE, key);

        byte[] encrypted = cipher.doFinal(
                message.getBytes(StandardCharsets.UTF_8)
        );

        return Base64.getEncoder().encodeToString(encrypted);
    }

    // Decrypt using password
    public static String decrypt(
            String encryptedMessage,
            String password)
            throws Exception {

        SecretKeySpec key = getKey(password);

        Cipher cipher = Cipher.getInstance("AES");

        cipher.init(Cipher.DECRYPT_MODE, key);

        byte[] decoded =
                Base64.getDecoder().decode(encryptedMessage);

        byte[] decrypted = cipher.doFinal(decoded);

        return new String(
                decrypted,
                StandardCharsets.UTF_8
        );
    }
}