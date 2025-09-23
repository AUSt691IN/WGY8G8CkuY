// 代码生成时间: 2025-09-23 20:04:29
import io.javalin.Javalin;
import io.javalin.http.Context;
import java.security.SecureRandom;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

public class PasswordEncryptionDecryptionTool {

    /*
     * Encrypts a password using a symmetric key algorithm.
     *
     * @param password The password to encrypt.
     * @return The encrypted password.
     */
    public static String encryptPassword(String password) {
        try {
            // Generate a 128 bit AES key
            KeyGenerator keyGenerator = KeyGenerator.getInstance("AES");
            keyGenerator.init(128, new SecureRandom());
            SecretKey secretKey = keyGenerator.generateKey();

            // Convert the secret key to bytes
            byte[] keyBytes = secretKey.getEncoded();

            // Initialize the cipher for AES encryption
            Cipher cipher = Cipher.getInstance("AES");
            cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(keyBytes, "AES"));

            // Encrypt the password
            byte[] encryptedBytes = cipher.doFinal(password.getBytes());
            return Base64.getEncoder().encodeToString(encryptedBytes);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /*
     * Decrypts a password using a symmetric key algorithm.
     *
     * @param encryptedPassword The encrypted password to decrypt.
     * @return The decrypted password.
     */
    public static String decryptPassword(String encryptedPassword) {
        try {
            // Convert the encrypted password from base64 to bytes
            byte[] encryptedBytes = Base64.getDecoder().decode(encryptedPassword);

            // Generate the same key that was used for encryption
            KeyGenerator keyGenerator = KeyGenerator.getInstance("AES");
            keyGenerator.init(128, new SecureRandom());
            SecretKey secretKey = keyGenerator.generateKey();
            byte[] keyBytes = secretKey.getEncoded();

            // Initialize the cipher for AES decryption
            Cipher cipher = Cipher.getInstance("AES");
            cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(keyBytes, "AES"));

            // Decrypt the password
            byte[] decryptedBytes = cipher.doFinal(encryptedBytes);
            return new String(decryptedBytes);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /*
     * Starts the Javalin server and sets up endpoints for encryption and decryption.
     *
     * @param args Command line arguments.
     */
    public static void main(String[] args) {
        Javalin app = Javalin.start(7000);

        // Endpoint for encrypting a password
        app.post("/encrypt", ctx -> {
            try {
                String password = ctx.bodyAsClass(String.class);
                String encryptedPassword = encryptPassword(password);
                ctx.result(encryptedPassword);
            } catch (Exception e) {
                ctx.status(500);
                ctx.result("Error encrypting password: " + e.getMessage());
            }
        });

        // Endpoint for decrypting a password
        app.post("/decrypt", ctx -> {
            try {
                String encryptedPassword = ctx.bodyAsClass(String.class);
                String decryptedPassword = decryptPassword(encryptedPassword);
                ctx.result(decryptedPassword);
            } catch (Exception e) {
                ctx.status(500);
                ctx.result("Error decrypting password: " + e.getMessage());
            }
        });
    }
}
