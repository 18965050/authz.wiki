package cn.xyz.medusa.authc;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.focustech.ins.metis.mount.config.AbstractNotifyListener;
import com.focustech.ins.metis.mount.config.ConfigNotifyUtils;
import com.focustech.ins.metis.mount.config.ConfigProvider;

import cn.xyz.medusa.constants.MedusaConstants;

/**
 * <pre>
 * 菜单url配置数据监听器
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年8月25日 下午4:48:46
 * 
 */
@Service
@SuppressWarnings("serial")
public class MenuUrlNotifyListener extends AbstractNotifyListener implements InitializingBean {

    @Autowired
    private ConfigProvider configProvider;

    private Map<String, String> urlMap;

    private boolean isCaseSentitive;

    public MenuUrlNotifyListener() {
        super();
    }

    @Override
    public void notify(Map<String, String> urlMap) {
        this.urlMap = urlMap;
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        Map<String, String> dataMap = configProvider.getData(MedusaConstants.SERVER_CONFIG_MENUURL_GROUPID);
        Map<String, String> filteredDataMap = ConfigNotifyUtils.filterData(dataMap);
        if (isCaseSentitive) {
            this.urlMap = filteredDataMap;
        } else {
            Map<String, String> map = new HashMap<>();
            filteredDataMap.keySet().forEach((key) -> {
                map.put(key.toLowerCase(), filteredDataMap.get(key));
            });
            this.urlMap = map;
        }
    }

    public Map<String, String> getUrlMap() {
        return urlMap;
    }

    public boolean isCaseSentitive() {
        return isCaseSentitive;
    }

    public void setCaseSentitive(boolean isCaseSentitive) {
        this.isCaseSentitive = isCaseSentitive;
    }

    @Override
    public String[] getGroupIds() {
        return new String[] { MedusaConstants.SERVER_CONFIG_MENUURL_GROUPID };
    }

}
