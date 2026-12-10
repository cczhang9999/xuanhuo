package com.yabo.process.service;

import com.yabo.process.vo.ProcessNodeAssigeeHisVO;
import com.yabo.process.vo.ProcessOperatorStatisticReq;
import com.yabo.process.vo.StatisticProcessOperatorVO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * @Description: TODO
 * @author leiz
 * @date 2022/6/12 18:00
 */
public interface ActHiActInstService {

	public Page<ProcessNodeAssigeeHisVO> statisticTaskAssigneeByModelKey(ProcessOperatorStatisticReq req,
			List<String> modelKeys, List<String> sIds, Pageable pageable);

	public Page<StatisticProcessOperatorVO> taskAssigneeDetailsByUserId(ProcessOperatorStatisticReq req,
			List<String> modelKeys, List<String> sIds, Pageable pageable);

}
