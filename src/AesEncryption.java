import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.KeyGenerator;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public class AesEncryption {

    private static final String ALGORITHM = "AES/GCM/NoPadding";
    private static final int GCM_IV_LENGTH = 12;    // 12 bytes
    private static final int GCM_TAG_LENGTH = 128;  // 128-bit

    // Generate secret key with size n (128, 192, or 256 bits)
    public static SecretKey generateKey(int n) throws NoSuchAlgorithmException {
        KeyGenerator keyGenerator = KeyGenerator.getInstance("AES");
        keyGenerator.init(n);
        SecretKey key = keyGenerator.generateKey();
        return key;
    }

    // Generate IV suitable for AES/GCM
    public static GCMParameterSpec generateIv() {
        byte[] iv = new byte[GCM_IV_LENGTH];
        new SecureRandom().nextBytes(iv);
        return new GCMParameterSpec(GCM_TAG_LENGTH, iv);
    }

    // Encrypt file and return the key
    public static String encrypt(File fileToEncrypt) {
        try {
            // Generate random 256-bit AES key
            SecretKey secretKey = generateKey(256);
            
            // Generate random IV for GCM mode
            GCMParameterSpec gcmParameterSpec = generateIv();

            // Initialize cipher in encrypt mode
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, gcmParameterSpec);

            // Read file content
            byte[] fileContent = Files.readAllBytes(fileToEncrypt.toPath());

            // Encrypt the file content
            byte[] cipherText = cipher.doFinal(fileContent);

            // Combine IV + encrypted content for storage
            String ivBase64 = Base64.getEncoder().encodeToString(gcmParameterSpec.getIV());
            String cipherTextBase64 = Base64.getEncoder().encodeToString(cipherText);
            String combined = ivBase64 + ":" + cipherTextBase64;

            // Write to ciphertext.txt
            Files.write(new File("ciphertext.txt").toPath(), 
                combined.getBytes(StandardCharsets.UTF_8));

            // Return the key as Base64 string
            return Base64.getEncoder().encodeToString(secretKey.getEncoded());

        } catch (NoSuchAlgorithmException e) {
            System.out.println("Error: AES algorithm not available.");
        } catch (InvalidKeyException e) {
            System.out.println("Error: Invalid encryption key.");
        } catch (NoSuchPaddingException e) {
            System.out.println("Error: Padding scheme not available.");
        } catch (InvalidAlgorithmParameterException e) {
            System.out.println("Error: Invalid algorithm parameters.");
        } catch (BadPaddingException e) {
            System.out.println("Error: Bad padding during encryption.");
        } catch (IllegalBlockSizeException e) {
            System.out.println("Error: Illegal block size.");
        } catch (IOException e) {
            System.out.println("Error: Could not read/write file: " + e.getMessage());
        }
        return null;
    }

    // Decrypt file using provided key
    public static String decrypt(File fileToDecrypt, String keyFromUser) {
        try {
            // Validate key input
            if (keyFromUser == null || keyFromUser.isEmpty()) {
                System.out.println("Error: Key cannot be null or empty.");
                return null;
            }

            // Decode the Base64 key from user
            byte[] decodedKey;
            try {
                decodedKey = Base64.getDecoder().decode(keyFromUser);
            } catch (IllegalArgumentException e) {
                System.out.println("Error: Invalid key format. Key must be valid Base64.");
                return null;
            }

            // Validate key length (256 bits = 32 bytes)
            if (decodedKey.length != 32) {
                System.out.println("Error: Invalid key length. Expected 256-bit AES key.");
                return null;
            }

            SecretKey secretKey = new SecretKeySpec(decodedKey, "AES");

            // Read encrypted file content
            String fileContent = new String(Files.readAllBytes(fileToDecrypt.toPath()), 
                StandardCharsets.UTF_8).trim();

            // Split IV and ciphertext (format: "ivBase64:ciphertextBase64")
            String[] parts = fileContent.split(":");

            // Decode IV and create GCMParameterSpec
            byte[] iv = Base64.getDecoder().decode(parts[0]);
            GCMParameterSpec gcmParameterSpec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);

            // Initialize cipher in decrypt mode
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.DECRYPT_MODE, secretKey, gcmParameterSpec);

            // Decrypt and return plaintext
            byte[] plainText = cipher.doFinal(Base64.getDecoder().decode(parts[1]));
            return new String(plainText);

        } catch (InvalidKeyException e) {
            System.out.println("Error: Invalid decryption key.");
        } catch (NoSuchAlgorithmException e) {
            System.out.println("Error: AES algorithm not available.");
        } catch (NoSuchPaddingException e) {
            System.out.println("Error: Padding scheme not available.");
        } catch (InvalidAlgorithmParameterException e) {
            System.out.println("Error: Invalid algorithm parameters.");
        } catch (BadPaddingException e) {
            System.out.println("Error: Decryption failed. The key is incorrect or data is corrupted.");
        } catch (IllegalBlockSizeException e) {
            System.out.println("Error: Illegal block size during decryption.");
        } catch (IOException e) {
            System.out.println("Error: Could not read file: " + e.getMessage());
        }
        return null;
    }
}
