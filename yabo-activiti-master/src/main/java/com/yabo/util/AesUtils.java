package com.yabo.util;

import sun.misc.BASE64Decoder;
import sun.misc.BASE64Encoder;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.security.SecureRandom;
import java.util.Arrays;

/**
 * AES算法进行加密
 *
 * @author leiz*/

public class AesUtils {
	private static SecretKeySpec AES_PASSWORD;
	private static final String DEFAULT_CHARSET = "UTF-8";
	private static final String KEY_ALGORITHM = "AES";
	private static final String DEFAULT_CIPHER_ALGORITHM = "AES/ECB/PKCS5Padding";





	/**
	 * AES 加密操作
	 *
	 * @param content 待加密内容
	 * @return 返回Base64转码后的加密数据
	 */
	public static String encrypt2(String content,String key) {
		try {
			Cipher cipher = Cipher.getInstance(DEFAULT_CIPHER_ALGORITHM);// 创建密码器
			cipher.init(Cipher.ENCRYPT_MODE, getSecretKey2(key));// 初始化为加密模式的密码器

			byte[] encrypted = cipher.doFinal(content.getBytes("utf-8"));

			return new BASE64Encoder().encode(encrypted);
		} catch (Exception ex) {

		}

		return content;
	}

	/**
	 * AES 解密操作
	 *
	 * @param content
	 * @return
	 */
	public static String decrypt2(String content,String key) {
		try {
			//实例化
			Cipher cipher = Cipher.getInstance(DEFAULT_CIPHER_ALGORITHM);

			//使用密钥初始化，设置为解密模式
			cipher.init(Cipher.DECRYPT_MODE, getSecretKey2(key));
			byte[] base64Data = new BASE64Decoder().decodeBuffer(content);//先用base64解密
			byte[] original = cipher.doFinal(base64Data);
			String originalString = new String(original,"utf-8");
			return originalString;
		} catch (Exception ex) {

		}
		return content;
	}

	/**
	 * 生成加密秘钥
	 *
	 * @return
	 */
	private static SecretKeySpec getSecretKey2(final String password) throws Exception {
		try {  //返回生成指定算法密钥生成器的 KeyGenerator 对象
			byte[] keyBytes = Arrays.copyOf(password.getBytes("ASCII"), 16);
			AES_PASSWORD =new SecretKeySpec(keyBytes, KEY_ALGORITHM);// 转换为AES专用密钥
			return AES_PASSWORD;
		} catch (Exception ex) {
			throw new Exception("加密秘钥失败");
		}

	}










	/**
	 * AES 加密操作
	 *
	 * @param content  待加密内容
	 * @param password 加密密码
	 * @return 返回Base64转码后的加密数据
	 */
	public static String encrypt(String content, String password) throws Exception {
		Cipher cipher = Cipher.getInstance(DEFAULT_CIPHER_ALGORITHM);
		byte[] byteContent = content.getBytes(DEFAULT_CHARSET);
		cipher.init(Cipher.ENCRYPT_MODE, getSecretKey(password));
		byte[] result = cipher.doFinal(byteContent);
		return parseByte2HexStr(result);
	}

	/**
	 * AES 解密操作
	 * @param content
	 * @param password
	 * @return
	 * @throws Exception
	 */
	public static String decrypt(String content, String password) throws Exception {
		//实例化
		Cipher cipher = Cipher.getInstance(DEFAULT_CIPHER_ALGORITHM);
		//使用**初始化，设置为解密模式
		cipher.init(Cipher.DECRYPT_MODE, getSecretKey(password));
		//执行操作
		byte[] result = cipher.doFinal(parseHexStr2Byte(content));
		return new String(result, DEFAULT_CHARSET);
	}

	/**
	 * 生成加密秘钥
	 *
	 * @return
	 */
	private static SecretKeySpec getSecretKey(final String password) throws Exception {
		//返回生成指定算法**生成器的 KeyGenerator 对象
		KeyGenerator kg = null;
		kg = KeyGenerator.getInstance(KEY_ALGORITHM);
		SecureRandom secureRandom = SecureRandom.getInstance("SHA1PRNG");
		secureRandom.setSeed(password.getBytes());
		kg.init(128, secureRandom);
		SecretKey secretKey = kg.generateKey();
		return new SecretKeySpec(secretKey.getEncoded(), KEY_ALGORITHM);
	}

	/**
	 * 将二进制转换成16进制
	 * @param data
	 * @return
	 */
	private static String parseByte2HexStr(byte[] data) {
		StringBuffer result = new StringBuffer();
		String hexString = "";
		for (byte b : data) {
			// 补码成正十进制后转换成16进制
			hexString = Integer.toHexString(b & 255);
			result.append(hexString.length() == 1 ? "0" + hexString : hexString);
		}
		return result.toString();
	}

	private static byte[] parseHexStr2Byte(String data) {
		int length = data.length() / 2;
		byte[] result = new byte[length];
		for (int i = 0; i < length; i++) {
			int first = Integer.parseInt(data.substring(i * 2, i * 2 + 1), 16);
			int second = Integer.parseInt(data.substring(i * 2 + 1, i * 2 + 2), 16);
			result[i] = (byte) (first * 16 + second);
		}
		return result;
	}
}
