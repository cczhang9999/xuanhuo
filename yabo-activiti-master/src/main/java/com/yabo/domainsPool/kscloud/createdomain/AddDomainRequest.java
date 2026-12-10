package com.yabo.domainsPool.kscloud.createdomain;

import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.util.HashMap;
import java.util.Map;

/** 添加域名基础信息参数bean
 * Created by jiangran on 9/18/16.
 */
@Data
public class AddDomainRequest {

    private String DomainName;
    /**
     * 加速域名的产品类型,取值
     */

    private String CdnType;
    /**
     * 加速业务子类型（业务子类型是为了细分业务，默认不填写）
     */
    private String CdnSubType;
    /**
     * 客户访问边缘节点的协议
     * 取值参考

     */
//    @NonNull
    private String CdnProtocol;
    /**
     * 加速区域，默认CN， 可以输入多个，以逗号间隔。
     */
    private String Regions;
    /**
     * 源站类型 取值参考
     */
//    @NonNull
    private String OriginType;
    /**
     * 回源协议
     * 取值参考
     */
//    @NonNull
    private String OriginProtocol;
    /**
     * 可以指定 443, 80。默认值80。443的话走https回源。
     */
    private Integer OriginPort;
    /**
     * 回源地址，可以是IP或域名；IP支持最多20个，以逗号区分，域名只能输入一个。IP与域名不能同时输入
     */
//    @NonNull
    private String Origin;

    private String SearchUrl;

    /**
     * 加速域名所属的项目，非必填项，默认为默认项目。
     * */
    private String ProjectId;

    public Map<String,String> buildParams(){
        Map<String,String> params=new HashMap<String, String>();

        if(StringUtils.isNotBlank(DomainName))
            params.put("DomainName",DomainName);
        if(StringUtils.isNotBlank(CdnType))
            params.put("CdnType",CdnType);
        if(StringUtils.isNotBlank(CdnSubType))
            params.put("CdnSubType",CdnSubType);
        if(StringUtils.isNotBlank(CdnProtocol))
            params.put("CdnProtocol",CdnProtocol);
        if(StringUtils.isNotBlank(Regions))
            params.put("Regions",Regions);
        if(StringUtils.isNotBlank(OriginType))
            params.put("OriginType",OriginType);
        if(StringUtils.isNotBlank(OriginProtocol))
            params.put("OriginProtocol",OriginProtocol);
        if(OriginPort!=null&&OriginPort>0)
            params.put("OriginPort",String.valueOf(OriginPort));
        if(StringUtils.isNotBlank(Origin))
            params.put("Origin",Origin);
        if(StringUtils.isNotBlank(SearchUrl))
            params.put("SearchUrl",SearchUrl);
        if(StringUtils.isNotBlank(ProjectId))
            params.put("ProjectId",ProjectId);
        return params;
    }
    private void validField(){

    }


}
