package ITMS_WRAPPER.ITMS_WRAPPER.service;

import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.interfaces.*;
import java.security.spec.*;
import java.util.Base64;
import javax.crypto.*;
import javax.crypto.spec.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import ITMS_WRAPPER.ITMS_WRAPPER.dto.Dtos;
import ITMS_WRAPPER.ITMS_WRAPPER.entity.AppDevice;
import ITMS_WRAPPER.ITMS_WRAPPER.util.ApiException;

@Component
public class CryptoService {

    // ---------------------------------------------------------
    // CONVERT BASE64 PUBLIC KEY TO JAVA PUBLIC KEY
    // ---------------------------------------------------------

    private PublicKey key(String type, String b64)
            throws GeneralSecurityException {

        byte[] keyBytes = Base64.getDecoder().decode(b64);

        return KeyFactory.getInstance(type)
                .generatePublic(new X509EncodedKeySpec(keyBytes));
    }

    // ---------------------------------------------------------
    // VALIDATE DEVICE PUBLIC KEYS
    // ---------------------------------------------------------

    public void checkKeys(String signing, String encryption) {

        try {

            ECPublicKey ec =
                    (ECPublicKey) key("EC", signing);

            RSAPublicKey rsa =
                    (RSAPublicKey) key("RSA", encryption);

            if (ec.getParams().getCurve()
                    .getField().getFieldSize() == 256
                    && rsa.getModulus().bitLength() >= 2048) {

                return;
            }

        } catch (Exception ignored) {
            // Invalid public key.
        }

        throw new ApiException(
                HttpStatus.BAD_REQUEST,
                "Invalid public key");
    }

    // ---------------------------------------------------------
    // VERIFY DEVICE SIGNATURE
    // ---------------------------------------------------------

    public void verify(
            String data,
            String signature,
            String publicKey) {

        try {

            Signature verifier =
                    Signature.getInstance("SHA256withECDSA");

            verifier.initVerify(key("EC", publicKey));

            verifier.update(
                    data.getBytes(StandardCharsets.UTF_8));

            boolean valid = verifier.verify(
                    Base64.getDecoder().decode(signature));

            if (valid) {
                return;
            }

        } catch (Exception ignored) {
            // Invalid signature.
        }

        throw new ApiException(
                HttpStatus.UNAUTHORIZED,
                "Invalid signature");
    }

    // ---------------------------------------------------------
    // ENCRYPT RESPONSE USING AES-256-GCM
    // ENCRYPT AES KEY USING RSA-OAEP
    // ---------------------------------------------------------

    public Dtos.Encrypted encrypt(
            String plain,
            AppDevice device) {

        try {

            // Generate AES-256 key.
            KeyGenerator generator =
                    KeyGenerator.getInstance("AES");

            generator.init(256);

            SecretKey aesKey = generator.generateKey();

            // Generate 12-byte IV for GCM.
            byte[] iv = new byte[12];

            new SecureRandom().nextBytes(iv);

            // AES-GCM encryption.
            Cipher gcm =
                    Cipher.getInstance("AES/GCM/NoPadding");

            gcm.init(
                    Cipher.ENCRYPT_MODE,
                    aesKey,
                    new GCMParameterSpec(128, iv));

            byte[] encryptedData = gcm.doFinal(
                    plain.getBytes(StandardCharsets.UTF_8));

            // Select RSA-OAEP MGF1 parameters by platform.
            MGF1ParameterSpec mgf;

            if ("IOS".equalsIgnoreCase(device.getPlatform())) {
                mgf = MGF1ParameterSpec.SHA256;
            } else {
                mgf = MGF1ParameterSpec.SHA1;
            }

            // Encrypt AES key using device RSA public key.
            Cipher rsa =
                    Cipher.getInstance("RSA/ECB/OAEPPadding");

            rsa.init(
                    Cipher.ENCRYPT_MODE,
                    key("RSA", device.getEncryptionKey()),
                    new OAEPParameterSpec(
                            "SHA-256",
                            "MGF1",
                            mgf,
                            PSource.PSpecified.DEFAULT));

            byte[] encryptedAesKey =
                    rsa.doFinal(aesKey.getEncoded());

            // Convert encrypted values to Base64.
            Base64.Encoder encoder = Base64.getEncoder();

            return new Dtos.Encrypted(
                    "SUCCESS",
                    encoder.encodeToString(encryptedData),
                    encoder.encodeToString(encryptedAesKey),
                    encoder.encodeToString(iv));

        } catch (GeneralSecurityException ex) {

            throw new IllegalStateException(
                    "Encryption failed", ex);
        }
    }
}