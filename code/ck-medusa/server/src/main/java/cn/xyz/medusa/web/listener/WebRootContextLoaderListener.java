/**
 * Author lvchenggang
 * XYZ Reserved
 * Created on 2016年4月23日 上午10:02:27
 */
package cn.xyz.medusa.web.listener;

import java.io.File;

import javax.servlet.ServletContextEvent;

import cn.xyz.chaos.common.utils.SpringContextUtils;
import cn.xyz.medusa.authc.entity.SyncCacheMsg;
import cn.xyz.medusa.cache.AbstractMedusaCacheLoader;
import cn.xyz.medusa.constants.MQConst;
import cn.xyz.medusa.utils.MqUtils;

/**
 * @author lvchenggang
 *
 */
public class WebRootContextLoaderListener extends org.springframework.web.context.ContextLoaderListener {

    @Override
    public void contextInitialized(ServletContextEvent event) {
        String contextPath = event.getServletContext().getRealPath("/");
        contextPath = contextPath.endsWith("/") ? contextPath : contextPath + File.separator;
        System.setProperty("web.root", contextPath);
        super.contextInitialized(event);

        // (1)从redis中加载权限对象(role,permission等)的全部缓存
        AbstractMedusaCacheLoader medusaCacheLoader = SpringContextUtils.getBean(AbstractMedusaCacheLoader.class);
        medusaCacheLoader.loadWholeCache();

        // (2)启动redis缓存更新
        SyncCacheMsg msg = new SyncCacheMsg();
        msg.incrementalSyncAll();
        MqUtils.sendSyncMsg(MQConst.TOPIC_SSO_CACHESYNC, msg, "启动缓存同步");
    }

}
