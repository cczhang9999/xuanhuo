package com.yabo.domainsPool.controller;

import com.yabo.constant.DomainPoolStatusEnum;
import com.yabo.constant.ResponseCodeEnum;
import com.yabo.domainsPool.entity.DomainAutoBuyPool;
import com.yabo.domainsPool.entity.DomainPoolVo;
import com.yabo.domainsPool.entity.TkDomainEntity;
import com.yabo.domainsPool.service.DomainAutoBuyPoolService;
import com.yabo.domainsPool.service.TkDomainService;
import com.yabo.util.ApplicationContextUtil;
import com.yabo.util.RedisLock;
import com.yabo.util.ResultUtil;
import com.yabo.vo.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.data.redis.RedisProperties;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Slf4j
@Api(value = "DomainAutoBuyPoolController", tags = "域名自动购买池")
@RestController
@RequestMapping("/domainPool")
public class DomainAutoBuyPoolController {
    private static String lockKey = "DomainAutoBuyPool-Lock";

    private static String www_lockKey = "DomainWWWAutoBuyPool-Lock";

    private static String www_ybf_lockKey = "DomainWWWYBFAutoBuyPool-Lock";

    private static String tk_me_lockKey = "DomainMeAutoBuyPool-Lock";

    private static String tk_cc_lockKey = "DomainCcAutoBuyPool-Lock";

    @Autowired
    private DomainAutoBuyPoolService domainAutoBuyPoolService;

    @Autowired
    private TkDomainService tkDomainService;

    @Autowired
    private RedisTemplate redisTemplate;

    /**
     * 自动购买域名
     *
     * @return
     */
    @ApiOperation("自动购买随机域名")
    @GetMapping("/buyDomains")
    @Scheduled(cron = "0 0/10 * * * ?")
    public Result buyDomains() {

        log.info("*****************域名池-自动购买域名定时任务开启");

        //域名池中域名数量
        Integer domianCount = domainAutoBuyPoolService.countByStatus(0, DomainPoolStatusEnum.DOMAIN_TYPE_NORMOL.getCode());

        //域名池容量
        String domainsPoolSizeStr = domainAutoBuyPoolService.getDomainsPoolSize();

        Integer domainsPoolSize = Integer.valueOf(domainsPoolSizeStr);

        String buyOrderNo = "";

        DomainPoolVo domainPoolVo;

        Map<String, Object> params = new HashMap<>();

        Random random = new Random();
        int randomNumber = random.nextInt(900) + 100;

        log.info("*****************域名池-实际大小{},-容量{}", domianCount, domainsPoolSize);
        if (domianCount < domainsPoolSize) {
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            RedisLock redisLock = ApplicationContextUtil.getObject(RedisLock.class);

            boolean lock = redisLock.tryLock(lockKey, String.valueOf(randomNumber), 1000);

            if (lock) {

                try {
                    // 1.购买域名操作
                    domainPoolVo = domainAutoBuyPoolService.domainBuy(DomainPoolStatusEnum.DOMAIN_TYPE_NORMOL.getCode());

                    if (domainPoolVo != null) {

                        log.info("***************2分钟后再进行购买结果查询");

                        try {

                            Thread.sleep(1000 * 60 * 2);

                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }

                        buyOrderNo = domainPoolVo.getBuyOrderNo();
                        //2.域名结果查询
                        params = domainAutoBuyPoolService.getDomainResult(buyOrderNo);

                        //3.域名购买成功且配置托管商成功，如果填写了NS,则调用NS接口

                        Map<String, List<String>> domainMap = domainPoolVo.getDomainMap();

                        List<String> listNS = domainPoolVo.getListNS();

                        List<DomainAutoBuyPool> domainAutoBuyPoolList = domainAutoBuyPoolService.getDomainNS(listNS, params, domainMap, DomainPoolStatusEnum.DOMAIN_TYPE_NORMOL.getCode());

                        //4.持久化域名
                        domainAutoBuyPoolService.saveAll(domainAutoBuyPoolList);

                    }

                } catch (Exception e) {
                    e.printStackTrace();
                } finally {
                    //解锁
                    redisLock.releaseLock(lockKey, String.valueOf(randomNumber));
                }
            } else {
                log.info("************域名池-任务已经开启锁被占有");
                return ResultUtil.success("锁被占用", ResponseCodeEnum.SUCCESS);
            }
        }

        return ResultUtil.success(ResponseCodeEnum.SUCCESS);
    }

    /**
     * 自动购买www域名
     *
     * @return
     */
    @ApiOperation("自动购买www域名")
    @GetMapping("/buywww_Domains")
    @Scheduled(cron = "0 0/10 * * * ?")
    public Result buyWWWDomains() {

        log.info("*****************域名池-自动购买www域名定时任务开启");

        //域名池中域名数量
        Integer ebpayCount = domainAutoBuyPoolService.countByStatus(0, DomainPoolStatusEnum.DOMAIN_TYPE_WWW.getCode());

        Integer ybfCount = domainAutoBuyPoolService.countByStatus(0, DomainPoolStatusEnum.DOMAIN_TYPE_WWW_YBF.getCode());

        //域名池容量
        String domainswwwPoolSizeStr = domainAutoBuyPoolService.getWWWDomainsPoolSize();

        String domainswwwYBFPoolSizeStr = domainAutoBuyPoolService.getWWWYBFDomainsPoolSize();

        Integer domainswwwPoolSize = Integer.valueOf(domainswwwPoolSizeStr);

        Integer domainswwwYBFPoolSize = Integer.valueOf(domainswwwYBFPoolSizeStr);

        String buyOrderNo = "";

        DomainPoolVo domainPoolVo;

        Map<String, Object> params = new HashMap<>();

        Random random = new Random();
        int randomNumber = random.nextInt(900) + 100;

        log.info("*****************www.ebpay域名池-实际大小{},-容量{}", ebpayCount, domainswwwPoolSize);
        log.info("*****************www.ybf域名池-实际大小{},-容量{}", ybfCount, domainswwwYBFPoolSize);
        if (ebpayCount < domainswwwPoolSize) {
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            RedisLock redisLock = ApplicationContextUtil.getObject(RedisLock.class);

            boolean lock = redisLock.tryLock(www_lockKey, String.valueOf(randomNumber), 1000);

            if (lock) {

                try {
                    // 1.购买域名操作
                    domainPoolVo = domainAutoBuyPoolService.domainBuy(DomainPoolStatusEnum.DOMAIN_TYPE_WWW.getCode());

                    if (domainPoolVo != null) {

                        log.info("***************2分钟后再进行购买结果查询");

                        try {

                            Thread.sleep(1000 * 60 * 2);

                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }

                        buyOrderNo = domainPoolVo.getBuyOrderNo();
                        //2.域名结果查询
                        params = domainAutoBuyPoolService.getDomainResult(buyOrderNo);

                        //3.域名购买成功且配置托管商成功，如果填写了NS,则调用NS接口

                        Map<String, List<String>> domainMap = domainPoolVo.getDomainMap();

                        List<String> listNS = domainPoolVo.getListNS();

                        List<DomainAutoBuyPool> domainAutoBuyPoolList = domainAutoBuyPoolService.getDomainNS(listNS, params, domainMap, DomainPoolStatusEnum.DOMAIN_TYPE_WWW.getCode());

                        //4.持久化域名
                        domainAutoBuyPoolService.saveAll(domainAutoBuyPoolList);

                    }
                } catch (Exception e) {
                    e.printStackTrace();
                } finally {
                    //解锁
                    redisLock.releaseLock(www_lockKey, String.valueOf(randomNumber));
                }
            } else {
                log.info("************www.ebpay域名池-任务已经开启锁被占有");
                return ResultUtil.success("锁被占用", ResponseCodeEnum.SUCCESS);
            }
        }

        //ybf 流程
        if (ybfCount < domainswwwYBFPoolSize) {

            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            RedisLock redisLock = ApplicationContextUtil.getObject(RedisLock.class);

            boolean lock = redisLock.tryLock(www_ybf_lockKey, String.valueOf(randomNumber), 1000);

            if (lock) {

                try {
                    // 1.购买域名操作
                    domainPoolVo = domainAutoBuyPoolService.domainBuy(DomainPoolStatusEnum.DOMAIN_TYPE_WWW_YBF.getCode());

                    if (domainPoolVo != null) {

                        log.info("***************2分钟后再进行购买结果查询");

                        try {

                            Thread.sleep(1000 * 60 * 2);

                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }

                        buyOrderNo = domainPoolVo.getBuyOrderNo();
                        //2.域名结果查询
                        params = domainAutoBuyPoolService.getDomainResult(buyOrderNo);

                        //3.域名购买成功且配置托管商成功，如果填写了NS,则调用NS接口

                        Map<String, List<String>> domainMap = domainPoolVo.getDomainMap();

                        List<String> listNS = domainPoolVo.getListNS();

                        List<DomainAutoBuyPool> domainAutoBuyPoolList = domainAutoBuyPoolService.getDomainNS(listNS, params, domainMap, DomainPoolStatusEnum.DOMAIN_TYPE_WWW_YBF.getCode());

                        //4.持久化域名
                        domainAutoBuyPoolService.saveAll(domainAutoBuyPoolList);

                    }
                } catch (Exception e) {
                    e.printStackTrace();
                } finally {
                    //解锁
                    redisLock.releaseLock(www_ybf_lockKey, String.valueOf(randomNumber));
                }
            } else {
                log.info("************www.ybf域名池-任务已经开启锁被占有");
                return ResultUtil.success("锁被占用", ResponseCodeEnum.SUCCESS);
            }
        }

        return ResultUtil.success(ResponseCodeEnum.SUCCESS);
    }

    /**
     * 自动购买TK me域名
     *
     * @return
     */
    @ApiOperation("自动购买TK me域名")
    @GetMapping("/buyTkMeDomains")
//    @Scheduled(cron = "0 0/10 * * * ?")
    public Result buyTkMeDomains() {

        log.info("*****************域名池-自动购买TK域名定时任务开启");

        //域名池中域名数量
        Integer meCount = domainAutoBuyPoolService.countByStatus(0, DomainPoolStatusEnum.DOMAIN_TYPE_TK_ME.getCode());

        //域名池容量
        String domainsMePoolSizeStr = domainAutoBuyPoolService.getMeDomainsPoolSize();

        Integer domainsMePoolSize = Integer.valueOf(domainsMePoolSizeStr);

        String buyOrderNo = "";

        DomainPoolVo domainPoolVo;

        Map<String, Object> params = new HashMap<>();

        Random random = new Random();
        int randomNumber = random.nextInt(900) + 100;

        log.info("*****************tk me域名池-实际大小{},-容量{}", meCount, domainsMePoolSize);

        if (meCount < domainsMePoolSize) {
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            RedisLock redisLock = ApplicationContextUtil.getObject(RedisLock.class);

            boolean lock = redisLock.tryLock(tk_me_lockKey, String.valueOf(randomNumber), 1000);

            if (lock) {

                try {
                    // 1.购买域名操作
                    domainPoolVo = domainAutoBuyPoolService.domainBuy(DomainPoolStatusEnum.DOMAIN_TYPE_TK_ME.getCode());

                    if (domainPoolVo != null) {

                        Map<String, List<String>> domainMap = domainPoolVo.getDomainMap();
                        Set<String> domains = domainMap.keySet();

                        //做一个实时表
                        for (String domain : domains) {
                            TkDomainEntity tkDomainEntity = new TkDomainEntity();
                            tkDomainEntity.setDomain(domain);
                            tkDomainEntity.setCreateTime(new Date());
                            tkDomainEntity.setStatus("0");
                            tkDomainEntity.setCode("0");  //0-me  1-cc
                            tkDomainService.saveEntity(tkDomainEntity);
                        }

                        log.info("***************2分钟后再进行购买结果查询");


                        try {

                            Thread.sleep(1000 * 60 * 2);

                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }

                        buyOrderNo = domainPoolVo.getBuyOrderNo();
                        //2.域名结果查询
                        params = domainAutoBuyPoolService.getDomainResult(buyOrderNo);

                        //3.域名购买成功且配置托管商成功，如果填写了NS,则调用NS接口



                        List<String> listNS = domainPoolVo.getListNS();

                        //  获取当前时间20分钟后时间戳
                        Instant now = Instant.now();
                        Instant futureTime = now.plus(20, ChronoUnit.MINUTES);
                        long futureTimeEpochSecond = futureTime.getEpochSecond();
                        //存入参数
                        HashMap<String, Object> param = new HashMap<>();
                        param.put("listNS",listNS);
                        param.put("params",params);
                        param.put("domainMap",domainMap);
                        param.put("domainType",DomainPoolStatusEnum.DOMAIN_TYPE_TK_ME.getCode());
//                        log.info("Tk me域名存入Redis信息：" + param);
                        //  将数据存入redis
                        redisTemplate.opsForZSet().add("tk_me_ns_params", param, futureTimeEpochSecond);

//                        List<DomainAutoBuyPool> domainAutoBuyPoolList = domainAutoBuyPoolService.getDomainNS(listNS, params, domainMap, DomainPoolStatusEnum.DOMAIN_TYPE_TK_ME.getCode());
//
//                        //4.持久化域名
//                        domainAutoBuyPoolService.saveAll(domainAutoBuyPoolList);

                    }
                } catch (Exception e) {
                    e.printStackTrace();
                } finally {
                    //解锁
                    redisLock.releaseLock(tk_me_lockKey, String.valueOf(randomNumber));
                }
            } else {
                log.info("************Tk me域名池-任务已经开启锁被占有");
                return ResultUtil.success("锁被占用", ResponseCodeEnum.SUCCESS);
            }
        }


        return ResultUtil.success(ResponseCodeEnum.SUCCESS);
    }
    /**
     * 自动购买TK cc域名
     *
     * @return
     */
    @ApiOperation("自动购买TK cc域名")
    @GetMapping("/buyTkCcDomains")
//    @Scheduled(cron = "0 0/30 * * * ?")
    public Result buyTkCcDomains() {
        Integer ccCount = domainAutoBuyPoolService.countByStatus(0, DomainPoolStatusEnum.DOMAIN_TYPE_TK_CC.getCode());

        //域名池容量
        String domainsCcPoolSizeStr = domainAutoBuyPoolService.getCcDomainsPoolSize();

        Integer domainsCcSize = Integer.valueOf(domainsCcPoolSizeStr);

        String buyOrderNo = "";

        DomainPoolVo domainPoolVo;

        Map<String, Object> params = new HashMap<>();

        Random random = new Random();
        int randomNumber = random.nextInt(900) + 100;

        log.info("*****************tk cc域名池-实际大小{},-容量{}", ccCount, domainsCcSize);
        //CC 流程
        if (ccCount < domainsCcSize) {

            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            RedisLock redisLock = ApplicationContextUtil.getObject(RedisLock.class);

            boolean lock = redisLock.tryLock(tk_cc_lockKey, String.valueOf(randomNumber), 1000);

            if (lock) {

                try {
                    // 1.购买域名操作
                    domainPoolVo = domainAutoBuyPoolService.domainBuy(DomainPoolStatusEnum.DOMAIN_TYPE_TK_CC.getCode());

                    if (domainPoolVo != null) {

                        Map<String, List<String>> domainMap = domainPoolVo.getDomainMap();
                        Set<String> domains = domainMap.keySet();

                        //做一个实时表
                        for (String domain : domains) {
                            TkDomainEntity tkDomainEntity = new TkDomainEntity();
                            tkDomainEntity.setDomain(domain);
                            tkDomainEntity.setCreateTime(new Date());
                            tkDomainEntity.setStatus("0");
                            tkDomainEntity.setCode("1");  //0-me  1-cc
                            tkDomainService.saveEntity(tkDomainEntity);
                        }

                        log.info("***************2分钟后再进行购买结果查询");

                        try {

                            Thread.sleep(1000 * 60 * 2);

                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }

                        buyOrderNo = domainPoolVo.getBuyOrderNo();
//                        2.域名结果查询
                        params = domainAutoBuyPoolService.getDomainResult(buyOrderNo);

                        //3.域名购买成功且配置托管商成功，如果填写了NS,则调用NS接口

                        List<String> listNS = domainPoolVo.getListNS();

                        //  获取当前时间20分钟后时间戳
                        Instant now = Instant.now();
                        Instant futureTime = now.plus(20, ChronoUnit.MINUTES);
                        long futureTimeEpochSecond = futureTime.getEpochSecond();
                        //存入参数
                        HashMap<String, Object> param = new HashMap<>();
                        param.put("listNS",listNS);
                        param.put("params",params);
                        param.put("domainMap",domainMap);
                        param.put("domainType",DomainPoolStatusEnum.DOMAIN_TYPE_TK_CC.getCode());
                        log.info("Tk me域名存入Redis信息：" + param);
                        //  将数据存入redis
                        redisTemplate.opsForZSet().add("tk_cc_ns_params", param, futureTimeEpochSecond);

//                        List<DomainAutoBuyPool> domainAutoBuyPoolList = domainAutoBuyPoolService.getDomainNS(listNS, params, domainMap, DomainPoolStatusEnum.DOMAIN_TYPE_TK_CC.getCode());
//
//                        //4.持久化域名
//                        domainAutoBuyPoolService.saveAll(domainAutoBuyPoolList);

                    }
                } catch (Exception e) {
                    e.printStackTrace();
                } finally {
                    //解锁
                    redisLock.releaseLock(tk_cc_lockKey, String.valueOf(randomNumber));
                }
            } else {
                log.info("************TK cc域名池-任务已经开启锁被占有");
                return ResultUtil.success("锁被占用", ResponseCodeEnum.SUCCESS);

            }
        }
        return ResultUtil.success(ResponseCodeEnum.SUCCESS);
    }

    @ApiOperation("根据状态查询域名池")
    @GetMapping("/findByStatus/{status}")
    public Result findByStatus(@PathVariable Integer status, @RequestParam(name = "domainType", required = true) Integer domainType) {

        List<DomainAutoBuyPool> list = domainAutoBuyPoolService.findByStatusAndDomainType(status, domainType);

        return ResultUtil.success(list, ResponseCodeEnum.SUCCESS);
    }

    @ApiOperation("根据域名查询域名池")
    @GetMapping("/getdomainbyname")
    public Result getDomainByName( @RequestParam(name = "domain") String domain) {

       DomainAutoBuyPool domainAutoBuyPool = domainAutoBuyPoolService.getDomainByName(domain);

        return ResultUtil.success(domainAutoBuyPool, ResponseCodeEnum.SUCCESS);
    }

    @ApiOperation("批量持久化域名池")
    @PostMapping("/saveDomains")
    public Result saveDomains(@RequestBody List<DomainAutoBuyPool> domains) {

        List<DomainAutoBuyPool> list = domainAutoBuyPoolService.saveAll(domains);

        return ResultUtil.success(list, ResponseCodeEnum.SUCCESS);
    }

    @ApiOperation("修改更新域名池")
    @PostMapping("/updateOrSave")
    public Result updateOrSave(@RequestBody DomainAutoBuyPool domain) {

        DomainAutoBuyPool domainAutoBuyPool = domainAutoBuyPoolService.save(domain);

        return ResultUtil.success(domainAutoBuyPool, ResponseCodeEnum.SUCCESS);
    }


    /**
     * 自动配置TK CC域名的NS
     * @return
     */
//    @Scheduled(cron = "0 0/1 * * * ?")
    public void getAndConfigCC() {
        log.info("-----开始获取TK CC域名信息并配置NS----");
        //  获取当前时间戳
        Instant now = Instant.now();
        long nowTimeEpochSecond = now.getEpochSecond();
        Set<ZSetOperations.TypedTuple<Object>> result = redisTemplate.opsForZSet().rangeByScoreWithScores("tk_cc_ns_params", 0, nowTimeEpochSecond);

        if (result == null){
            return;
        }

        try {
            for (ZSetOperations.TypedTuple<Object> tuple : result) {
                Map<String, Object> pMap = (Map) tuple.getValue();
                configTkAndSave(pMap, "tk_cc_ns_params");
            }
        }catch (Exception e){
            log.info("TKCC域名信息配置并存入异常！！！");

        }

    }


    /**
     * 自动配置TK Me域名的NS
     * @return
     */
//    @Scheduled(cron = "0 0/1 * * * ?")
    public void getAndConfigMe() {
        log.info("-----开始获取TK ME域名信息并配置NS----");
        //  获取当前时间戳
        Instant now = Instant.now();
        long nowTimeEpochSecond = now.getEpochSecond();
        Set<ZSetOperations.TypedTuple<Object>> result = redisTemplate.opsForZSet().rangeByScoreWithScores("tk_me_ns_params", 0, nowTimeEpochSecond);

        if (result == null){
            return;
        }

        try {
            for (ZSetOperations.TypedTuple<Object> tuple : result) {
                Map<String, Object> pMap = (Map) tuple.getValue();
                configTkAndSave(pMap, "tk_me_ns_params");
            }
        }catch (Exception e){
            log.info("TKME域名信息配置并存入异常！！！");

        }

    }

    private void configTkAndSave(Map<String, Object> pMap, String key) {
        List<String> listNS = (List<String>) pMap.get("listNS");
        Map<String, Object> params = (Map<String, Object>) pMap.get("params");
        Map<String, List<String>> domainMap = (Map<String, List<String>>) pMap.get("domainMap");
        Integer domainType = Integer.parseInt(pMap.get("domainType").toString());
        log.info("TK域名listNS: " + listNS);
        log.info("TK域名params: " + params);
        log.info("TK域名domainMap: " + domainMap);
        log.info("TK域名domainType: " + domainType);
        List<DomainAutoBuyPool> domainAutoBuyPoolList = domainAutoBuyPoolService.getDomainNS(listNS, params, domainMap, domainType);

        //4.持久化域名
        domainAutoBuyPoolService.saveAll(domainAutoBuyPoolList);
        Set<String> domains = domainMap.keySet();
        for (String domain : domains) {
            tkDomainService.updateEntity(domain);
        }
        log.info("tk域名信息开始入库");
        redisTemplate.opsForZSet().remove(key, pMap);
        log.info("tk域名信息入库成功");
    }

    @ApiOperation("修改更新域名池")
    @GetMapping("/getTkDomains")
    public Result getTkDomains(@RequestParam("status") String status, @RequestParam("code") String code){
        List<TkDomainEntity> list = tkDomainService.findByStatusAndCode(status,code);
        return ResultUtil.success(list, ResponseCodeEnum.SUCCESS);
    }
}
