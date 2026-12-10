package com.yabo.system.controller;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;

import javax.persistence.criteria.Predicate;
import javax.servlet.http.HttpServletResponse;

import cn.hutool.core.bean.BeanUtil;
import com.yabo.util.ExportExcelUtil;
import com.yabo.util.ExportExcelWrapper;
import com.yabo.vo.OperateTypeVo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import com.yabo.base.controller.BaseController;
import com.yabo.constant.ProcessStatusConstant;
import com.yabo.constant.ResponseCodeEnum;
import com.yabo.interceptor.OperLog;
import com.yabo.process.entity.OperateTypeEntity;
import com.yabo.system.entity.UserEntity;
import com.yabo.system.service.OperateTypeService;
import com.yabo.util.ResultUtil;
import com.yabo.vo.Result;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@Api(value = "operateType", tags = "系统操作分类配置")
@RestController
@RequestMapping("/operateType")
public class OperateTypeController extends BaseController {

    @Autowired
    private OperateTypeService operateTypeService;

    @ApiOperation(value = "系统操作分类配置-列表接口")
    @RequestMapping(value = "/pageList", method = RequestMethod.GET)
    public Result getPageList(OperateTypeEntity operateType,
                              @PageableDefault(sort = {"id"}, size = 10, direction = Direction.ASC) Pageable pageable) {
        Specification<OperateTypeEntity> specification = this.getSpecification(operateType);
        Page<OperateTypeEntity> page = operateTypeService.findAll(specification, pageable);
        return ResultUtil.success(page, ResponseCodeEnum.SUCCESS);
    }

    @OperLog(operModul = "系统操作分类配置-新增配置", operType = "新增", operDesc = "新增配置")
    @ApiOperation(value = "新增系统操作分类配置接口")
    @RequestMapping(value = "/add", method = RequestMethod.PUT)
    public Result addOperateType(OperateTypeEntity operateType) {
        Optional<UserEntity> user = getUser();
//		OperateTypeEntity operate = null;
//		OperateTypeEntity entity = null;
//		if (operateType.getReqMothed().equals("GET")) { // GET请求 接口地址，功能编码 请求方式唯一
//			entity = operateTypeService.findByUnProjectinterface(operateType.getActionCode(),
//					operateType.getReqMothed(), operateType.getInterfaceParam());
//			if (entity != null) {
//				return ResultUtil.error(ResponseCodeEnum.PROJECT_INTERFACE_REPEAT);
//			}
//		}
        OperateTypeEntity operate = operateTypeService.findByActionCode(operateType.getActionCode());
        // 判断该配置在数据库中是否已存在
        if (operate != null) {
            return ResultUtil.error(ResponseCodeEnum.ACTION_CODE_EXISTS);
        }

        operateType.setCreateTime(LocalDateTime.now());
        operateType.setCreater(user.get().getName());
        operateType.setUpdator(user.get().getName());
        operateType.setUpdateTime(LocalDateTime.now());
        operateTypeService.save(operateType);
        return ResultUtil.success(ResponseCodeEnum.SAVE_SUCCESS);
    }

    @OperLog(operModul = "系统操作分类配置-修改配置", operType = "修改", operDesc = "修改配置")
    @ApiOperation(value = "更新系统操作分类配置接口")
    @RequestMapping(value = "/update", method = RequestMethod.POST)
    public Result updateOperateType(OperateTypeEntity operateTypeEntity) {
        Optional<UserEntity> user = getUser();
        if (StringUtils.isBlank(operateTypeEntity.getActionCode())
                || StringUtils.isBlank(operateTypeEntity.getProjectCode())
                || StringUtils.isBlank(operateTypeEntity.getReqMothed())
                || StringUtils.isBlank(operateTypeEntity.getInterfaceParam()))
            return ResultUtil.error(ResponseCodeEnum.CONFIG_CAN_NOT_EMPTY);
        OperateTypeEntity entity = operateTypeService.findById(operateTypeEntity.getId());
        if (null == entity) {
            return ResultUtil.error(ResponseCodeEnum.NOT_FIND_CONFIG);
        }
        operateTypeEntity.setUpdator(user.get().getName());
        operateTypeEntity.setUpdateTime(LocalDateTime.now());
        operateTypeService.update(operateTypeEntity);
        return ResultUtil.success(ResponseCodeEnum.UPDATE_SUCCESS);
    }

    @OperLog(operModul = "系统操作分类配置-删除配置", operType = "删除", operDesc = "删除配置")
    @ApiOperation(value = "删除系统操作分类配置接口")
    @RequestMapping(value = "/delete/{id}", method = RequestMethod.DELETE)
    public Result delete(@PathVariable(required = true) String id) {
        Optional<UserEntity> user = getUser();
        OperateTypeEntity entity = operateTypeService.findById(id);
        if (null == entity) {
            return ResultUtil.error(ResponseCodeEnum.NOT_FIND_CONFIG);
        }
        entity.setIsDel(ProcessStatusConstant.STATE_DEL);
        entity.setUpdator(user.get().getName());
        entity.setUpdateTime(LocalDateTime.now());
        operateTypeService.update(entity);

        return ResultUtil.success(ResponseCodeEnum.DELETE_SUCCESS);
    }

    @ApiOperation("子系统配置导出")
    @GetMapping("/excel/export")
    public void export(OperateTypeEntity operateType, HttpServletResponse response) {
        Specification<OperateTypeEntity> specification = this.getSpecification(operateType);
        try {
            List<OperateTypeEntity> operateTypeEntityList = operateTypeService.findAll(specification);
            String[] columnNames = {"子系统名称", "操作点名称", "接口地址", "请求方式", "所属菜单", "子系统编码", "功能编码", "菜单编码",
                    "是否需要审批", "组长审批", "组长审批", "组长审批", "操作值模板", "是否启用", "描述"};
            String fileName = "subSystemExport";
            List<OperateTypeVo> voList = new ArrayList<>();
            for (OperateTypeEntity entity : operateTypeEntityList) {
                OperateTypeVo vo = new OperateTypeVo();
                BeanUtil.copyProperties(entity, vo);
                voList.add(vo);
            }
            ExportExcelWrapper<OperateTypeVo> util = new ExportExcelWrapper<>();
            util.exportExcel(fileName, fileName, columnNames, voList, response, ExportExcelUtil.EXCEl_FILE_2007);
        } catch (Exception e) {
            log.error("=====export error======{}", e.getMessage());
        }
    }

    private Specification<OperateTypeEntity> getSpecification(OperateTypeEntity operateType) {
        Specification<OperateTypeEntity> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (StringUtils.isNoneBlank(operateType.getProjectCode())) {
                predicates.add(criteriaBuilder.like(root.get("projectCode").as(String.class), "%" + operateType.getProjectCode() + "%"));
            }
            if (StringUtils.isNoneBlank(operateType.getProjectName())) {
                predicates.add(criteriaBuilder.like(root.get("projectName").as(String.class), "%" + operateType.getProjectName() + "%"));
            }
            if (StringUtils.isNoneBlank(operateType.getMenuCode())) {
                predicates.add(criteriaBuilder.like(root.get("menuCode").as(String.class), "%" + operateType.getMenuCode() + "%"));
            }
            if (StringUtils.isNoneBlank(operateType.getActionCode())) {
                predicates.add(criteriaBuilder.equal(root.get("actionCode").as(String.class), operateType.getActionCode()));
            }
            if (StringUtils.isNoneBlank(operateType.getIsEnable())) {
                predicates.add(criteriaBuilder.like(root.get("isEnable").as(String.class), operateType.getIsEnable()));
            }
            if (StringUtils.isNoneBlank(operateType.getInterfaceParam())) {
                predicates.add(criteriaBuilder.like(root.get("interfaceParam").as(String.class), "%" + operateType.getInterfaceParam() + "%"));
            }
            if (StringUtils.isNoneBlank(operateType.getReqMothed())) {
                predicates.add(criteriaBuilder.like(root.get("reqMothed").as(String.class), operateType.getReqMothed()));
            }
            if (StringUtils.isNoneBlank(operateType.getOperatePage())) {
                predicates.add(criteriaBuilder.like(root.get("operatePage").as(String.class), "%" + operateType.getOperatePage() + "%"));
            }
            if (StringUtils.isNoneBlank(operateType.getOperateAction())) {
                predicates.add(criteriaBuilder.like(root.get("operateAction").as(String.class), "%" + operateType.getOperateAction() + "%"));
            }
            predicates.add(criteriaBuilder.equal(root.get("isDel"), ProcessStatusConstant.STATE_UN_DEL));

            return criteriaBuilder.and(predicates.toArray(new Predicate[predicates.size()]));
        };
        return spec;
    }

    @ApiOperation("子系统模板导出")
    @GetMapping("/excel/template")
    public void template(HttpServletResponse response) {
        try {
            List<OperateTypeEntity> operateTypeEntityList = new ArrayList<>();
            String[] columnNames = {"子系统名称", "操作点名称", "接口地址", "请求方式", "所属菜单", "子系统编码", "功能编码", "菜单编码",
                    "是否需要审批", "组长审批", "组长审批", "组长审批", "操作值模板", "是否启用", "描述"};
            String fileName = "subSystemTemplate";
            ExportExcelWrapper<OperateTypeEntity> util = new ExportExcelWrapper<>();
            util.exportExcel(fileName, fileName, columnNames, operateTypeEntityList, response, ExportExcelUtil.EXCEl_FILE_2007);
        } catch (Exception e) {
            log.error("=====subSystemTemplate error======{}", e.getMessage());
        }
    }

    @ApiOperation(value = "子系统批量导入")
    @PostMapping(value = "/excel/import")
    public Result machineOnline(@RequestParam("file") MultipartFile file) {
        Optional<UserEntity> user = getUser();
        List<String> msgList = new ArrayList<>();
        XSSFWorkbook sheets = null;
        try {
            sheets = new XSSFWorkbook(file.getInputStream());
        } catch (IOException e) {
            e.printStackTrace();
        }
        XSSFSheet sheet = sheets.getSheetAt(0);//获取第一个表单页
        int rowCount = sheet.getPhysicalNumberOfRows();
        for (int i = 1; i < rowCount; i++) {//跳过第一行，表头行
            //子系统名称 操作点名称	接口地址	请求方式	所属菜单	子系统编码	功能编码	菜单编码	是否需要审批	组长审批	组长审批	组长审批	操作值模板	是否启用	描述
            OperateTypeEntity operate = new OperateTypeEntity();
            XSSFRow row = sheet.getRow(i);
            operate.setProjectName(row.getCell(0).getStringCellValue());
            operate.setOperateAction(row.getCell(1).getStringCellValue());
            operate.setInterfaceParam(row.getCell(2).getStringCellValue());
            operate.setReqMothed(row.getCell(3).getStringCellValue());
            operate.setOperatePage(row.getCell(4).getStringCellValue());
            operate.setProjectCode(row.getCell(5).getStringCellValue());
            operate.setActionCode(row.getCell(6).getStringCellValue());
            try {
                operate.setMenuCode(row.getCell(7).getStringCellValue());
                operate.setIsApproval(row.getCell(8).getStringCellValue().equals("否") ? "0" : "1");
                operate.setZzApproval(row.getCell(9).getStringCellValue().equals("否") ? "0" : "1");
                operate.setZgApproval(row.getCell(10).getStringCellValue().equals("否") ? "0" : "1");
                operate.setZjApproval(row.getCell(11).getStringCellValue().equals("否") ? "0" : "1");
                operate.setOperationDesc(row.getCell(12).getStringCellValue());
                operate.setIsEnable(row.getCell(13).getStringCellValue().equals("是") ? "0" : "1");
                operate.setRemark(row.getCell(14).getStringCellValue());
                operate.setUpdator(user.get().getName());
                operate.setUpdateTime(LocalDateTime.now());
                operate.setIsDel("0");
                operate.setProjectId("");
                OperateTypeEntity oldOperate = operateTypeService.findByActionCode(operate.getActionCode());
                // 判断该配置在数据库中是否已存在
                if (oldOperate != null) {
                    operate.setCreateTime(oldOperate.getCreateTime());
                    operate.setCreater(oldOperate.getCreater());
                    operate.setId(oldOperate.getId());
                    operateTypeService.update(operate);
                    msgList.add(operate.getActionCode() + ResponseCodeEnum.UPDATE_SUCCESS.getMessage());
                } else {
                    operate.setCreateTime(LocalDateTime.now());
                    operate.setCreater(user.get().getName());
                    operateTypeService.save(operate);
                    msgList.add(operate.getActionCode() + ResponseCodeEnum.SAVE_SUCCESS.getMessage());
                }
            } catch (Exception e) {
                msgList.add(operate.getActionCode() + e.getMessage());
            }
        }
        return ResultUtil.success(msgList, ResponseCodeEnum.SUCCESS);
    }
}
