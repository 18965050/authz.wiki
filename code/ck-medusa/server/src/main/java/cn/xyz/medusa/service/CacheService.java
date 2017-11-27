package cn.xyz.medusa.service;

import org.springframework.stereotype.Service;

import cn.xyz.chaos.mvc.web.api.BaseLogComponent;
import cn.xyz.medusa.authc.entity.SyncCacheMsg;
import cn.xyz.medusa.constants.MQConst;
import cn.xyz.medusa.utils.MqUtils;

/**
 * <pre>
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年9月6日 上午9:53:50
 * 
 */
@Service
public class CacheService extends BaseLogComponent {

    public void syncCache() {
        SyncCacheMsg cacheMsg = new SyncCacheMsg();
        cacheMsg.totalSyncAll();
        MqUtils.sendSyncMsg(MQConst.TOPIC_SSO_CACHESYNC, cacheMsg, "启动缓存增量同步");
    }

}
