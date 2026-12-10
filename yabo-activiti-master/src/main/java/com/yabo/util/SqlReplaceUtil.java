//package com.yabo.util;
//
//import com.yabo.configuration.EncryptOptionConfiguration;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//
//import java.util.List;
//import java.util.Map;
//import java.util.regex.Matcher;
//import java.util.regex.Pattern;
//
//public class SqlReplaceUtil {
//
//    private static final Logger logger = LoggerFactory.getLogger(Admin301Util.class);
//
//
//    public static String getSql(String sql) {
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
////                logger.info("---------------fieldsList:{}", fieldsList);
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
//                            if(strStartIndex != -1) {
//                                int strEndIndex = sql.indexOf(" where",strStartIndex);
////                                logger.info("---------------startStr:{},{},{},{}", startStr,strStartIndex,strEndIndex,sql.substring(strStartIndex, strEndIndex));
//                                if(sql.substring(strStartIndex, strEndIndex).length() < startStr.length()) { //无别名
//                                    String replaceStr = map.get("db_field");
//                                    int fieldIndex = sql.indexOf(replaceStr, strEndIndex);
////                                    logger.info("------------fieldIndex:{},{}", fieldIndex, map.get("db_field"));
//
//                                    int orderByIndex = sql.indexOf("order by");
//
//                                    if (fieldIndex != -1) {
//                                        if ((orderByIndex != -1 && fieldIndex < orderByIndex) || orderByIndex == -1) {
//                                            sql = sql.substring(0, fieldIndex) + "CAST(AES_DECRYPT(from_base64(" + map.get("db_field") + "),\"" + EncryptOptionConfiguration.key + "\" ) AS char) " + sql.substring(fieldIndex + replaceStr.length());
//                                        }
//
//                                    }
//                                } else { //有别名
//                                    String alias = sql.substring(strStartIndex, strEndIndex).substring(startStr.length());
////                                    logger.info("---------------alias:{}", alias);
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
//
//                            } else { //联表
//
//                                startStr = "join " + map.get("table") + " ";
//                                strStartIndex = sql.indexOf(startStr);
//                                if(strStartIndex != -1) {
//                                    int strEndIndex = sql.indexOf(" on");
//                                    if(sql.substring(strStartIndex, strEndIndex).length() < startStr.length()) { //无别名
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
//                                    } else { //有别名
//                                        String alias = sql.substring(strStartIndex, strEndIndex).substring(startStr.length());
////                                        logger.info("---------------alias:{}", alias);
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
//                                }
//                            }
//
//
////                            logger.info("-----------------------------onPrepareStatement2:{}", sql);
//                        }
//                    }
//                }
//            }
//        }
//        return sql;
//    }
//}
