//package com.yabo.schedule;
//
//
//import com.alibaba.fastjson.JSON;
//import com.alibaba.fastjson.JSONArray;
//import com.alibaba.fastjson.JSONObject;
//import com.yabo.configuration.EncryptOptionConfiguration;
//import com.yabo.system.entity.EncryptRecordsEntity;
//import com.yabo.system.service.EncryptRecordsService;
//import com.yabo.util.AesUtils;
//import com.yabo.util.CMDBUtil;
//import com.yabo.util.DateFormateUtil;
//import org.apache.commons.lang3.StringUtils;
//import org.hibernate.metamodel.internal.MetamodelImpl;
//import org.hibernate.persister.entity.EntityPersister;
//import org.hibernate.persister.entity.SingleTableEntityPersister;
//import org.hibernate.persister.walking.spi.AttributeDefinition;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.beans.factory.annotation.Autowired;
//
//import org.springframework.data.jpa.repository.Modifying;
//import org.springframework.data.redis.core.StringRedisTemplate;
//import org.springframework.scheduling.annotation.Scheduled;
//import org.springframework.stereotype.Component;
//import javax.persistence.EntityManager;
//import javax.persistence.EntityManagerFactory;
//import javax.persistence.PersistenceContext;
//
//import javax.transaction.Transactional;
//
//import java.time.Duration;
//import java.util.*;
//
//
//@Component
//public class FieldsDynamicEncryptAndDecryptTask {
//    private Logger logger = LoggerFactory.getLogger(this.getClass());
//    public static String  key = "";
//    @PersistenceContext
//    EntityManager entityManager;
//
//
//
//    @Autowired
//    EncryptRecordsService encryptRecordsService;
//
//    @Autowired
//    StringRedisTemplate stringRedisTemplate;
//
//
//    //历史数据加密(2分钟跑一次)
//    @Scheduled(cron = "0 0/2 * * * *")
//    @Transactional
//    @Modifying
//    public void executeHistoryDataEncrypt() throws ClassNotFoundException, IllegalAccessException, InstantiationException {
//        //redis加锁
//        String redisKey = "win_history_data_encrypt";
//        String redisData = stringRedisTemplate.opsForValue().get(redisKey);
//        if(null != redisData){ //已经加上锁了
//            logger.info("-----------------历史数据加密已被加锁，放弃执行。redisData：{}",redisData);
//        } else {
//            stringRedisTemplate.opsForValue().set(redisKey, "locked", Duration.ofSeconds(30));
//
//            List<Map<String, String>> fieldsList = EncryptOptionConfiguration.fields;
//            List<String> list = new ArrayList<>();
//            Map<String, List<String>> dbFieldMap = new HashMap<>();
//
//            Map<String, List<String>> fieldMap = new HashMap<>();
//
//            Map<String, String> sqlMap = new HashMap<>();
//
//            for (Map<String, String> map : fieldsList) {
//                List<String> tempList;
//                if (null == dbFieldMap.get(map.get("table"))) {
//                    tempList = new ArrayList<>();
//                } else {
//                    tempList = dbFieldMap.get(map.get("table"));
//                }
//
//                if (!tempList.contains(map.get("db_field") + "," + map.get("field"))) {
//                    tempList.add(map.get("db_field") + "," + map.get("field"));
//                }
//
//                dbFieldMap.put(map.get("table"), tempList);
//
//                List<String> tempList2;
//                if (null == fieldMap.get(map.get("table"))) {
//                    tempList2 = new ArrayList<>();
//                } else {
//                    tempList2 = fieldMap.get(map.get("table"));
//                }
//
//                if (!tempList.contains(map.get("field"))) {
//                    tempList2.add(map.get("field"));
//                }
//
//                fieldMap.put(map.get("table"), tempList2);
//
//            }
//
//            for (Map.Entry<String, List<String>> entityList : dbFieldMap.entrySet()) {
//                int index = 0;
//                String sql = "update " + entityList.getKey() + " set ";
//                for (String entity : entityList.getValue()) {
//                    String[] entityArr = entity.split(",");
//                    index++;
//                    if (index > 1) {
//                        sql += " , ";
//                    }
//                    sql += entityArr[0] + " = \"" + entityArr[1] + "\"";
//                }
//                sqlMap.put(entityList.getKey(), sql);
//            }
//            logger.info("-----sqlMap:{}", sqlMap);
//
//            for (Map.Entry<String, String> tempSql : sqlMap.entrySet()) {
//                for (Map<String, String> map : fieldsList) {
//                    if (StringUtils.equals(tempSql.getKey(), map.get("table"))) {
//                        Class<?> clazz = Class.forName(map.get("entityName")).newInstance().getClass();
//                        String selectSql = "select * from " + tempSql.getKey() + " as s WHERE s.id NOT IN(SELECT data_id FROM  encrypt_records WHERE data_table = \"" + map.get("table") + "\") limit 2000 ";
//                        List<Object> resultList = entityManager.createNativeQuery(selectSql, clazz).getResultList();
//                        if (resultList.size() == 0) {
//                            logger.info("------------" + map.get("table") + " 数据加密完成:{}");
//                        }
//                        List<String> fieldList = fieldMap.get(map.get("table"));
//                        for (Object obj : resultList) {
//                            Map<String, String> selectMap = JSON.parseObject(JSON.toJSONString(obj), Map.class);
//                            String updateSql = tempSql.getValue();
//                            for (String field : fieldList) {
//                                //加密(先解密，再加密)
//                                String encryptField = AesUtils.encrypt2(AesUtils.decrypt2(selectMap.get(field), EncryptOptionConfiguration.key), EncryptOptionConfiguration.key);
//                                updateSql = updateSql.replace("\"" + field + "\"", "\"" + encryptField + "\"");
//                            }
//                            updateSql += " where id = \"" + selectMap.get("id") + "\"  ";
//                            try {
//                                entityManager.createNativeQuery(updateSql).executeUpdate();
//                                //记录已加密的数据到 encrypt_records 表
//                                EncryptRecordsEntity encryptRecordsEntity = new EncryptRecordsEntity();
//                                encryptRecordsEntity.setDataTable(map.get("table"));
//                                encryptRecordsEntity.setDataId(selectMap.get("id"));
//                                encryptRecordsEntity.setCreateTime(DateFormateUtil.getTime());
//                                encryptRecordsService.save(encryptRecordsEntity);
//
//                            } catch (Exception e) {
//                                e.printStackTrace();
//                            }
//
//                        }
//                        break;
//                    }
//                }
//
//            }
//        }
//    }
//
//
//    //30秒执行一次,获取加密平台配置
////    @Scheduled(cron = "0/30 * * * * *")
//    public void execute() {
//        try {
//            //redis加锁
//            String redisKey = "win_get_encrypt_table_field";
//            String redisData = stringRedisTemplate.opsForValue().get(redisKey);
//            if(null != redisData){ //已经加上锁了
//                logger.info("-----------------历史数据加密已被加锁，放弃执行。redisData：{}",redisData);
//            } else {
//                stringRedisTemplate.opsForValue().set(redisKey, "locked", Duration.ofSeconds(5));
//
//                List<Map<String, String>> fields = new ArrayList<>();
//                Map<String, String> requestMap = new HashMap<>();
//                requestMap.put("system", "xops-activiti");
//                requestMap.put("uid", "uid-activiti-Gjdi8L1");
//                String result = CMDBUtil.postApiValueWithoutToken("cipher", "/private/keys", requestMap);
//                logger.info("----------result {}", result);
//                JSONObject jsonObject = JSON.parseObject(result);
//                int code = (Integer) jsonObject.get("code");
//                if (code == 200) {
//                    JSONObject resultObject = JSON.parseObject(jsonObject.getString("result"));
//                    JSONArray dbObject = JSON.parseArray(resultObject.getString("db"));
//                    JSONArray appArray = JSON.parseArray(resultObject.getString("app"));
//                    JSONObject appObject = JSON.parseObject(appArray.get(0).toString());
//                    if (appObject.getString("data").length() > 16) {
//                        key = appObject.getString("data").substring(0, 16);
//                    } else {
//                        key = appObject.getString("data");
//                    }
//                    for (Object data : dbObject) {
//                        Map<String, String> tmpMap = new HashMap<>();
//                        JSONObject dataObject = JSON.parseObject(data.toString());
//                        tmpMap.put("table", dataObject.getString("table"));
//                        tmpMap.put("field", dataObject.getString("field"));
//                        tmpMap.put("db_field", dataObject.getString("field"));
//                        tmpMap.put("algorithm", dataObject.getString("algorithm"));
//                        tmpMap.put("hash_str", dataObject.getString("hash_str"));
//                        fields.add(tmpMap);
//                    }
//                }
//
//                EntityManagerFactory entityManagerFactory = entityManager.getEntityManagerFactory();
//                MetamodelImpl metaData = (MetamodelImpl) entityManagerFactory.getMetamodel();
//                Map<String, EntityPersister> persisterMap = metaData.entityPersisters();
//
//                for (Map.Entry<String, EntityPersister> entity : persisterMap.entrySet()) {
//                    Class targetClass = entity.getValue().getMappedClass();
//                    SingleTableEntityPersister persister = (SingleTableEntityPersister) entity.getValue();
//                    Iterable<AttributeDefinition> attributes = persister.getAttributes();
//                    String entityName = targetClass.getName();//Entity的名称
//                    String tableName = persister.getTableName();//Entity对应的表的英文名
//
//
//                    //属性
//                    for (AttributeDefinition attr : attributes) {
//                        String propertyName = attr.getName(); //在entity中的属性名称
//                        String[] columnName = persister.getPropertyColumnNames(propertyName); //对应数据库表中的字段名
//
//                        for (Map<String, String> fieldMap : fields) {
//                            if (StringUtils.equals(tableName, fieldMap.get("table")) && StringUtils.equals(columnName[0], fieldMap.get("field"))) {
//                                fieldMap.put("entityName", entityName);
//                                fieldMap.put("field", propertyName);
//                            }
//                        }
//                    }
//                }
//                EncryptOptionConfiguration.key = key;
//                EncryptOptionConfiguration.fields = fields;
//                logger.info("-------------EncryptOptionConfiguration.fields:{}", JSON.toJSONString(EncryptOptionConfiguration.fields));
//            }
//
//        }catch(Exception e) {
//            logger.info("---------------------FieldsDynamicEncryptAndDecryptTask 执行报错：{}",e.getMessage());
//            e.printStackTrace();
//        }
//    }
//
//
//
//
//}
//
