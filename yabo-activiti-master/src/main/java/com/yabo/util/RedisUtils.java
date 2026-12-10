package com.yabo.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.BoundListOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;


/**
 * redis
 * @author piking
 *
 */
@SuppressWarnings({"rawtypes","unchecked"})
@Component
public class RedisUtils {



    @Autowired
    private RedisTemplate redisTemplate;



    /**
     * 缓存基本的对象，Integer、String、实体类等
     *
     * @param key 缓存的键值
     * @param value 缓存的值
     * @return 缓存的对象
     */

    public <T> void setObject(final String key, T value, final long timeout) {
        redisTemplate.opsForValue().set(key, value);
        if (timeout > 0) {
            expire(key, timeout);
        }
    }

    /**
     * 获得缓存的基本对象。
     *
     * @param key 缓存键值
     * @return 缓存键值对应的数据
     */
    public <T> T getObject(final String key) {
        Object value = redisTemplate.opsForValue().get(key);
        if (null == value) {
            return null;
        }
        return (T) value;
    }

    /**
     * 缓存List数据
     *
     * @param key  缓存的键值
     * @param dataList 待缓存的List数据
     * @param timeout 过期时间
     * @return 缓存的对象
     */

    public <T> void setList(final String key, List<T> dataList, long timeout) {
        if (dataList!=null && dataList.size()>0) {
            redisTemplate.opsForList().rightPushAll(key, dataList);
            if (timeout > 0) {
                expire(key, timeout);
            }
        }
    }

    /**
     * 获得缓存的list对象
     *
     * @param key 缓存的键值
     * @return 缓存键值对应的数据
     */

    public <T> List<T> getList(final String key) {
        if (!this.hasKey(key)) {
            return null;
        }
        BoundListOperations<String, Object> listOperation = redisTemplate.boundListOps(key);
        if (null == listOperation) {
            return null;
        }
        return (List<T>) listOperation.range(0, -1);

    }


    /*--------------------------------other-----------------------------------*/


    /**
     * 	递增(数字值增加多少)
     * @param key   键
     * @param number 要增加几(大于0)
     * @return
     */
    public long incr(String key, long number) {
        if (number < 0) {
            throw new RuntimeException("递增因子必须大于0");
        }
        return redisTemplate.opsForValue().increment(key, number);
    }

    /**
     * 	递减(数字值减少多少)
     * @param key   键
     * @param number 要减少几(小于0)
     * @return
     */
    public long decr(String key, long number) {
        if (number < 0) {
            throw new RuntimeException("递减因子必须大于0");
        }
        return redisTemplate.opsForValue().increment(key, -number);
    }



    /**
     * 	检查缓存的键值是否存在
     * @param key 缓存的键值
     * @return Boolean
     */
    public Boolean hasKey(final String key) {
        Boolean result = redisTemplate.hasKey(key);
        if (null == result)
            return false;
        return result;
    }

    /**
     * 	键值删除缓存
     * @param key
     */
    public void remove(final String key) {
        redisTemplate.delete(key);
    }

    /**
     *	 键值模糊删除
     * @param space
     * @return 删除条数
     */
    public Integer removeSpace(final String space) {
        Set<String> keys = redisTemplate.keys(space);
        redisTemplate.delete(keys);
        return keys.size();
    }

    /**
     * 	键值结尾模糊删除
     * @param prex
     */
    public void deleteByPrex(final String prex) {
        this.removeSpace(prex + "*");
    }

    /**
     * 	键值头部模糊删除
     * @param suffix
     */
    public void deleteBySuffix(final String suffix) {
        this.removeSpace("*" + suffix);
    }

    /**
     * 	设置缓存过期时间
     * @param key
     * @param timeout
     */
    public void expire(String key, long timeout) {
        if (timeout > 0)
            redisTemplate.expire(key, timeout, TimeUnit.SECONDS);
    }

    /**
     *	 根据key 获取过期时间
     * @param key 键 不能为null
     * @return 时间(秒) 返回0代表为永久有效
     */
    public long getExpire(String key) {
        return redisTemplate.getExpire(key, TimeUnit.SECONDS);
    }

    /*--------------------------------hash-----------------------------------*/
    /**
     *  设置初始值
     */
    public void setInitialValue(String key, String field, long value){
        redisTemplate.opsForHash().put(key, field, value);
    }

    //  设置自增值
    /**
     *  设置自增值    底层有bug
     */
    public void incrementValue(String key, String field, long increment){
        redisTemplate.opsForHash().increment(key, field, increment);
    }


    /**
     *  获取值
     */
    public Integer getCurrentValue(String key, String field){
        return Integer.parseInt(redisTemplate.opsForHash().get(key, field).toString());
    }

    /**
     *  获取全部 field - value
     * @param key
     * @return
     */
    public Map getKeyAll(String key){
        return redisTemplate.opsForHash().entries(key);
    }

    /**
     *  是否存在
     * @param key
     * @param field
     * @return
     */
    public Boolean exist(String key, String field){
        return redisTemplate.opsForHash().hasKey(key, field);
    }

    /**
     *  删除所有key下所有
     * @param key
     */
    public void delete(String key){
        redisTemplate.delete(key);
    }





    /*--------------------------------list-----------------------------------*/



    public <T> void setList(final String key, T value, long timeout) {
        redisTemplate.opsForList().rightPush(key, value);
        if (timeout > 0)
            redisTemplate.expire(key, timeout, TimeUnit.SECONDS);
    }

    /**
     * 	获取分页list
     */
    public <T> List<T> getList(final String key, long start,long end) {
        if (!this.hasKey(key))
            return null;
        BoundListOperations<String, Object> listOperation = redisTemplate.boundListOps(key);
        if (null == listOperation)
            return null;
        return (List<T>) listOperation.range(start, end);
    }

    /**
     * 	删除list值
     */
    public <T> void removeList(final String key,T obj) {
        redisTemplate.opsForList().remove(key,0,obj);
    }

    /*--------------------------------set-----------------------------------*/
    /**
     * 	将数据放入zSet缓存
     * @param key    键
     * @param time 值 可以是多个
     * @param score  排序值
     * @return 成功个数
     */
    public <T> Boolean zAdd(String key, long time, T value, double score) {
        try {
            Boolean result = redisTemplate.opsForZSet().add(key, value, score);
            if (time > 0) expire(key, time);
            return result;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }


    /**
     * 	获取zset指定key分页获取内容
     * @param key
     * @param beginPage
     * @param endPage
     */
    public <T> Set<T>	zPage(final String key, final long beginPage, final long endPage) {
        return redisTemplate.opsForZSet().range(key, beginPage, endPage);
    }

    /**
     *  获取zset分值区间的内容（ score 与 value ）
     * @param key
     * @param min
     * @param max
     * @param <T>
     * @return
     */
    public <T> Set<T> zRange(final String key, final long min, final long max) {
        return redisTemplate.opsForZSet().rangeByScore(key, min, max);
    }

    public <T> Set<T> zRangeWithScores(final String key, final long min, final long max) {
        return redisTemplate.opsForZSet().rangeWithScores(key, min, max);
    }


    /**
     * 	获取zset缓存的长度
     * @param key 键
     * @return
     */
    public long zSize(String key) {
        try {
            return redisTemplate.opsForZSet().size(key);
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    /**
     * 	删除zset的指定元素
     * @param key
     * @param values
     * @return
     */
    public long zRemove(String key, Object... values) {
        return redisTemplate.opsForZSet().remove(key, values);
    }


    /**
     * 	zset增加元素的score值，并返回增加后的值
     *
     * @param key
     * @param value
     * @param delta
     * @return
     */
    public double zIncrementScore(String key, String value, double delta) {
        return redisTemplate.opsForZSet().incrementScore(key, value, delta);
    }

    /**
     * 	zset中value元素的score值
     *
     * @param key
     * @param value
     * @return
     */
    public Double zScore(String key, Object value) {
        return redisTemplate.opsForZSet().score(key, value);
    }


}
