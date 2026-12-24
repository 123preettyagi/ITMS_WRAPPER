package ITMS_WRAPPER.ITMS_WRAPPER.util;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;


import javax.crypto.spec.SecretKeySpec;

import org.springframework.stereotype.Component;

@Component
public class CryptographyAES {

	private static final Charset UTF_8 = StandardCharsets.UTF_8;

	public String decryptFile(String s, String secretKey) {
		String decdata = null;
		byte key[] = (byte[]) null;
		key = secretKey.getBytes();
		try {
			Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding", "SunJCE");
			byte keyBytes[] = new byte[16];
			int len = key.length;		
			if (len > keyBytes.length) {
				len = keyBytes.length;
			}
			System.arraycopy(key, 0, keyBytes, 0, len);
			SecretKeySpec keySpec = new SecretKeySpec(keyBytes, "AES");
			IvParameterSpec ivSpec = new IvParameterSpec(keyBytes);
			cipher.init(2, keySpec, ivSpec);
			byte results[] = Base64.getDecoder().decode(s.getBytes(UTF_8));
			byte ciphertext[] = cipher.doFinal(results);
			decdata = new String(ciphertext, "UTF-8");
		} catch (Exception ex) {
			ex.printStackTrace();
		}
		return decdata;
	}

	public String encryptFile(String s, String secretKey) {
		byte key[] = (byte[]) null;
		key = secretKey.getBytes();
		String encData = null;
		try {
			Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding", "SunJCE");
			byte keyBytes[] = new byte[16];
			int len = key.length;
			if (len > keyBytes.length) {
				len = keyBytes.length;
			}
			System.arraycopy(key, 0, keyBytes, 0, len);
			SecretKeySpec keySpec = new SecretKeySpec(keyBytes, "AES");
			IvParameterSpec ivSpec = new IvParameterSpec(keyBytes);
			cipher.init(1, keySpec, ivSpec);
			byte results[] = cipher.doFinal(s.getBytes("UTF-8"));
			encData = Base64.getEncoder().encodeToString(results);
		} catch (Exception ex) {
			ex.printStackTrace();
		}
		return encData;
	}

}
