package com.yabo.util;


import java.security.MessageDigest;
import java.util.HashMap;
import java.util.Map;

import org.apache.commons.codec.binary.Hex;



import com.yabo.configuration.ConfigurationPrestrain;
import com.yabo.vo.ImSend;

public class ImUtil {
	private final static String url = ConfigurationPrestrain.configurations.get("im.notify.url");
	private final static String uid =ConfigurationPrestrain.configurations.get("im.notify.uid");
	private final static String secret = ConfigurationPrestrain.configurations.get("im.notify.secret");
	//uid=C1As0Nz4QlIk-ddkxZs1p0
	
	/**
	 * 发送群消息
	 * @param text 发送文本
	 * @param target 发送目标
	 */
	public static String sendMsg(String text, String target, int chatType) {
		//任务审批完成后通知下一节点人
		Map<String, Object> formparams = new HashMap<String, Object>();
		formparams.put("target_id", target);
		formparams.put("content", text);
		formparams.put("conversation_type", chatType);
		formparams.put("object_name", "RCE:RobotApprovalMsg");//文本类型
		//RCE:RobotApprovalMsg 评审消息 RC:TxtMsg 文本类型
		//芒果发送消息
		try {
			String mongoResult = HttpClientUtil.sendImPost(url, formparams,getImSend());
			return mongoResult;
		}  catch (Exception e) {
			e.printStackTrace();
		}
		return null;
	}
	public static String hexSHA1(String value) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-1");
            md.update(value.getBytes("utf-8"));
            byte[] digest = md.digest();
            return byteToHexString(digest);
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }

    public static String byteToHexString(byte[] bytes) {
        return String.valueOf(Hex.encodeHex(bytes));
    }

    public static String getSign(String secret,String nonce,String timestamp){
        StringBuilder toSign = new StringBuilder(secret).append(nonce).append(timestamp);
        String sign  = ImUtil.hexSHA1(toSign.toString());//数据签名。
        return sign;
    }
    public static ImSend getImSend() {
        String nonce = String.valueOf((int) (Math.random() * 100000));//随机数，无长度限制。
        String timestamp = String.valueOf(System.currentTimeMillis() / 1000);
        String sign=getSign(secret,nonce,timestamp);
        ImSend imSend=new ImSend(uid,nonce,timestamp,sign);
        return imSend;
    }
	
}
