package cn.xyz.medusa.client.web;

import java.util.LinkedHashMap;
import java.util.Map;

import javax.servlet.Filter;

import org.apache.shiro.web.filter.mgt.DefaultFilterChainManager;
import org.apache.shiro.web.filter.mgt.FilterChainManager;
import org.apache.shiro.web.filter.mgt.NamedFilterList;

import cn.xyz.chaos.common.utils.ConfigUtils;
import cn.xyz.chaos.mvc.shiro.CustomShiroFilterFactoryBean;
import cn.xyz.medusa.client.filter.MedusaAuthcFilter;
import cn.xyz.medusa.client.filter.MedusaLogoutFilter;
import cn.xyz.medusa.constants.MedusaConstants;

/**
 * <pre>
 * 继承{@link cn.xyz.chaos.mvc.shiro.CustomShiroFilterFactoryBean} ,实现request级别会话同步.
 * 另外, 添加了一些内部的url到 {@link cn.xyz.medusa.client.filter.MedusaAuthcFilter}中, 这样不需在配置文件中配置了
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年5月24日 下午1:38:12
 * 
 */

public class MedusaShiroFilterFactoryBean extends CustomShiroFilterFactoryBean {

    /**
     * <pre>
     * 可能存在callbackUrl没有配置的情况. 为防止callbackUrl未走认证Filter,因此这里需要保护下
     * </pre>
     */
    @Override
    protected FilterChainManager createFilterChainManager() {
        DefaultFilterChainManager filterChainManager = (DefaultFilterChainManager) super.createFilterChainManager();
        Map<String, Filter> filters = filterChainManager.getFilters();
        String callbackUrl = ConfigUtils.getProperty(MedusaConstants.CLIENT_CALLBACK_URL);
        String spaGetUserInfoUrl = ConfigUtils.getProperty(MedusaConstants.SPA_USERINFO_URL);
        String spaLogoutUrl = ConfigUtils.getProperty(MedusaConstants.SPA_LOGOUT_URL);
        for (Map.Entry<String, Filter> entry : filters.entrySet()) {
            if (entry.getValue() instanceof MedusaAuthcFilter) {
                filterChainManager.createChain(callbackUrl, entry.getKey());
                filterChainManager.createChain(spaGetUserInfoUrl, entry.getKey());
            } else if (entry.getValue() instanceof MedusaLogoutFilter) {
                filterChainManager.createChain(spaLogoutUrl, entry.getKey());
            }
        }

        // 需要将callbackUrl,spaGetUserInfoUrl排到前面, 否则会由于正则匹配导致此两个连接被别的Filter拦截处理
        LinkedHashMap<String, NamedFilterList> map = (LinkedHashMap<String, NamedFilterList>) filterChainManager
                .getFilterChains();
        NamedFilterList callBackVal = map.remove(callbackUrl);
        NamedFilterList spaGetUserInfoVal = map.remove(spaGetUserInfoUrl);
        NamedFilterList spaLogoutVal = map.remove(spaLogoutUrl);
        LinkedHashMap<String, NamedFilterList> cloneMap = (LinkedHashMap<String, NamedFilterList>) map.clone();
        map.clear();
        map.put(callbackUrl, callBackVal);
        map.put(spaGetUserInfoUrl, spaGetUserInfoVal);
        map.put(spaLogoutUrl, spaLogoutVal);
        map.putAll(cloneMap);
        return filterChainManager;
    }

}
