package week_04;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyPair;
import java.security.PublicKey;
import javax.crypto.AEADBadTagException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class CryptoUtilAndLocalExchangeTest {

    private static final String TEST_PUB = "_test_A.pub";
    private static final String TEST_TXT = "_test_A.txt";

    @AfterEach
    void cleanup() throws Exception {
        Files.deleteIfExists(LocalExchange.DIR.resolve(TEST_PUB));
        Files.deleteIfExists(LocalExchange.DIR.resolve(TEST_TXT));
    }

    @Test
    void dhKeyAgreementProducesMatchingSecretFingerprintAndKeys() throws Exception {
        KeyPair alice = CryptoUtil.generateDhKeyPair();
        PublicKey alicePub = CryptoUtil.importPublicKey(alice.getPublic().getEncoded());
        KeyPair bob = CryptoUtil.generateDhKeyPair(alicePub);
        PublicKey bobPub = CryptoUtil.importPublicKey(bob.getPublic().getEncoded());

        byte[] aliceSecret = CryptoUtil.sharedSecret(alice.getPrivate(), bobPub);
        byte[] bobSecret = CryptoUtil.sharedSecret(bob.getPrivate(), alicePub);

        assertArrayEquals(aliceSecret, bobSecret);
        assertEquals(256, aliceSecret.length);

        String aliceFp = CryptoUtil.fingerprint(aliceSecret);
        String bobFp = CryptoUtil.fingerprint(bobSecret);
        assertEquals(16, aliceFp.length());
        assertEquals(aliceFp, bobFp);

        byte[] aliceDes = CryptoUtil.deriveDesKey(aliceSecret);
        byte[] bobDes = CryptoUtil.deriveDesKey(bobSecret);
        assertEquals(8, aliceDes.length);
        assertArrayEquals(aliceDes, bobDes);

        byte[] aliceAes = CryptoUtil.deriveAesKey(aliceSecret);
        byte[] bobAes = CryptoUtil.deriveAesKey(bobSecret);
        assertEquals(16, aliceAes.length);
        assertArrayEquals(aliceAes, bobAes);
    }

    @Test
    void desRoundTripAndWrongKeyOrCorruptInput() throws Exception {
        String keyHex = "0123456789ABCDEF";
        String plain = "Thông điệp bí mật của Alice gửi Bob ✓";

        String cipher = CryptoUtil.encryptDes(plain, keyHex);
        assertEquals(plain, CryptoUtil.decryptDes(cipher, keyHex));

        assertThrows(IllegalArgumentException.class, () -> CryptoUtil.fromHex("ABC"));
        assertThrows(IllegalArgumentException.class, () -> CryptoUtil.encryptDes(plain, "ABCD"));
        assertThrows(IllegalArgumentException.class, () -> CryptoUtil.fromHex("ZZZZZZZZZZZZZZZZ"));
        assertThrows(IllegalArgumentException.class, () -> CryptoUtil.fromBase64("!!!"));
        assertThrows(IllegalArgumentException.class,
                () -> CryptoUtil.decryptDes(CryptoUtil.toBase64(new byte[15]), keyHex));
    }

    @Test
    void aesGcmRoundTripAndTamperedCiphertext() throws Exception {
        byte[] key = new byte[16];
        for (int i = 0; i < key.length; i++) {
            key[i] = (byte) (i + 1);
        }
        String plain = "Xin chào Bob! Đây là thông điệp Unicode gửi qua socket ✓";

        String cipher = CryptoUtil.encryptAesGcm(plain, key);
        assertEquals(plain, CryptoUtil.decryptAesGcm(cipher, key));

        assertThrows(IllegalArgumentException.class,
                () -> CryptoUtil.decryptAesGcm(CryptoUtil.toBase64(new byte[27]), key));

        byte[] raw = CryptoUtil.fromBase64(cipher);
        raw[raw.length - 1] ^= 0x01;
        String tampered = CryptoUtil.toBase64(raw);
        assertThrows(AEADBadTagException.class, () -> CryptoUtil.decryptAesGcm(tampered, key));
    }

    @Test
    void localExchangeMissingFileThrowsHelpfulErrorAndRoundTripsPublicKeyAndText() throws Exception {
        Files.deleteIfExists(LocalExchange.DIR.resolve(TEST_PUB));
        IllegalStateException pubEx = assertThrows(IllegalStateException.class,
                () -> LocalExchange.loadPublicKey(TEST_PUB));
        assertTrue(pubEx.getMessage().contains("Chưa có tệp"));

        IllegalStateException txtEx = assertThrows(IllegalStateException.class,
                () -> LocalExchange.loadText(TEST_TXT));
        assertTrue(txtEx.getMessage().contains("Chưa có tệp"));

        KeyPair kp = CryptoUtil.generateDhKeyPair();
        LocalExchange.savePublicKey(TEST_PUB, kp.getPublic());
        PublicKey loaded = LocalExchange.loadPublicKey(TEST_PUB);
        assertArrayEquals(kp.getPublic().getEncoded(), loaded.getEncoded());

        LocalExchange.saveText(TEST_TXT, "95264EEF24F5F710");
        assertEquals("95264EEF24F5F710", LocalExchange.loadText(TEST_TXT));
        assertTrue(LocalExchange.path(TEST_TXT).endsWith(TEST_TXT));
    }
}
