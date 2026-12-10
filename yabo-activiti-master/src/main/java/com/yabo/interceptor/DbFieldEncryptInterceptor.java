//package com.yabo.interceptor;
//
//
//import com.alibaba.fastjson.JSON;
//import com.yabo.configuration.EncryptOptionConfiguration;
//import com.yabo.util.AesUtils;
//import org.hibernate.EmptyInterceptor;
//import org.hibernate.type.Type;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//
//import org.springframework.stereotype.Component;
//
//import org.apache.commons.lang3.StringUtils;
//
//import java.io.Serializable;
//
//import java.util.*;
//import java.util.regex.Matcher;
//import java.util.regex.Pattern;
//
///**
// * hibernate加解密拦截器
// */
//@Component
//public class DbFieldEncryptInterceptor extends EmptyInterceptor {
//
//    private final static Logger logger = LoggerFactory.getLogger(DbFieldEncryptInterceptor.class);
//
//
//    public String onPrepareStatement(String sql) {
//        //只处理查询语句
//        String regex = "^select";
//        Pattern pattern = Pattern.compile(regex);
//        Matcher matcher = pattern.matcher(sql);
//        if (matcher.find()) {
//            //只处理带查询条件的语句（where）
//            regex = "where";
//            pattern = Pattern.compile(regex);
//            matcher = pattern.matcher(sql);
//            if (matcher.find()) {
//                List<Map<String, String>> fieldsList = EncryptOptionConfiguration.fields;
//                for (Map<String, String> map : fieldsList) {
//                    //只处理加密平台配置的表跟字段
//                    regex = map.get("table");
//                    pattern = Pattern.compile(regex);
//                    matcher = pattern.matcher(sql);
//                    if (matcher.find()) {
//                        regex = map.get("db_field");
//                        pattern = Pattern.compile(regex);
//                        matcher = pattern.matcher(sql);
//                        if (matcher.find()) {
//                            //获取表的别名
//                            String startStr = "from " + map.get("table") + " ";
//                            int strStartIndex = sql.indexOf(startStr);
//                            if (strStartIndex != -1) {
//                                int strEndIndex = sql.indexOf(" ", strStartIndex+startStr.length());
////                                logger.info("---------------startStr:{},{},{},{}", startStr, strStartIndex, strEndIndex, sql.substring(strStartIndex, strEndIndex));
//                                String alias = sql.substring(strStartIndex, strEndIndex).substring(startStr.length());
////                                logger.info("---------------alias:{}", alias);
//                                if(StringUtils.equals("inner",alias)||StringUtils.equals("left",alias) || StringUtils.equals("right",alias) || StringUtils.equals("where",alias)){ //没有别名
//                                    String replaceStr = map.get("db_field");
//                                    int fieldIndex = sql.indexOf(replaceStr, strEndIndex);
////                                    logger.info("------------fieldIndex:{},{}", fieldIndex, map.get("db_field"));
//                                    int orderByIndex = sql.indexOf("order by");
//
//                                    if (fieldIndex != -1) {
//                                        if ((orderByIndex != -1 && fieldIndex < orderByIndex) || orderByIndex == -1) {
//                                            sql = sql.substring(0, fieldIndex) + "CAST(AES_DECRYPT(from_base64(" + map.get("db_field") + "),\"" + EncryptOptionConfiguration.key + "\" ) AS char) " + sql.substring(fieldIndex + replaceStr.length());
//                                        }
//
//                                    }
//                                } else{
////                                    logger.info("-----------------------------onPrepareStatement:{}", sql);
//                                    String replaceStr = alias + "." + map.get("db_field");
//                                    int fieldIndex = sql.indexOf(replaceStr, strEndIndex);
////                                    logger.info("------------fieldIndex:{},{}", fieldIndex, alias + "." + map.get("db_field"));
//
//                                    int orderByIndex = sql.indexOf("order by");
//
//                                    if (fieldIndex != -1) {
//                                        if ((orderByIndex != -1 && fieldIndex < orderByIndex) || orderByIndex == -1) {
//                                            sql = sql.substring(0, fieldIndex) + "CAST(AES_DECRYPT(from_base64(" + alias + "." + map.get("db_field") + "),\"" + EncryptOptionConfiguration.key + "\" ) AS char) " + sql.substring(fieldIndex + replaceStr.length());
//                                        }
//
//                                    }
//                                }
////                                if (sql.substring(strStartIndex, strEndIndex).length() < startStr.length()) { //无别名
////                                    String replaceStr = map.get("db_field");
////                                    int fieldIndex = sql.indexOf(replaceStr, strEndIndex);
////                                    logger.info("------------fieldIndex:{},{}", fieldIndex, map.get("db_field"));
////
////                                    int orderByIndex = sql.indexOf("order by");
////
////                                    if (fieldIndex != -1) {
////                                        if ((orderByIndex != -1 && fieldIndex < orderByIndex) || orderByIndex == -1) {
////                                            sql = sql.substring(0, fieldIndex) + "CAST(AES_DECRYPT(from_base64(" + map.get("db_field") + "),\"" + EncryptOptionConfiguration.key + "\" ) AS char) " + sql.substring(fieldIndex + replaceStr.length());
////                                        }
////
////                                    }
////                                } else { //有别名
//////                                    String alias = sql.substring(strStartIndex, strEndIndex).substring(startStr.length());
////
////                                    logger.info("-----------------------------onPrepareStatement:{}", sql);
////                                    String replaceStr = alias + "." + map.get("db_field");
////                                    int fieldIndex = sql.indexOf(replaceStr, strEndIndex);
////                                    logger.info("------------fieldIndex:{},{}", fieldIndex, alias + "." + map.get("db_field"));
////
////                                    int orderByIndex = sql.indexOf("order by");
////
////                                    if (fieldIndex != -1) {
////                                        if ((orderByIndex != -1 && fieldIndex < orderByIndex) || orderByIndex == -1) {
////                                            sql = sql.substring(0, fieldIndex) + "CAST(AES_DECRYPT(from_base64(" + alias + "." + map.get("db_field") + "),\"" + EncryptOptionConfiguration.key + "\" ) AS char) " + sql.substring(fieldIndex + replaceStr.length());
////                                        }
////
////                                    }
////                                }
//
//                            } else { //联表
//
//                                startStr = "join " + map.get("table") + " ";
//                                strStartIndex = sql.indexOf(startStr);
//                                if (strStartIndex != -1) {
//                                    int strEndIndex = sql.indexOf(" ",strStartIndex+startStr.length());
//                                    String alias = sql.substring(strStartIndex, strEndIndex).substring(startStr.length());
////                                    logger.info("---------------alias:{}", alias);
//                                    if(StringUtils.equals("inner",alias)||StringUtils.equals("left",alias) || StringUtils.equals("right",alias) || StringUtils.equals("where",alias)) { //没有别名
//                                        String replaceStr = map.get("db_field");
//                                        int fieldIndex = sql.indexOf(replaceStr, strEndIndex);
////                                        logger.info("------------fieldIndex:{},{}", fieldIndex, map.get("db_field"));
//
//                                        int orderByIndex = sql.indexOf("order by");
//
//                                        if (fieldIndex != -1) {
//                                            if ((orderByIndex != -1 && fieldIndex < orderByIndex) || orderByIndex == -1) {
//                                                sql = sql.substring(0, fieldIndex) + "CAST(AES_DECRYPT(from_base64(" + map.get("db_field") + "),\"" + EncryptOptionConfiguration.key + "\" ) AS char) " + sql.substring(fieldIndex + replaceStr.length());
//                                            }
//
//                                        }
//                                    } else{
////                                        logger.info("-----------------------------onPrepareStatement:{}", sql);
//                                        String replaceStr = alias + "." + map.get("db_field");
//                                        int fieldIndex = sql.indexOf(replaceStr, strEndIndex);
////                                        logger.info("------------fieldIndex:{},{}", fieldIndex, alias + "." + map.get("db_field"));
//
//                                        int orderByIndex = sql.indexOf("order by");
//
//                                        if (fieldIndex != -1) {
//                                            if ((orderByIndex != -1 && fieldIndex < orderByIndex) || orderByIndex == -1) {
//                                                sql = sql.substring(0, fieldIndex) + "CAST(AES_DECRYPT(from_base64(" + alias + "." + map.get("db_field") + "),\"" + EncryptOptionConfiguration.key + "\" ) AS char) " + sql.substring(fieldIndex + replaceStr.length());
//                                            }
//
//                                        }
//                                    }
////                                    if (sql.substring(strStartIndex, strEndIndex).length() < startStr.length()) { //无别名
////                                        String replaceStr = map.get("db_field");
////                                        int fieldIndex = sql.indexOf(replaceStr, strEndIndex);
////                                        logger.info("------------fieldIndex:{},{}", fieldIndex, map.get("db_field"));
////
////                                        int orderByIndex = sql.indexOf("order by");
////
////                                        if (fieldIndex != -1) {
////                                            if ((orderByIndex != -1 && fieldIndex < orderByIndex) || orderByIndex == -1) {
////                                                sql = sql.substring(0, fieldIndex) + "CAST(AES_DECRYPT(from_base64(" + map.get("db_field") + "),\"" + EncryptOptionConfiguration.key + "\" ) AS char) " + sql.substring(fieldIndex + replaceStr.length());
////                                            }
////
////                                        }
////                                    } else { //有别名
//////                                        String alias = sql.substring(strStartIndex, strEndIndex).substring(startStr.length());
//////                                        logger.info("---------------alias:{}", alias);
////                                        logger.info("-----------------------------onPrepareStatement:{}", sql);
////                                        String replaceStr = alias + "." + map.get("db_field");
////                                        int fieldIndex = sql.indexOf(replaceStr, strEndIndex);
////                                        logger.info("------------fieldIndex:{},{}", fieldIndex, alias + "." + map.get("db_field"));
////
////                                        int orderByIndex = sql.indexOf("order by");
////
////                                        if (fieldIndex != -1) {
////                                            if ((orderByIndex != -1 && fieldIndex < orderByIndex) || orderByIndex == -1) {
////                                                sql = sql.substring(0, fieldIndex) + "CAST(AES_DECRYPT(from_base64(" + alias + "." + map.get("db_field") + "),\"" + EncryptOptionConfiguration.key + "\" ) AS char) " + sql.substring(fieldIndex + replaceStr.length());
////                                            }
////
////                                        }
////                                    }
//                                }
//                            }
//
//
////                            logger.info("-----------------------------onPrepareStatement2:{}", sql);
//                        }
//                    }
//                }
//            }
//
//        }
//        return super.onPrepareStatement(sql);
//    }
//
//
//    public String onPrepareStatementOld(String sql){
//        //只处理查询语句
//        String regex = "^select";
//        Pattern pattern = Pattern.compile(regex);
//        Matcher matcher = pattern.matcher(sql);
//        if (matcher.find()) {
//            //只处理带查询条件的语句（where）
//            regex = "where";
//            pattern = Pattern.compile(regex);
//            matcher = pattern.matcher(sql);
//            if (matcher.find()) {
//                List<Map<String,String>> fieldsList = EncryptOptionConfiguration.fields;
//                logger.info("---------------fieldsList:{}",fieldsList);
//                for(Map<String,String> map :fieldsList){
//                    //只处理加密平台配置的表跟字段
//                    regex = map.get("table");
//                    pattern = Pattern.compile(regex);
//                    matcher = pattern.matcher(sql);
//                    if (matcher.find()) {
//                        regex = map.get("db_field");
//                        pattern = Pattern.compile(regex);
//                        matcher = pattern.matcher(sql);
//                        if (matcher.find()) {
//                            //获取表的别名
//                            String startStr = "from " + map.get("table") + " ";
//                            int strStartIndex = sql.indexOf(startStr);
//                            if(strStartIndex != -1) {
//                                int strEndIndex = sql.indexOf(" where");
//                                String alias = sql.substring(strStartIndex, strEndIndex).substring(startStr.length());
//                                logger.info("---------------alias:{}", alias);
//                                logger.info("-----------------------------onPrepareStatement:{}", sql);
//                                String replaceStr = alias + "." + map.get("db_field");
//                                int fieldIndex = sql.indexOf(replaceStr, strEndIndex);
//                                logger.info("------------fieldIndex:{},{}", fieldIndex, alias + "." + map.get("db_field"));
//
//                                int orderByIndex = sql.indexOf("order by");
//
//                                if (fieldIndex != -1) {
//                                    if ((orderByIndex != -1 && fieldIndex < orderByIndex) || orderByIndex == -1) {
//                                        sql = sql.substring(0, fieldIndex) + "CAST(AES_DECRYPT(from_base64(" + alias + "." + map.get("db_field") + "),\"" + EncryptOptionConfiguration.key + "\" ) AS char) " + sql.substring(fieldIndex + replaceStr.length());
//                                    }
//                                }
//                            }
//                            logger.info("-----------------------------onPrepareStatement2:{}",sql);
//                        }
//                    }
//                }
//            }
//
//        }
//        return super.onPrepareStatement(sql);
//    }
//
//
//    /**
//     * 更新时调用
//     *
//     * @param entity        实体类
//     * @param id            主键
//     * @param currentState  当前实体类对应的值
//     * @param previousState 修改前实体类对应的值
//     * @param propertyNames 字段名
//     * @param types         实体类每个属性类型对应hibernate的类型
//     * @return true | false true才会修改数据
//     */
//    @Override
//    public boolean onFlushDirty(Object entity, Serializable id, Object[] currentState, Object[] previousState, String[] propertyNames, Type[] types) {
//        Object[] newState = dealField(entity, currentState, propertyNames, "onFlushDirty");
//        return super.onFlushDirty(entity, id, newState, previousState, propertyNames, types);
//    }
//
//    /**
//     * 加载时调用
//     *
//     * @param entity        实体类
//     * @param id            主键
//     * @param state         实体类对应的值
//     * @param propertyNames 字段名
//     * @param types         实体类每个属性类型对应hibernate的类型
//     * @return true | false true才会修改数据
//     */
//    @Override
//    public boolean onLoad(Object entity, Serializable id, Object[] state, String[] propertyNames, Type[] types) {
//        Object[] newState = dealField(entity, state, propertyNames, "onLoad");
////        logger.info("--------------entity:{}", JSON.toJSONString(entity.getClass().getName()));
//        return super.onLoad(entity, id, newState, propertyNames, types);
//    }
//
//    /**
//     * 保存时调用
//     *
//     * @param entity        实体类
//     * @param id            主键
//     * @param state         实体类对应的值
//     * @param propertyNames 字段名
//     * @param types         实体类每个属性类型对应hibernate的类型
//     * @return true | false true才会修改数据
//     */
//    @Override
//    public boolean onSave(Object entity, Serializable id, Object[] state, String[] propertyNames, Type[] types) {
//        Object[] newState = dealField(entity, state, propertyNames, "onSave");
//        return super.onSave(entity, id, newState, propertyNames, types);
//    }
//
//
//    /**
//     * 处理字段对应的数据
//     *
//     * @param entity        实体类
//     * @param state         数据
//     * @param propertyNames 字段名称
//     * @return 解密后的字段名称
//     */
//    private Object[] dealField(Object entity, Object[] state, String[] propertyNames, String type) {
//        List<String> annotationFields = getAnnotationField(entity);
////        if(annotationFields.size() > 0 ){
////            logger.info("调用方法：{}, 需要加密的字段：{}", type, annotationFields);
////            logger.info("---------propertyNames:{}，{}",JSON.toJSONString(propertyNames),JSON.toJSONString(state));
////        }
//
//        // 遍历字段名和加解密字段名
//        for (String aField : annotationFields) {
//            for (int i = 0; i < propertyNames.length; i++) {
////                logger.info("------------------ababa:{}，{}",aField,propertyNames[i]);
//                if (!StringUtils.equals(aField,propertyNames[i])) {
//                    continue;
//                }
////                logger.info("------------------state[i]:{}，{}",state[i]);
//                // 如果字段名和加解密字段名对应且不为null或空
//                if (state[i] == null || Objects.equals(state[i].toString(), "")) {
//                    continue;
//                }
////                logger.info("------------------state[i] 2:{}，{}",state[i]);
//                if ("onSave".equals(type) || "onFlushDirty".equals(type)) {
////                    logger.info("当前字段：{}, 加密前：{}", aField, state[i]);
//                    try{
//                        state[i] = AesUtils.encrypt2(state[i].toString(),EncryptOptionConfiguration.key);
//                    }catch (Exception e){
//
//                    }
////                    logger.info("当前字段：{}, 加密后：{}", aField, state[i]);
//                } else if ("onLoad".equals(type)) {
////                    logger.info("当前字段：{}, 解密前2：{}", aField, state[i]);
//                    try{
//                        state[i] = AesUtils.decrypt2(state[i].toString(),EncryptOptionConfiguration.key);
//                    }catch (Exception e){
//
//                    }
////                    logger.info("当前字段：{}, 解密后2：{}", aField, state[i]);
//                }
//            }
//        }
//        return state;
//    }
//
//
//    /**
//     * 获取实体类中带有注解EncryptField的变量名
//     *
//     * @param entity 实体类
//     * @return 需要加解密的字段
//     */
//    private List<String> getAnnotationField(Object entity) {
//        List<String> fields = new ArrayList<>();
//
//        List<Map<String,String>> fieldsList = EncryptOptionConfiguration.fields;
//
////        logger.info("-------------fieldsList:{}", JSON.toJSONString(fieldsList));
//
//        for(Map<String,String> temp:fieldsList){
////            logger.info("-------------2222:{}，{}",entity.getClass().getTypeName(),temp.get("entityName"));
//            if(StringUtils.equals(entity.getClass().getTypeName(), temp.get("entityName"))){
//                fields.add(temp.get("field"));
////                logger.info("-------------2222:{}，{}",JSON.toJSONString(temp));
//            }
//        }
//
////        logger.info("-------------fields:{}", JSON.toJSONString(fields));
//        return fields;
//    }
//
//}
//
