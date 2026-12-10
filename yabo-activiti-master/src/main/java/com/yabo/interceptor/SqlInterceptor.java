//package com.yabo.interceptor;
//import com.yabo.configuration.EncryptOptionConfiguration;
//import org.apache.commons.lang3.StringUtils;
//import org.hibernate.resource.jdbc.spi.StatementInspector;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//
//import java.util.List;
//import java.util.Map;
//import java.util.regex.Matcher;
//import java.util.regex.Pattern;
//
//public class SqlInterceptor implements StatementInspector {
//
//    private final static Logger logger = LoggerFactory.getLogger(SqlInterceptor.class);
//
//    //处理自定义的sql
//    @Override
//    public String inspect(String sql) {
//        sql = sql.replaceAll("\\s+"," ");
////        String regex = "_\\.";
////        Pattern pattern = Pattern.compile(regex);
////        Matcher matcher = pattern.matcher(sql.toLowerCase());
////        if (!matcher.find()) {
//
//            //只处理查询语句
//            String regex = "^select";
//            Pattern pattern = Pattern.compile(regex);
//            Matcher matcher = pattern.matcher(sql.toLowerCase());
//            if (matcher.find()) {
//                //只处理带查询条件的语句（where）
//                regex = "where";
//                pattern = Pattern.compile(regex);
//                matcher = pattern.matcher(sql.toLowerCase());
//                if (matcher.find()) {
//                    List<Map<String, String>> fieldsList = EncryptOptionConfiguration.fields;
//                    for (Map<String, String> map : fieldsList) {
//                        //只处理加密平台配置的表跟字段
//                        regex = map.get("table");
//                        pattern = Pattern.compile(regex);
//                        matcher = pattern.matcher(sql);
//                        if (matcher.find()) {
//                            regex = map.get("db_field");
//                            pattern = Pattern.compile(regex);
//                            matcher = pattern.matcher(sql);
//                            if (matcher.find()) {
//                                //获取表的别名
//                                String startStr = "from " + map.get("table") + " ";
//                                int strStartIndex = sql.toLowerCase().indexOf(startStr);
//                                if (strStartIndex != -1) {
//                                    int strEndIndex = sql.indexOf(" ", strStartIndex + startStr.length());
//                                    String alias = sql.substring(strStartIndex, strEndIndex).substring(startStr.length());
//                                    if (StringUtils.equals("inner", alias) || StringUtils.equals("left", alias) || StringUtils.equals("right", alias) || StringUtils.equals("where", alias)) { //没有别名
//                                        sql = sql.replaceAll("\\b" + map.get("db_field") + "\\b", "CAST(AES_DECRYPT(from_base64(" + map.get("db_field") + "),\"" + EncryptOptionConfiguration.key + "\" ) AS char) as " + map.get("db_field"));
//
//                                    } else {
//                                        sql = sql.replaceAll("\\b" + alias + "." + map.get("db_field") + "\\b", "CAST(AES_DECRYPT(from_base64(" + alias + "." + map.get("db_field") + "),\"" + EncryptOptionConfiguration.key + "\" ) AS char)  as " + map.get("db_field"));
//                                    }
//
//                                } else { //联表
//                                    startStr = "join " + map.get("table") + " ";
//                                    strStartIndex = sql.toLowerCase().indexOf(startStr);
//                                    if (strStartIndex != -1) {
//                                        int strEndIndex = sql.indexOf(" ", strStartIndex + startStr.length());
//                                        String alias = sql.substring(strStartIndex, strEndIndex).substring(startStr.length());
//                                        if (StringUtils.equals("inner", alias) || StringUtils.equals("left", alias) || StringUtils.equals("right", alias) || StringUtils.equals("where", alias)) { //没有别名
//                                            sql = sql.replaceAll("\\b" + map.get("db_field") + "\\b", "CAST(AES_DECRYPT(from_base64(" + map.get("db_field") + "),\"" + EncryptOptionConfiguration.key + "\" ) AS char) as " + map.get("db_field"));
//                                        } else {
//                                            sql = sql.replaceAll("\\b" + alias + "." + map.get("db_field") + "\\b", "CAST(AES_DECRYPT(from_base64(" + alias + "." + map.get("db_field") + "),\"" + EncryptOptionConfiguration.key + "\" ) AS char) as " + map.get("db_field"));
//                                        }
//                                    }
//                                }
//                                //去掉多余的别名
//                                sql = sql.replaceAll("as " + map.get("db_field") + "\\s*=", "=");
//                                sql = sql.replaceAll("as " + map.get("db_field") + "\\s*like", " like");
//                                sql = sql.replaceAll("as " + map.get("db_field") + "\\s*as", "as");
//                                sql = sql.replaceAll("as " + map.get("db_field") + " LEFT", " LEFT");
//                            }
//                        }
//                    }
//                }
//
//            }
////        }
//        //logger.info("------------------sql:{}",sql);
//        return sql;
//
//
//    }
//}
