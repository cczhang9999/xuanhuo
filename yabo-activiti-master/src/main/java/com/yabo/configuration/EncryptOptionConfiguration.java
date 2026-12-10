//package com.yabo.configuration;
//
//
//import com.alibaba.fastjson.JSON;
//import com.alibaba.fastjson.JSONArray;
//import com.alibaba.fastjson.JSONObject;
//import com.yabo.util.CMDBUtil;
//
//import org.apache.commons.lang3.StringUtils;
//import org.hibernate.metamodel.internal.MetamodelImpl;
//import org.hibernate.persister.entity.EntityPersister;
//import org.hibernate.persister.entity.SingleTableEntityPersister;
//import org.hibernate.persister.walking.spi.AttributeDefinition;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.context.annotation.Configuration;
//import javax.annotation.PostConstruct;
//import javax.persistence.EntityManager;
//import javax.persistence.EntityManagerFactory;
//import javax.persistence.PersistenceContext;
//
//import java.util.ArrayList;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//
//
//@Configuration
//public class EncryptOptionConfiguration  {
//
//    private Logger logger = LoggerFactory.getLogger(this.getClass());
//
//    public static List<Map<String, String>> fields = new ArrayList<>();
//    public static String  key = "";
//
//    @PersistenceContext
//    EntityManager entityManager;
//
//    @PostConstruct
//    public void init() {
//        Map<String,String> requestMap = new HashMap<>();
//        requestMap.put("system","xops-activiti");
//        requestMap.put("uid","uid-activiti-Gjdi8L1");
//        try{
//            String result = CMDBUtil.postApiValueWithoutToken("cipher","/private/keys",requestMap);
//            logger.info("----------EncryptOptionConfiguration result {}",result);
//            JSONObject jsonObject = JSON.parseObject(result);
//            int code = (Integer) jsonObject.get("code");
//            logger.info("--------------------------EncryptOptionConfiguration fields111:{}",JSON.toJSONString(fields));
//            if (code == 200) {
//                JSONObject resultObject = JSON.parseObject(jsonObject.getString("result"));
//                JSONArray dbObject = JSON.parseArray(resultObject.getString("db"));
//                JSONArray appArray = JSON.parseArray(resultObject.getString("app"));
//                JSONObject appObject = JSON.parseObject(appArray.get(0).toString());
//                if(appObject.getString("data").length() > 16){
//                    key = appObject.getString("data").substring(0,16);
//                } else{
//                    key = appObject.getString("data");
//                }
//
//                for(Object data:dbObject){
//                    Map<String,String> tmpMap = new HashMap<>();
//                    JSONObject dataObject = JSON.parseObject(data.toString());
//                    tmpMap.put("table", dataObject.getString("table"));
//                    tmpMap.put("field",dataObject.getString("field"));
//                    tmpMap.put("db_field",dataObject.getString("field"));
//                    tmpMap.put("algorithm", dataObject.getString("algorithm"));
//                    tmpMap.put("hash_str",dataObject.getString("hash_str"));
//                    fields.add(tmpMap);
//                }
//            }
//            logger.info("--------------------------fields2222:{}",JSON.toJSONString(fields));
//            EntityManagerFactory entityManagerFactory = entityManager.getEntityManagerFactory();
//            MetamodelImpl metaData = (MetamodelImpl) entityManagerFactory.getMetamodel();
//            Map<String, EntityPersister> persisterMap = metaData.entityPersisters();
//
//            for(Map.Entry<String,EntityPersister> entity : persisterMap.entrySet()){
//                Class targetClass = entity.getValue().getMappedClass();
//                SingleTableEntityPersister persister = (SingleTableEntityPersister)entity.getValue();
//                Iterable<AttributeDefinition> attributes = persister.getAttributes();
//                String entityName = targetClass.getName();//Entity的名称
//                String tableName = persister.getTableName();//Entity对应的表的英文名
//
//
//                //属性
//                for(AttributeDefinition attr : attributes){
//                    String propertyName = attr.getName(); //在entity中的属性名称
//                    String[] columnName = persister.getPropertyColumnNames(propertyName); //对应数据库表中的字段名
//                    for(Map<String, String> fieldMap:fields){
//                        if(StringUtils.equals(tableName,fieldMap.get("table")) && StringUtils.equals(columnName[0],fieldMap.get("field"))){
//                            fieldMap.put("entityName",entityName);
//                            fieldMap.put("field",propertyName);
//                        }
//                    }
//                }
//
//            }
//        } catch (Exception e){
//            e.printStackTrace();
//        }
//        logger.info("--------------------------EncryptOptionConfiguration fields3333:{}",JSON.toJSONString(fields));
//    }
//}
