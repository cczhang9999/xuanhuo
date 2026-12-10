package com.yabo.util;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;

import com.yabo.system.entity.BaseInfoEntity;
import com.yabo.system.entity.PermissionEntity;


public class TreeUtil {
	/**
	 * 树形结构化菜单
	 * @param permissions
	 * @return
	 */
	public static List<PermissionEntity> listToTree(List<PermissionEntity> permissions) {
		List<PermissionEntity> pms = permissions.parallelStream().filter(permission->StringUtils.isEmpty(permission.getParentId())).map(permission->{
			return findChildren(permission,permissions);
		}).sorted(Comparator.comparing(PermissionEntity::getSeq).thenComparing(PermissionEntity::getId)).collect(Collectors.toList());
		return pms;
	}
	
	/**
	 * 递归查找子结点
	 * @param permission
	 * @param permissions
	 * @return
	 */
	public static PermissionEntity findChildren(PermissionEntity permission,List<PermissionEntity> permissions) {
		List<PermissionEntity> children = permission.getChildren();
		permissions.forEach(pms->{
			if(permission.getId().equals(pms.getParentId())) {
				children.add(findChildren(pms,permissions));
			}
		});
		children.sort(Comparator.comparing(PermissionEntity::getSeq).thenComparing(PermissionEntity::getId));
		return permission;
	}
	
	/**
	 * 基础信息结构化菜单
	 * @param permissions
	 * @return
	 */
	public static List<BaseInfoEntity> listToTreeBaseInfo(List<BaseInfoEntity> baseInfos) {
		List<BaseInfoEntity> pms = baseInfos.stream().filter(baseInfo->StringUtils.isEmpty(baseInfo.getParentId())).map(baseInfo->{
			return findChildrenBaseInfo(baseInfo,baseInfos);
		}).sorted(Comparator.comparing(BaseInfoEntity::getSeq).thenComparing(BaseInfoEntity::getId)).collect(Collectors.toList());
		return pms;
	}
	
	/**
	 * 基础信息递归查找子结点
	 * @param permission
	 * @param permissions
	 * @return
	 */
	public static BaseInfoEntity findChildrenBaseInfo(BaseInfoEntity baseInfo,List<BaseInfoEntity> baseInfos) {
		List<BaseInfoEntity> children = baseInfo.getChildren();
		baseInfos.forEach(pms->{
			if(baseInfo.getId().equals(pms.getParentId())) {
				children.add(findChildrenBaseInfo(pms,baseInfos));
			}
		});
		children.sort(Comparator.comparing(BaseInfoEntity::getSeq).thenComparing(BaseInfoEntity::getId));
		return baseInfo;
	}
	/**
	 * 根据父id获取所有子id
	 * @param childMenu
	 * @param menuList
	 * @param pid
	 * @return
	 */
	public static List<BaseInfoEntity> getParentNode(List<BaseInfoEntity> childMenu, List<BaseInfoEntity> menuList, String pid) {
        menuList.stream()
                //过滤出父id等于参数的id
                .filter(menu -> StringUtils.isNotBlank(menu.getParentId()) && menu.getParentId().equals(pid)) 
                .forEach(menu -> {
                    //递归遍历下一级
                    getParentNode(childMenu, menuList, menu.getId());
                    //添加
                    childMenu.add(menu);
                });
        return  childMenu;
    }
 
}
