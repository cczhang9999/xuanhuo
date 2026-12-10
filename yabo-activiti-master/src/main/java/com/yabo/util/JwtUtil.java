 package com.yabo.util;

 import javax.annotation.PostConstruct;
 import javax.crypto.SecretKey;
 import javax.crypto.spec.SecretKeySpec;

 import org.apache.commons.lang3.StringUtils;

 import com.yabo.exception.TokenInvalidateException;

 import io.jsonwebtoken.Claims;
 import io.jsonwebtoken.Jwts;
 import org.springframework.beans.factory.annotation.Value;
 import org.springframework.stereotype.Component;

 @Component
 public class JwtUtil {
 	@Value("${jwt.secret}")
 	private String tempJWTSecret;

 	private static String JWT_SECRET;

 	@PostConstruct
 	public void setJwtSecret(){
 		JWT_SECRET = this.tempJWTSecret;
 	}

 	public static Claims verifyJwt(String token) {
 		if(StringUtils.isEmpty(token)) return null;
 		SecretKey key = generalKey();
 //		String[] header = token.split("bearer ");
 		String[] header = token.split("(?i)bearer ");
 		if(header.length>1) {
 			token = header[1];
 		}else {
 			token = header[0];
 		}

 		try {
 			return Jwts.parser().setSigningKey(key).parseClaimsJws(token).getBody();
 		} catch (Exception e) {
 			throw new TokenInvalidateException("token无效！");
 		}
 	}

 	public static SecretKey generalKey() {
         SecretKey key = new SecretKeySpec(JWT_SECRET.getBytes(), "HmacSHA256");
         return key;
     }
 }

