package com.yabo.util;

import cn.hutool.core.codec.Base64Encoder;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.apache.commons.lang3.ArrayUtils;
import org.glassfish.jersey.internal.util.Base64;
import org.springframework.stereotype.Component;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import java.io.ByteArrayOutputStream;
import java.security.*;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;

/**
 * RSA 加解密
 */
public class RSAUtils {

	public static String RSA_ALGORITHM = "RSA";
	private static final int KEY_SIZE=1024;
	private static final int MAX_DECRYPT_BLOCK = 128;
	private static final int MAX_ENCRYPT_BLOCK = 117;


	/**
	 * 获取私钥
	 * @param keyStore
	 * @return
	 */
	public static byte[] getPrivateKey(KeyStore keyStore){
		return ((RSAPrivateKey)keyStore.privateKey).getEncoded();
	}

	/**
	 * 获取公钥
	 * @param keyStore
	 * @return
	 */
	public static byte[] getPublicKey(KeyStore keyStore){
		return ((RSAPublicKey)keyStore.publicKey).getEncoded();
	}



	/**
	 * 生成密钥对
	 * @return 密钥对对象
	 * @throws NoSuchAlgorithmException
	 */
	public static KeyStore createKeys() throws NoSuchAlgorithmException, InvalidKeySpecException {

		Base64 b64 = new Base64();
		String publicKeyString = "MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQCzCe4jrJwtdwkVU/iTuqrnKbAw" +
				"LK5zZa1yYDVHKrQjx8c9AFl27xicN3e8wrFZo2RCSW7QdnmixRAmo8+ePxzivc1y" +
				"OMsttzurKrAitIl0Uv7/9l/+pjhtREQ1l6EChsZ+ZIjE0SFt0Wks2jwbw2NIrfEq" +
				"yLApmsW/nREZeHuoawIDAQAB";

		byte [] publicKeyDecode = b64.decode(publicKeyString.getBytes());
		KeyFactory kf = KeyFactory.getInstance(RSA_ALGORITHM);
		X509EncodedKeySpec spec = new X509EncodedKeySpec(publicKeyDecode);
		PublicKey publicKey = kf.generatePublic(spec);

		String privateKeyString = "MIICdwIBADANBgkqhkiG9w0BAQEFAASCAmEwggJdAgEAAoGBALMJ7iOsnC13CRVT" +
				"+JO6qucpsDAsrnNlrXJgNUcqtCPHxz0AWXbvGJw3d7zCsVmjZEJJbtB2eaLFECaj" +
				"z54/HOK9zXI4yy23O6sqsCK0iXRS/v/2X/6mOG1ERDWXoQKGxn5kiMTRIW3RaSza" +
				"PBvDY0it8SrIsCmaxb+dERl4e6hrAgMBAAECgYBrztP16U9V1TLEA/9PvXyBm8m7" +
				"CHy3ggdSMvqB8wXr8bVYVyiIBGs2TfQs1rOCPW/2tk8i+eQ+jhkumz8+k9Ro9lAG" +
				"B8FBLW/kR3tGo0YKe/HZEefTqQF4ce2eOJy1JxQZiDQN/DlS/Ja5h4yF+OA73z1t" +
				"/WM02lSqOH2skIvu8QJBAN30+6/Fr4y1LngC9Ep81hn4EVJRsQQPgYfBM8tsvPjk" +
				"6DjcMfdXxEt4C7Ktf93yMjR9o4HiWJZBQAyCsKKyEokCQQDOf8ntnxM6e65zlgCN" +
				"r1knog7P2dNVW7ze/X7KFwDjyBagP/Iz4ODM3fw/aOVpbuc9JTVTjMGCkJmBaoXH" +
				"cPZTAkEAts2GXQYbx2+RjhYgzRhz3X+KBJpziDydGgntdqVgHj2pZOs129jVOrLs" +
				"L4Tlww4uezze5aJeA6JJ9gPNJrIywQJBAKP7MJRlLXTUwL0DEl9xLqBdfduqw7rW" +
				"Bc8iiKvcxpUb0HPjM+fknT+yzFxiZUNrkW+p+4XkkcqoH25489FkMAcCQHtbuGas" +
				"ar16u1fbl61PHxYxFFQ3TcYW3rfJT0s5HKEjs6S5YtiMIRM0JVVHIvoICw0E2fuW" +
				"DMutgNyZBdyBsjE=";

		byte [] privateKeyDecode = b64.decode(privateKeyString.getBytes());
		PKCS8EncodedKeySpec spec2 = new PKCS8EncodedKeySpec(privateKeyDecode);
		PrivateKey privateKey = kf.generatePrivate(spec2);
		KeyStore keyStore = new KeyStore( publicKey, privateKey);
		return keyStore;
	}




	/**
	 * 私钥加密
	 * @param data 待加密数据
	 * @param key 密钥
	 * @return byte[] 加密数据
	 * */
	public static byte[] encryptByPrivateKey(byte[] data,byte[] key) throws Exception{

		//取得私钥
		PKCS8EncodedKeySpec pkcs8KeySpec=new PKCS8EncodedKeySpec(key);
		KeyFactory keyFactory=KeyFactory.getInstance(RSA_ALGORITHM);
		//生成私钥
		PrivateKey privateKey=keyFactory.generatePrivate(pkcs8KeySpec);
		//数据加密
		Cipher cipher=Cipher.getInstance(keyFactory.getAlgorithm());
		cipher.init(Cipher.ENCRYPT_MODE, privateKey);
		int inputLen = data.length;
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		int offset = 0;
		byte[] cache;
		int i = 0;

		while (inputLen - offset > 0) {
			if (inputLen - offset > MAX_ENCRYPT_BLOCK) {
				cache = cipher.doFinal(data, offset, MAX_ENCRYPT_BLOCK);
			} else {
				cache = cipher.doFinal(data, offset, inputLen - offset);
			}
			out.write(cache, 0, cache.length);
			i++;
			offset = i * MAX_ENCRYPT_BLOCK;
		}
		byte[] encryptedData = out.toByteArray();
		out.close();
		return encryptedData;


//		cipher.init(Cipher.ENCRYPT_MODE, privateKey);
//		return cipher.doFinal(data);
	}

	/**
	 * 公钥加密
	 * @param data
	 * @return
	 * @throws NoSuchAlgorithmException
	 * @throws InvalidKeySpecException
	 * @throws NoSuchPaddingException
	 * @throws BadPaddingException
	 * @throws IllegalBlockSizeException
	 * @throws InvalidKeyException
	 */
	public static byte[] encryptByPublicKey(byte[] data, byte[] key) throws NoSuchAlgorithmException,
			InvalidKeySpecException, NoSuchPaddingException, BadPaddingException, IllegalBlockSizeException, InvalidKeyException {

		//实例化密钥工厂
		KeyFactory keyFactory = KeyFactory.getInstance(RSA_ALGORITHM);
		//初始化公钥,根据给定的编码密钥创建一个新的 X509EncodedKeySpec。
		X509EncodedKeySpec x509EncodedKeySpec = new X509EncodedKeySpec(key);
		PublicKey publicKey = keyFactory.generatePublic(x509EncodedKeySpec);
		//数据加密
		Cipher cipher = Cipher.getInstance(keyFactory.getAlgorithm());
		cipher.init(Cipher.ENCRYPT_MODE,publicKey);
		return cipher.doFinal(data);
	}

	/**
	 * 私钥解密
	 * @param data 待解密数据
	 * @param key 密钥
	 * @return byte[] 解密数据
	 * */
	public static byte[] decryptByPrivateKey(byte[] data, byte[] key) throws Exception{
		//取得私钥
		PKCS8EncodedKeySpec pkcs8KeySpec=new PKCS8EncodedKeySpec(key);
		KeyFactory keyFactory=KeyFactory.getInstance(RSA_ALGORITHM);
		//生成私钥
		PrivateKey privateKey=keyFactory.generatePrivate(pkcs8KeySpec);
		//数据解密
		Cipher cipher=Cipher.getInstance(keyFactory.getAlgorithm());
		cipher.init(Cipher.DECRYPT_MODE, privateKey);
		return cipher.doFinal(data);
	}

	/**
	 * 公钥解密
	 * @param data 待解密数据
	 * @param key 密钥
	 * @return byte[] 解密数据
	 * */
	public static byte[] decryptByPublicKey(byte[] data,byte[] key) throws Exception{

		//实例化密钥工厂
		KeyFactory keyFactory=KeyFactory.getInstance(RSA_ALGORITHM);
		//初始化公钥
		//密钥材料转换
		X509EncodedKeySpec x509KeySpec=new X509EncodedKeySpec(key);
		//产生公钥
		PublicKey pubKey=keyFactory.generatePublic(x509KeySpec);
		//数据解密
		Cipher cipher=Cipher.getInstance(keyFactory.getAlgorithm());
		cipher.init(Cipher.DECRYPT_MODE, pubKey);



		ByteArrayOutputStream out = new ByteArrayOutputStream();
		int offSet = 0;
		byte[] cache;
		int i = 0;
		int inputLen = data.length;
		// 对数据分段解密
		while (inputLen - offSet > 0) {
			if (inputLen - offSet > MAX_DECRYPT_BLOCK) {
				cache = cipher.doFinal(data, offSet, MAX_DECRYPT_BLOCK);
			} else {
				cache = cipher.doFinal(data, offSet, inputLen - offSet);
			}
			out.write(cache, 0, cache.length);
			i++;
			offSet = i * MAX_DECRYPT_BLOCK;
		}
		byte[] decryptedData = out.toByteArray();
		out.close();
		return decryptedData;


//
//		byte[] enBytes = null;
//		for (int i = 0; i < data.length; i += 128){
//			//注意要使用2的倍数，否则会出现加密后的内容再解密时为乱码
//			byte[] aa = ArrayUtils.subarray(data, i, i + 128);
//			System.out.println("------------------aa: " + new String(aa));
//			System.out.println("------------------data.length: " + data.length);
//			byte[] doFinal = cipher.doFinal(data,i,i+128);
//			enBytes = ArrayUtils.addAll(enBytes, doFinal);
//		}
//		return enBytes;

//		return cipher.doFinal(data);
	}



	//定义密钥类
	@Data
	@AllArgsConstructor
	public static class KeyStore{
		private Object publicKey;
		private Object privateKey;
	}

}
