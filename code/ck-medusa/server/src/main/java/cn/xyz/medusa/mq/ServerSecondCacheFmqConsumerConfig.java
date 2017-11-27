package cn.xyz.medusa.mq;

import java.net.UnknownHostException;
import java.util.Collection;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import cn.xyz.chaos.common.utils.SpringContextUtils;
import cn.xyz.chaos.mq.fmq.FmqConsumerConfig;
import cn.xyz.chaos.mq.fmq.wrapper.AbstractMessageHandler;
import cn.xyz.chaos.orm.generator.CollectionUtils;
import cn.xyz.io.admin.auth.api.dto.Adm2PermissionDTO;
import cn.xyz.io.admin.auth.api.dto.Adm2RoleDTO;
import cn.xyz.io.admin.auth.api.dto.AdmUserDTO;
import cn.xyz.medusa.cache.AbstractMedusaCacheLoader;
import cn.xyz.medusa.constants.MQConst;
import cn.xyz.medusa.dto.SecondCacheChangedDTO;
import cn.xyz.medusa.socket.WebSocketServer;
import cn.xyz.medusa.utils.AuthzCacheUtils;
import cn.xyz.medusa.utils.FrontendAppHelper;
import cn.xyz.medusa.utils.MqUtils;

/**
 * <pre>
 * server 二级缓存reload消息消费
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年8月10日 下午2:39:07
 * 
 */

public class ServerSecondCacheFmqConsumerConfig extends FmqConsumerConfig {

    private static Logger log = LoggerFactory.getLogger(ServerSecondCacheFmqConsumerConfig.class);

    public ServerSecondCacheFmqConsumerConfig() throws UnknownHostException {
        super(MQConst.TOPIC_SSO_SECONDCACHESYNC, MqUtils.generateUniqueConsumerGroup(),
                new AbstractMessageHandler<SecondCacheChangedDTO>() {

                    @Override
                    public void doHandleMessage(SecondCacheChangedDTO scChangedDTO) {
                        AbstractMedusaCacheLoader medusaCacheLoader = SpringContextUtils
                                .getBean(AbstractMedusaCacheLoader.class);
                        if (null != scChangedDTO.getIsTotalSync() && scChangedDTO.getIsTotalSync()) {
                            medusaCacheLoader.getOrganCache().invalidateAll();
                            medusaCacheLoader.getUserCache().invalidateAll();
                            medusaCacheLoader.getModuleCache().invalidateAll();
                            medusaCacheLoader.getRoleCache().invalidateAll();
                            medusaCacheLoader.getPermCache().invalidateAll();
                            medusaCacheLoader.getMenuCache().invalidateAll();
                        }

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
                        // 本地缓存发生变化, 需要websocket推送给前端
                        Optional<Set<Long>> userIdsOptional = Optional
                                .ofNullable(getWebSocketUserIdsFromScChangedDTO(scChangedDTO));
                        userIdsOptional.ifPresent((userIds) -> {
                            for (Long userId : userIds) {
                                WebSocketServer.send(String.valueOf(userId),
                                        FrontendAppHelper.toJson(AuthzCacheUtils.getFrontUserDTO(userId)));
                            }
                        });
                    }

                });
    }

    /**
     * 从scChangedDTO对象中获取需要推送的userId集合
     * @param scChangedDTO
     * @return
     */
    private static Set<Long> getWebSocketUserIdsFromScChangedDTO(SecondCacheChangedDTO scChangedDTO) {
        Set<Long> userIds = new HashSet<>();
        Collection<AdmUserDTO> userDTOs = AuthzCacheUtils.getCachedUsers().values();

        if (CollectionUtils.isNotEmpty(userDTOs)) {
            // 如果菜单发生变化, 所有用户都需要推送
            if (CollectionUtils.isNotEmpty(scChangedDTO.getMenuIds())) {
                for (AdmUserDTO userDTO : userDTOs) {
                    if (null != userDTO.getUserId()) {
                        userIds.add(userDTO.getUserId());
                    }
                }
            } else {// 否则, 找到需要推送的用户
                if (CollectionUtils.isNotEmpty(scChangedDTO.getUserIds())) {
                    userIds.addAll(scChangedDTO.getUserIds());
                }

                if (CollectionUtils.isNotEmpty(scChangedDTO.getOrganIds())) {
                    for (AdmUserDTO userDTO : userDTOs) {
                        if (null != userDTO.getUserId() && null != userDTO.getOrganizeId()
                                && scChangedDTO.getOrganIds().contains(userDTO.getOrganizeId())) {
                            userIds.add(userDTO.getUserId());
                        }
                    }
                }

                if (CollectionUtils.isNotEmpty(scChangedDTO.getRoleIds())) {
                    for (AdmUserDTO userDTO : userDTOs) {
                        if (null != userDTO.getUserId() && CollectionUtils.isNotEmpty(userDTO.getRoleIds())) {
                            for (Long roleId : scChangedDTO.getRoleIds()) {
                                if (userDTO.getRoleIds().contains(roleId)) {
                                    userIds.add(userDTO.getUserId());
                                    break;
                                }
                            }

                        }
                    }
                }

                if (CollectionUtils.isNotEmpty(scChangedDTO.getPermIds())) {
                    for (AdmUserDTO userDTO : userDTOs) {
                        if (null != userDTO.getUserId() && CollectionUtils.isNotEmpty(userDTO.getRoleIds())) {
                            LOOP: for (Long roleId : userDTO.getRoleIds()) {
                                Adm2RoleDTO roleDTO = AuthzCacheUtils.getCachedRole(roleId);
                                if (null != roleDTO && CollectionUtils.isNotEmpty(roleDTO.getPermissionIds())) {
                                    for (Long permId : scChangedDTO.getPermIds()) {
                                        if (roleDTO.getPermissionIds().contains(permId)) {
                                            userIds.add(userDTO.getUserId());
                                            break LOOP;
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (CollectionUtils.isNotEmpty(scChangedDTO.getModuleIds())) {
                    for (AdmUserDTO userDTO : userDTOs) {
                        if (null != userDTO.getUserId() && CollectionUtils.isNotEmpty(userDTO.getRoleIds())) {
                            LOOP: for (Long roleId : userDTO.getRoleIds()) {
                                Adm2RoleDTO roleDTO = AuthzCacheUtils.getCachedRole(roleId);
                                if (null != roleDTO && CollectionUtils.isNotEmpty(roleDTO.getPermissionIds())) {
                                    for (Long permId : scChangedDTO.getPermIds()) {
                                        Adm2PermissionDTO permDTO = AuthzCacheUtils.getCachedPerm(permId);
                                        if (null != permDTO && null != permDTO.getModuleId()) {
                                            userIds.add(userDTO.getUserId());
                                            break LOOP;
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        return userIds;
    }

    public static void main(String[] args) throws Exception {
        String uniqueGroup = MqUtils.generateUniqueConsumerGroup();
        System.out.println(uniqueGroup);
    }

}
