package AESPackage;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;


public class AES_EncDec {

        public static final String ALGORITHM = "AES";
        public static final String TRANSFORMATION = "AES/CBC/PKCS5Padding"; // CBC mode with PKCS5Padding

        // Encrypt a string using AES
        public static String encrypt(String PlainRequestBody, String keyString, String ivString) throws Exception
        {
            // Convert key and IV to byte arrays
            byte[] keyBytes = keyString.getBytes(StandardCharsets.UTF_8);
            byte[] ivBytes = ivString.getBytes(StandardCharsets.UTF_8);

            // Create key and IV specs
            SecretKeySpec keySpec = new SecretKeySpec(keyBytes, "AES");
            IvParameterSpec ivSpec = new IvParameterSpec(ivBytes);

            // Create cipher object and initialize it
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(Cipher.ENCRYPT_MODE, keySpec, ivSpec);

            // Encrypt the plaintext
            byte[] encryptedBytes = cipher.doFinal(PlainRequestBody.getBytes(StandardCharsets.UTF_8));

            // Encode encrypted bytes to Base64
            String EncryptedText = Base64.getEncoder().encodeToString(encryptedBytes);

            return EncryptedText;
        }

        // Decrypt a string using AES
        public static String decrypt(String EncryptedResponseBody, String keyString, String ivString) throws Exception
        {
            // Convert key and IV strings to byte arrays
            byte[] keyBytes = keyString.getBytes("UTF-8");
            byte[] ivBytes = ivString.getBytes("UTF-8");

            // Ensure key and IV are 16 bytes long
            byte[] key = new byte[16];
            byte[] iv = new byte[16];
            System.arraycopy(keyBytes, 0, key, 0, Math.min(keyBytes.length, key.length));
            System.arraycopy(ivBytes, 0, iv, 0, Math.min(ivBytes.length, iv.length));

            // Create SecretKey and IvParameterSpec
            SecretKey secretKey = new SecretKeySpec(key, ALGORITHM);
            IvParameterSpec ivParameterSpec = new IvParameterSpec(iv);

            // Initialize Cipher for decryption
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.DECRYPT_MODE, secretKey, ivParameterSpec);

            // Decode Base64 encrypted string
            byte[] encryptedBytes = Base64.getDecoder().decode(EncryptedResponseBody);

            // Perform decryption
            byte[] decryptedBytes = cipher.doFinal(encryptedBytes);

            // Convert decrypted bytes to string
            String decryptedString = new String(decryptedBytes, "UTF-8");

            return decryptedString;
        }

}
