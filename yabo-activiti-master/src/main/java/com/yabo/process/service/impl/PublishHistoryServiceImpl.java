package com.yabo.process.service.impl;

import com.yabo.base.service.impl.BaseServiceImpl;
import com.yabo.constant.ProcessStatusConstant;
import com.yabo.process.entity.PublishHistoryEntity;
import com.yabo.process.repository.PublishHistoryRepository;
import com.yabo.process.service.PublishHistoryService;
import com.yabo.vo.PublishReportByEnvExcelVo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Service
public class PublishHistoryServiceImpl extends BaseServiceImpl<PublishHistoryEntity> implements PublishHistoryService {

    public static Logger log = LoggerFactory.getLogger(PublishHistoryServiceImpl.class);

    @Autowired
    private PublishHistoryRepository publishHistoryRepository;

    @Override
    public PublishHistoryEntity countTotalByDate(Date beginDate, Date endDate) {
        return publishHistoryRepository.countTotalByDate(beginDate,endDate);
    }

    @Override
    public List<PublishHistoryEntity> countTotalGroupByProject(Date beginDate, Date endDate, String project) {
        return publishHistoryRepository.countTotalGroupByProject(beginDate,endDate, project);
    }

    @Override
    public List<String> getAllProject() {
        return publishHistoryRepository.getAllProject();
    }

    @Override
    public List<PublishReportByEnvExcelVo> countPublishHistoryByEnv(Date begin, Date end) {
        List<PublishReportByEnvExcelVo> voList = new ArrayList<>();
        //按环境查询统计各类字段总数
        List<Map<String,Object>> uatCount = publishHistoryRepository.countPublishHistoryByEnv(begin, end, ProcessStatusConstant.UAT);
        PublishReportByEnvExcelVo uatVo = this.getPublishReportByEnvExcelVo(uatCount,ProcessStatusConstant.UAT);
        List<Map<String,Object>> prdCount = publishHistoryRepository.countPublishHistoryByEnv(begin, end, ProcessStatusConstant.PRD);
        PublishReportByEnvExcelVo prdVo = this.getPublishReportByEnvExcelVo(prdCount,ProcessStatusConstant.PRD);
        uatVo.setEnvPercent(prdVo.getTotal());
        voList.add(uatVo);
        prdVo.setEnvPercent(uatVo.getTotal());
        voList.add(prdVo);
        return voList;
    }

    private PublishReportByEnvExcelVo getPublishReportByEnvExcelVo(List<Map<String, Object>> uatCount, String envType) {
        PublishReportByEnvExcelVo uatVo = new PublishReportByEnvExcelVo();
        uatVo.setType(envType);
        uatCount.forEach(uat -> {
            String type = (String)uat.get("type");
            long total = ((BigInteger)uat.get("total")).longValue();
            if(type.equals("deploy")){
                uatVo.setDeployTotal(total);
            }else if(type.equals("rollback")){
                uatVo.setRollbackTotal(total);
            }
        });
        return uatVo;
    }
}
