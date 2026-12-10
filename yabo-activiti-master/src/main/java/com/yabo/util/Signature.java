package com.yabo.util;

import com.alibaba.fastjson.JSON;
import com.yabo.vo.HandleOrganizationRequestReq;

import groovy.util.logging.Slf4j;

import java.io.IOException;
import java.lang.reflect.Field;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;

import org.apache.http.client.ClientProtocolException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Slf4j
public class Signature {

	public static Logger log = LoggerFactory.getLogger(Signature.class);
	
    public static final String SIGN_PROPERTY = "sign"; //签名的属性名
    

    /**
     * SHA1 安全加密算法
     * @param
     * @return
     * @throws
     */
    public static String signatureBySHA1(final Map<String, String> data,String singKey )  {
        Set<String> keySet = data.keySet();
        String[] keyArray = keySet.toArray(new String[keySet.size()]);
        Arrays.sort(keyArray);
        StringBuilder sb = new StringBuilder();
        for (String k : keyArray) {
            if (k.equals(SIGN_PROPERTY)) {
                continue;
            }
            if (data.get(k).trim().length() > 0) // 参数值为空，则不参与签名
                sb.append(k).append("=").append(data.get(k).trim()).append("&");
        }
        sb.append("key=").append(singKey);
        //获取信息摘要 - 参数字典排序后字符串
        String decrypt = sb.toString().toLowerCase();
        log.info("待签名字符串：" + decrypt);
        //指定sha1算法
        MessageDigest digest = null;
        try {
            digest = MessageDigest.getInstance("SHA-1");
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        }
        digest.update(decrypt.getBytes());
        //获取字节数组
        byte messageDigest[] = digest.digest();
        // Create Hex String
        StringBuffer hexString = new StringBuffer();
        // 字节数组转换为 十六进制 数
        for (int i = 0; i < messageDigest.length; i++) {
            String shaHex = Integer.toHexString(messageDigest[i] & 0xFF);
            if (shaHex.length() < 2) {
                hexString.append(0);
            }
            hexString.append(shaHex);
        }
        String resign = hexString.toString().toLowerCase();
        log.info("得到签名：" + resign);
        return resign;

    }
//    {
//        "robotToken":"${MANGO_ROBOT_TOKEN}",
//            "receiver":"codm_1080005837",
//            "appId":14815678,
//            "sign":"a8de0ae1e575cdfa5b69ad16ed583c4be5f5653f",
//            "extid":"ddddafsdafsdafdsafdsafdsafdsafdsa",
//            "title":"请假审批",
//            "body":"didi test :老黄发起请假审批，请假时间：2021-3-8\n上午至2021-3-8下午，共一天，当前状态：未审批",
//            "robotId":"cod_60005858",
//            "msgtype":7,
//            "msgLv":1,
//            "chatType":2}
    public static void main(String[] args) throws ClientProtocolException, IOException {
        HandleOrganizationRequestReq requestReq = new HandleOrganizationRequestReq();
		requestReq.setRobotToken(System.getenv().getOrDefault("MANGO_ROBOT_TOKEN", ""));
        requestReq.setReceiver("codm_1080005837");
        requestReq.setAppId(14815678);
        requestReq.setExtid("ddddafsdafsdafdsafdsafdsafdsafdsa");
        requestReq.setTitle("请假审批");
        requestReq.setBody("didi test :老黄发起请假审批，请假时间：2021-3-8 上午至2021-3-8下午，共一天，当前状态：未审批<a href='mg://user?id=cod_60009279'></a>");
        requestReq.setRobotId("cod_60005858");
        requestReq.setMsgLv(1);
        requestReq.setMsgtype(7);
        requestReq.setChatType(2);
        //创建按钮结构
        HandleOrganizationRequestReq.CfgBean cfg = new HandleOrganizationRequestReq.CfgBean();
        
        //创建按钮结构
 
        List<HandleOrganizationRequestReq.EntitiesBean> entitiesList=new ArrayList<>();
        HandleOrganizationRequestReq.EntitiesBean entities = new HandleOrganizationRequestReq.EntitiesBean();
        
        entities.setLength(7);
        entities.setOffset(0);
        entities.setType("text_mention");
        entities.setUser("{\"username\":\"cod_60009279@im.imangoim.com\"}");
        entitiesList.add(entities);
//        entities = new HandleOrganizationRequestReq.EntitiesBean();
//        entities.setLength(7);
//        entities.setOffset(0);
//        entities.setType("text_mention");
//        entities.setUser("{'username':'cod_60009279@im.imangoim.com'}");
//        entitiesList.add(entities);

        //创建按钮具体按钮
        //同意按钮
        HandleOrganizationRequestReq.CfgBean.BtnBean agree = new HandleOrganizationRequestReq.CfgBean.BtnBean();
        agree.setText("同意");
        agree.setEnabled(1);
        agree.setVisible(1);
        agree.setOpt(20);
        //创建该同意按钮的响应参数
        HandleOrganizationRequestReq.CfgBean.BtnBean.ActionBeanX agreeAction = new HandleOrganizationRequestReq.CfgBean.BtnBean.ActionBeanX();
        agreeAction.setMethod("GET");
        agreeAction.setFormat("text");
        agreeAction.setTemplate("{\"jid\":\"$im_params_jid\",\"devModel\":\"$im_params_devModel\"}");
        agreeAction.setUrl("https://www.baidu.com/");//回调url
        agree.setAction(agreeAction);
        agree.setExt_data("{\"eventid\":\"2020100\",\"approve\":\"1\"}");//自定义参数，审批id，是否同意
        //拒绝按钮
        HandleOrganizationRequestReq.CfgBean.BtnBean refuse = new HandleOrganizationRequestReq.CfgBean.BtnBean();
        refuse.setText("拒绝");
        refuse.setEnabled(1);
        refuse.setVisible(1);
        refuse.setOpt(20);
        //创建该同意按钮的响应参数
        HandleOrganizationRequestReq.CfgBean.BtnBean.ActionBeanX refuseAction = new HandleOrganizationRequestReq.CfgBean.BtnBean.ActionBeanX();
        refuseAction.setMethod("POST");
        refuseAction.setFormat("json");
        refuseAction.setUrl("http://ip138.com/");//回调url
        refuse.setAction(refuseAction);
        agree.setExt_data("{\"eventid\":\"2020100\",\"approve\":\"0\"}");//自定义参数，审批id，是否同意
        List<HandleOrganizationRequestReq.CfgBean.BtnBean> btns = new ArrayList<>();
        btns.add(agree);
        btns.add(refuse);
        cfg.setBtn(btns);
        requestReq.setCfg(cfg);
        Map<String, String> reqMap = Signature.getByAttributeNameTranMap(requestReq);
        //  reqMap.put("entities", JSONObject.toJSONString(entitiesList));
        System.out.println(reqMap+"      00000000000000000000000000");
        //  System.out.println(Signature.signatureBySHA1(reqMap, "b9fcfa1536eb48e5ae1c3e0fa5f73a2e"));
        String sign  = Signature.signatureBySHA1(reqMap, "b9fcfa1536eb48e5ae1c3e0fa5f73a2e");//数据签名。
        
        Map<String, Object> reqMapObject = Signature.getByAttributeNameTranMapObject(requestReq);
        reqMapObject.put("sign", sign);
        //  reqMapObject.put("entities", entitiesList);
	    //  System.out.println(sign+"--------------------");	 
	    String mongoResult = HttpClientUtil.sendPostButton("", reqMapObject);
	    //  System.out.println(mongoResult);
    }

    /**
     * 将实体类转化为Map
     * @param obj
     * @return
     */
    public  static  Map<String,String> getByAttributeNameTranMap(Object obj){
        Map<String,String> cc = new HashMap<>();
        List<Field> fieldList = new ArrayList<>() ;
        Class tempClass = obj.getClass();
        //循环获取父类的属性加入到fieldList中
        while (tempClass != null) {
            //当父类为null的时候说明到达了最上层的父类(Object类).
            fieldList.addAll(Arrays.asList(tempClass .getDeclaredFields()));
            tempClass = tempClass.getSuperclass(); //得到父类,然后赋给自己
        }
        //遍历属性列表，将其加入到map中
        for (Field f : fieldList) {
            try{
                f.setAccessible(true);
                //判断 类 是自定义类型还是基本类型  如果是基本类型 则直接赋值，如果是自定义类型则使用json
                if (f !=null && f.get(obj) != null){
                    if (isJavaClass(f.getType())){
                        cc.put( f.getName(),f.get(obj).toString());
                    }else{
                        cc.put( f.getName(), JSON.toJSONString(f.get(obj)));
                    }
                }
            }
            catch (Exception e){
                e.printStackTrace();
            }
        }
       // System.out.println("result" + JSON.toJSONString(cc));
        return  cc;

    }
    
    /**
     * 将实体类转化为Map
     * @param obj
     * @return
     */
    public  static  Map<String,Object> getByAttributeNameTranMapObject(Object obj){
        Map<String,Object> cc = new HashMap<>();
        List<Field> fieldList = new ArrayList<>() ;
        Class tempClass = obj.getClass();
        //循环获取父类的属性加入到fieldList中
        while (tempClass != null) {
            //当父类为null的时候说明到达了最上层的父类(Object类).
            fieldList.addAll(Arrays.asList(tempClass .getDeclaredFields()));
            tempClass = tempClass.getSuperclass(); //得到父类,然后赋给自己
        }
        //遍历属性列表，将其加入到map中
        for (Field f : fieldList) {
            try{
                f.setAccessible(true);
                //判断 类 是自定义类型还是基本类型  如果是基本类型 则直接赋值，如果是自定义类型则使用json
                if (f !=null && f.get(obj) != null){
                    if (isJavaClass(f.getType())){
                        cc.put( f.getName(),f.get(obj).toString());
                    }else{
                        cc.put( f.getName(), f.get(obj));
                    }
                }
            }
            catch (Exception e){
                e.printStackTrace();
            }
        }
       // System.out.println("result" + JSON.toJSONString(cc));
        return  cc;

    }

    /**
     * 判断是否是基本类型
     * @param clz
     * @return
     */
    public static boolean isJavaClass(Class<?> clz) {
        return clz != null && clz.getClassLoader() == null;
    }

}
