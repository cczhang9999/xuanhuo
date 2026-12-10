package com.yabo.process.service;

import com.yabo.base.service.BaseService;
import com.yabo.process.entity.PublishHistoryEntity;
import com.yabo.vo.PublishReportByEnvExcelVo;

import java.util.Date;
import java.util.List;
import java.util.Map;

public interface PublishHistoryService extends BaseService<PublishHistoryEntity> {

    /**
     * 统计各类字段总数
     * @param beginDate
     * @param endDate
     * @return
     */
    public PublishHistoryEntity countTotalByDate(Date beginDate, Date endDate);

    /**
     * 按项目名称分组统计各类字段总数
     * @param beginDate
     * @param endDate
     * @param project
     * @return
     */
    List<PublishHistoryEntity> countTotalGroupByProject(Date beginDate, Date endDate, String project);

    /**
     * 获取发布系统中所有的项目
     * @return
     */
    List<String> getAllProject();

    /**
     * 根据环境分组统计
     * @param begin
     * @param end
     * @return
     */
    List<PublishReportByEnvExcelVo> countPublishHistoryByEnv(Date begin, Date end);
}
