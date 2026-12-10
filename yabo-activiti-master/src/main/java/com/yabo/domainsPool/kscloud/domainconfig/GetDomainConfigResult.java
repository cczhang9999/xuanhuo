package com.yabo.domainsPool.kscloud.domainconfig;
import lombok.Data;

@Data
public class GetDomainConfigResult {

    private CacheRuleConfig CacheRuleConfig;
    private IpProtectionConfig IpProtectionConfig;
    private IgnoreQueryStringConfig IgnoreQueryStringConfig;
    private BackOriginConfig BackOriginConfig;
    private ReferProtectionConfig ReferProtectionConfig;
    private UrlAuthConfig UrlAuthConfig;

    private BackOriginHostConfig BackOriginHostConfig;
    private VideoSeekConfig VideoSeekConfig;
    private OriginAdvancedConfig OriginAdvancedConfig;
    private DetectOriginConfig DetectOriginConfig;
    private TestUrlConfig TestUrlConfig;
    private HttpHeadersConfig HttpHeadersConfig;
    private RequestAuthConfig RequestAuthConfig;
    private Http2OptionConfig Http2OptionConfig;
    private PageCompressConfig PageCompressConfig;
    private ErrorPageConfig ErrorPageConfig;
    private com.yabo.domainsPool.entity.ForceRedirectConfig ForceRedirectConfig;

}