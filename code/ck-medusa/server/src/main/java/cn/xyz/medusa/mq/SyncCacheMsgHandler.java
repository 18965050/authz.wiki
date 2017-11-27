package cn.xyz.medusa.mq;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import cn.xyz.chaos.common.utils.SpringContextUtils;
import cn.xyz.chaos.mq.fmq.wrapper.AbstractMessageHandler;
import cn.xyz.medusa.authc.entity.SyncCacheMsg;
import cn.xyz.medusa.cache.SyncCacheService;

/**
 * <pre>
 * redis cache同步消息处理
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年8月9日 下午4:19:41
 * 
 */

public class SyncCacheMsgHandler extends AbstractMessageHandler<SyncCacheMsg> {

    private Logger log = LoggerFactory.getLogger(getClass());

    @Override
    public void doHandleMessage(SyncCacheMsg syncCacheMsg) {
        SyncCacheService syncCacheService = SpringContextUtils.getBean(SyncCacheService.class);
        syncCacheService.syncCache(syncCacheMsg);
    }

}
