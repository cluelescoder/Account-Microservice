package com.lloyds.account.util;

import com.lloyds.account.exception.DataSecurityException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;
@Slf4j
@Component
public class AES256Utils
{
    @Value("${encryption.key}")
    private String secretKey;

    /**
     * Encrypts a plaintext string using AES-256 in ECB mode with PKCS5Padding.
     *
     * @param data The plaintext data to encrypt.
     * @return The Base64-encoded encrypted string.
     * @throws Exception if encryption fails.
     */
    public String aesEncrypt(String data) {
        try {
            if (secretKey == null || secretKey.isEmpty()) {
                throw new DataSecurityException("Secret key is missing");
            }
            log.info("encrypted with aes secret key");
            SecretKeySpec secretKeySpec = new SecretKeySpec(secretKey.getBytes(), "AES");

            Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
            cipher.init(Cipher.ENCRYPT_MODE, secretKeySpec);

            byte[] encryptedBytes = cipher.doFinal(data.getBytes());
            return Base64.getEncoder().encodeToString(encryptedBytes);
        } catch (Exception e) {
            throw new DataSecurityException("Error encrypting data");
        } }

    /**
     * Decrypts an encrypted string using AES-256 in ECB mode with PKCS5Padding.
     *
     * @param encryptedData The Base64-encoded encrypted string.
     * @return The decrypted plaintext string.
     * @throws Exception if decryption fails.
     */
    public  String aesDecrypt(String encryptedData)  {

        try {
            if (secretKey == null || secretKey.isEmpty()) {
                throw new DataSecurityException("Secret key is missing");
            }
            SecretKeySpec secretKeySpec = new SecretKeySpec(secretKey.getBytes(), "AES");

            Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
            cipher.init(Cipher.DECRYPT_MODE, secretKeySpec);

            byte[] decryptedBytes = cipher.doFinal(Base64.getDecoder().decode(encryptedData));
            return new String(decryptedBytes);
        } catch (Exception e) {
            throw new DataSecurityException("Error decrypting data");
        }
    }
}