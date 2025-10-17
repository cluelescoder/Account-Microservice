package com.lloyds.account.util;

import com.lloyds.account.exception.DataSecurityException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertAll;

@ExtendWith(MockitoExtension.class)
class AES256UtilsTest {

    @InjectMocks
    private AES256Utils aes256Utils;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(aes256Utils, "secretKey", "1234567890123456");
    }

    @Test
    void AESencrypt_ValidData_ReturnsEncryptedString() {
        String data = "TestData";

        String encryptedData = aes256Utils.aesEncrypt(data);

        assertAll(
                () -> assertThat(encryptedData).isNotNull(),
                () -> assertThat(encryptedData).isNotEqualTo(data)
        );
    }

    @Test
    void AESencrypt_MissingSecretKey_ThrowsException() {
        ReflectionTestUtils.setField(aes256Utils, "secretKey", "");

        assertThatThrownBy(() -> aes256Utils.aesEncrypt("TestData"))
                .isInstanceOf(DataSecurityException.class)
                .hasMessageContaining("Error encrypting data");
    }

    @Test
    void AESdecrypt_ValidEncryptedData_ReturnsDecryptedString() {
        String data = "TestData";
        String encryptedData = aes256Utils.aesEncrypt(data);

        String decryptedData = aes256Utils.aesDecrypt(encryptedData);

        assertThat(decryptedData).isEqualTo(data);
    }

    @Test
    void AESdecrypt_MissingSecretKey_ThrowsException() {
        ReflectionTestUtils.setField(aes256Utils, "secretKey", "");

        assertThatThrownBy(() -> aes256Utils.aesDecrypt("encryptedData"))
                .isInstanceOf(DataSecurityException.class)
                .hasMessageContaining("Error decrypting data");
    }

    @Test
    void AESdecrypt_InvalidEncryptedData_ThrowsException() {
        String invalidEncryptedData = "InvalidData";

        assertThatThrownBy(() -> aes256Utils.aesDecrypt(invalidEncryptedData))
                .isInstanceOf(DataSecurityException.class)
                .hasMessageContaining("Error decrypting data");
    }

    @Test
    void AESencrypt_NullSecretKey_ThrowsException() {
        ReflectionTestUtils.setField(aes256Utils, "secretKey", null);

        assertThatThrownBy(() -> aes256Utils.aesEncrypt("TestData"))
                .isInstanceOf(DataSecurityException.class)
                .hasMessageContaining( "Error encrypting data");
    }

    @Test
    void AESdecrypt_NullSecretKey_ThrowsException() {
        ReflectionTestUtils.setField(aes256Utils, "secretKey", null);

        assertThatThrownBy(() -> aes256Utils.aesDecrypt("encryptedData"))
                .isInstanceOf(DataSecurityException.class)
                .hasMessageContaining("Error decrypting data");
    }
}
