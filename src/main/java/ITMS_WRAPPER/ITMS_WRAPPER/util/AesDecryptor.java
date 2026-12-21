package ITMS_WRAPPER.ITMS_WRAPPER.util;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.stereotype.Component;

@Component
public class AesDecryptor {

	private static final String ALGORITHM = "AES/CBC/PKCS5Padding";

	public String decrypt(String encryptedData, String secretKey) throws Exception {

		byte[] key = new byte[16];

		byte[] originalKey = secretKey.getBytes(StandardCharsets.UTF_8);

		System.arraycopy(originalKey, 0, key, 0, Math.min(originalKey.length, 16));

		SecretKeySpec keySpec = new SecretKeySpec(key, "AES");

		IvParameterSpec ivSpec = new IvParameterSpec(key);

		Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");

		cipher.init(Cipher.DECRYPT_MODE, keySpec, ivSpec);

		byte[] encryptedBytes = Base64.getMimeDecoder().decode(encryptedData);

		byte[] decryptedBytes = cipher.doFinal(encryptedBytes);

		return new String(decryptedBytes, StandardCharsets.UTF_8);
	}

}