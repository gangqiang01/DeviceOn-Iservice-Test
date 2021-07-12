package org.eclipse.leshan.standalone.utils;

import com.auth0.jwt.internal.org.apache.commons.codec.binary.Base64;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;

public class AES {
	private static String sKey = "androidlink/apphub%#$abc";

	public static String Encrypt(String sSrc) throws Exception {

		if (sKey == null) {
			System.out.println("key is null");
			return null;
		}
		// check key size
		if (sKey.length() < 24) {
			System.out.println(" key size must be length greater then 24");
			return null;
		}
		byte[] raw = sKey.getBytes();
		SecretKeySpec skeySpec = new SecretKeySpec(raw, "AES");
		Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
		cipher.init(Cipher.ENCRYPT_MODE, skeySpec);
		byte[] result = cipher.doFinal(sSrc.getBytes());
		return Base64.encodeBase64String(result);
	}

	public static String Decrypt(String sSrc) throws Exception {

		if (sKey == null) {
			System.out.println("key is null");
			return null;
		}
		// check key size
		if (sKey.length() < 24) {
			System.out.println(" key size must be length greater then 24");
			return null;
		}
		byte[] raw = sKey.getBytes();
		SecretKeySpec skeySpec = new SecretKeySpec(raw, "AES");
		Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
		cipher.init(Cipher.DECRYPT_MODE, skeySpec);
		byte[] result = cipher.doFinal(Base64.decodeBase64(sSrc));
		return new String(result);
	}



	public static String Encrypt(String sSrc, String skey) throws Exception {

		if (skey == null) {
			System.out.println("key is null");
			return null;
		}
		// check key size
		if (skey.length() < 24) {
			System.out.println(" key size must be length greater then 24");
			return null;
		}
		byte[] raw = skey.getBytes();
		SecretKeySpec skeySpec = new SecretKeySpec(raw, "AES");
		Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
		cipher.init(Cipher.ENCRYPT_MODE, skeySpec);
		byte[] result = cipher.doFinal(sSrc.getBytes());
		return Base64.encodeBase64String(result);
	}

	public static String Decrypt(String sSrc, String skey) throws Exception {

		if (skey == null) {
			System.out.println("key is null");
			return null;
		}
		// check key size
		if (skey.length() < 24) {
			System.out.println(" key size must be length greater then 24");
			return null;
		}
		byte[] raw = skey.getBytes();
		SecretKeySpec skeySpec = new SecretKeySpec(raw, "AES");
		Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
		cipher.init(Cipher.DECRYPT_MODE, skeySpec);
		byte[] result = cipher.doFinal(Base64.decodeBase64(sSrc));
		return new String(result);
	}
}
