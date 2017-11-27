package cn.xyz.medusa.mq;

import java.net.InetAddress;
import java.net.UnknownHostException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import cn.xyz.chaos.common.utils.ConfigUtils;
import cn.xyz.chaos.common.utils.SpringContextUtils;
import cn.xyz.chaos.mq.fmq.FmqConsumerConfig;
import cn.xyz.chaos.mq.fmq.wrapper.AbstractMessageHandler;
import cn.xyz.chaos.orm.generator.CollectionUtils;
import cn.xyz.medusa.cache.AbstractMedusaCacheLoader;
import cn.xyz.medusa.constants.MQConst;
import cn.xyz.medusa.constants.MedusaConstants;
import cn.xyz.medusa.dto.SecondCacheChangedDTO;

/**
 * <pre>
 * 二级缓存reload消息消费
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年8月10日 下午2:39:07
 * 
 */

public class SecondCacheFmqConsumerConfig extends FmqConsumerConfig {

    private static Logger log = LoggerFactory.getLogger(SecondCacheFmqConsumerConfig.class);

    public SecondCacheFmqConsumerConfig() throws UnknownHostException {
        super(MQConst.TOPIC_SSO_SECONDCACHESYNC, generateUniqueConsumerGroup(),
                new AbstractMessageHandler<SecondCacheChangedDTO>() {

                    @Override
                    public void doHandleMessage(SecondCacheChangedDTO scChangedDTO) {
                        AbstractMedusaCacheLoader medusaCacheLoader = SpringContextUtils
                                .getBean(AbstractMedusaCacheLoader.class);
                        if (null != scChangedDTO.getIsTotalSync() && scChangedDTO.getIsTotalSync()) {
                            if (medusaCacheLoader.getIsServer()) {
                                medusaCacheLoader.getOrganCache().invalidateAll();
                                medusaCacheLoader.getModuleCache().invalidateAll();
                            }
                            medusaCacheLoader.getUserCache().invalidateAll();
                            medusaCacheLoader.getRoleCache().invalidateAll();
                            medusaCacheLoader.getPermCache().invalidateAll();
                            medusaCacheLoader.getMenuCache().invalidateAll();
                        }

                        if (medusaCacheLoader.getIsServer()) {
                            if (CollectionUtils.isNotEmpty(scChangedDTO.getOrganIds())) {
                                for (Long organId : scChangedDTO.getOrganIds()) {
                                    medusaCacheLoader.reloadSingleOrganCache(organId);
                                }
                            }
                            if (CollectionUtils.isNotEmpty(scChangedDTO.getModuleIds())) {
                                for (Long moduleId : scChangedDTO.getModuleIds()) {
                                    medusaCacheLoader.reloadSingleModuleCache(moduleId);
                                }
                            }
                        }

                        if (CollectionUtils.isNotEmpty(scChangedDTO.getUserIds())) {
                            for (Long userId : scChangedDTO.getUserIds()) {
                                medusaCacheLoader.reloadSingleUserCache(userId);
                            }
                        }
                        if (CollectionUtils.isNotEmpty(scChangedDTO.getRoleIds())) {
                            for (Long roleId : scChangedDTO.getRoleIds()) {
                                medusaCacheLoader.reloadSingleRoleCache(roleId);
                            }
                        }
                        if (CollectionUtils.isNotEmpty(scChangedDTO.getPermIds())) {
                            for (Long permId : scChangedDTO.getPermIds()) {
                                medusaCacheLoader.reloadSinglePermCache(permId);
                            }
                        }
                        if (CollectionUtils.isNotEmpty(scChangedDTO.getMenuIds())) {
                            for (Long menuId : scChangedDTO.getMenuIds()) {
                                medusaCacheLoader.reloadSingleMenuCache(menuId);
                            }
                        }
                    }

                });
    }

    /**
     * <pre>
     * 生成进程唯一的consumerGroup
     * 不同于session的consumerGroup(session是应用共享的.一个应用, 不管部署多少个进程, 只需要一个consumerGroup即可)
     * </pre>
     * 
     * @return
     * @throws UnknownHostException
     */
    private static String generateUniqueConsumerGroup() throws UnknownHostException {
        String localIP = InetAddress.getLocalHost().getHostAddress();
        return MQConst.CONSUMER_GROUP_ID_PREFIX + ConfigUtils.getProperty(MedusaConstants.COMMON_APP_NAME) + "_"
                + localIP;
    }

    public static void main(String[] args) throws Exception {
        String uniqueGroup = generateUniqueConsumerGroup();
        System.out.println(uniqueGroup);
    }

}
