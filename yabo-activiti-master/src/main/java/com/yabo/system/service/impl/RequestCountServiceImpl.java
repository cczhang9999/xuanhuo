package com.yabo.system.service.impl;

import com.yabo.base.service.impl.BaseServiceImpl;
import com.yabo.configuration.RequestStatisticsConfig;
import com.yabo.domainsPool.listener.JenkinsBuildResultTask;
import com.yabo.system.entity.RequestCountEntity;
import com.yabo.system.entity.RoleGroupEntity;
import com.yabo.system.repository.RequestCountRepository;
import com.yabo.system.service.RequestCountService;
import com.yabo.util.ApplicationContextUtil;
import com.yabo.util.RedisLock;
import com.yabo.util.RedisUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;

import java.util.*;

@Slf4j
@Service
public class RequestCountServiceImpl extends BaseServiceImpl<RequestCountEntity> implements RequestCountService {

    private static final String requestStatistics = "requestStatistics";

    private static final String requestStatisticsLock = "request_statistics_lock";


    @Autowired
    private RequestStatisticsConfig requestStatisticsConfig;

    @Autowired
    private RequestCountRepository requestCountRepository;

    @Autowired
    private RedisUtils redisUtils;

    @Override
    public void saveMessage() {
        log.info("----------接口调用统计数据入库启动---------");
        Map<String, Integer> dataMap = new HashMap<>();
        List<RequestCountEntity> list = new ArrayList<>();
        Set<ZSetOperations.TypedTuple<Object>> zSetWithScores = redisUtils.zRangeWithScores(requestStatistics, 0, -1);

        //尝试取锁
        String lockKey = requestStatisticsLock;
        RedisLock redisLock = ApplicationContextUtil.getObject(RedisLock.class);
        boolean lock = redisLock.tryLock(lockKey, "1");
        if (!lock) {
            log.info("request_statistics_lock  已被获取！！");
            return;
        }

        try {

            // 遍历并打印每个元素及其分数
            for (ZSetOperations.TypedTuple<Object> tuple : zSetWithScores) {
                String key = tuple.getValue().toString();// 获取元素
                int count = tuple.getScore().intValue(); // 获取分数
                String newKey = replaceNumbers(key);
                //  将list集合中已经存在的取出，value相加
                Integer val = dataMap.get(newKey);
                if (val != null) {
                    dataMap.put(newKey, val + count);
                } else {
                    dataMap.put(newKey, count);
                }
            }
            for (Map.Entry<String, Integer> entry : dataMap.entrySet()) {
                String key = entry.getKey();
                int value = Integer.parseInt(entry.getValue().toString());
                RequestCountEntity requestCountEntity = new RequestCountEntity();
                requestCountEntity.setRequest(key);
                requestCountEntity.setCount(value);
                requestCountEntity.setCreateTime(new Date());
                list.add(requestCountEntity);
            }
            if (!list.isEmpty()) {
                requestCountRepository.saveAll(list);
                redisUtils.delete(requestStatistics);
                log.info("----------数据清除完成---------");
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            //解锁
            redisLock.releaseLock(lockKey, "1");
        }




//        Map<String, Object> map = redisUtils.getKeyAll(requestStatistics);
//        Map<String, Integer> dataMap = new HashMap<>();
//
//        List<RequestCountEntity> list = new ArrayList<>();
//
//        for (Map.Entry<String, Object> entry : map.entrySet()) {
//            //  获取接口 并 处理包含数字的字段用*替代
//            String key = entry.getKey();
//            int value = Integer.parseInt(entry.getValue().toString());
//            String newKey = replaceNumbers(key);
//            //  将list集合中已经存在的取出，value相加
//            Integer val = dataMap.get(newKey);
//            if (val != null){
//                dataMap.put(newKey,val + value);
//            }else {
//                dataMap.put(newKey, value);
//            }
//        }


    }

    @Override
    public List<String> getExtraUri() {
        List<String> uriAll = requestStatisticsConfig.getUri();
//        System.out.println(uriAll.size());

        List<String> uri = requestCountRepository.getUri();
//        System.out.println(uri.size());

        // 计算 A - B 的差集
        List<String> difference = new ArrayList<>(uriAll); // 复制 A 集合
        difference.removeAll(uri);
        return difference;
//        System.out.println(difference.size());
//        System.out.println(difference);
    }


    public static String replaceNumbers(String input) {
        // 将字符串按 / 分割
        String[] parts = input.split("/");

        // 使用 StringBuilder 来构建最终的结果
        StringBuilder result = new StringBuilder();

        for (String part : parts) {

            if (part != null && !part.isEmpty()) {
                // 判断是非包含数字
                if (containsDigit(part) || part.equals("undefined")) {
                    part = "*";
                }
                // 添加到结果中
                result.append("/").append(part);
            }

        }

        return result.toString(); // 返回结果
    }

    /**
     * 判断是非包含数字
     *
     * @param str
     * @return
     */
    public static boolean containsDigit(String str) {
        // 使用正则表达式匹配数字
        return str.matches(".*\\d.*");
    }
}
