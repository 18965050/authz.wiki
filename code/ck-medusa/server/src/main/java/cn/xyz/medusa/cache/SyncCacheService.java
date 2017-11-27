package cn.xyz.medusa.cache;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springside.modules.nosql.redis.JedisTemplate;
import org.springside.modules.nosql.redis.JedisTemplate.JedisAction;
import org.springside.modules.nosql.redis.JedisTemplate.JedisActionNoResult;

import cn.xyz.chaos.common.utils.ConfigUtils;
import cn.xyz.io.admin.auth.api.Adm2MenuProvider;
import cn.xyz.io.admin.auth.api.Adm2ModuleProvider;
import cn.xyz.io.admin.auth.api.Adm2PermissionProvider;
import cn.xyz.io.admin.auth.api.Adm2RoleProvider;
import cn.xyz.io.admin.auth.api.AdmOrganizeProvider;
import cn.xyz.io.admin.auth.api.AdmUserProvider;
import cn.xyz.io.admin.auth.api.constant.AuthConstants;
import cn.xyz.io.admin.auth.api.dto.Adm2MenuDTO;
import cn.xyz.io.admin.auth.api.dto.Adm2MenuQueryDTO;
import cn.xyz.io.admin.auth.api.dto.Adm2ModuleDTO;
import cn.xyz.io.admin.auth.api.dto.Adm2ModuleQueryDTO;
import cn.xyz.io.admin.auth.api.dto.Adm2PermissionDTO;
import cn.xyz.io.admin.auth.api.dto.Adm2PermissionQueryDTO;
import cn.xyz.io.admin.auth.api.dto.Adm2RoleDTO;
import cn.xyz.io.admin.auth.api.dto.Adm2RolePermRelateQueryDTO;
import cn.xyz.io.admin.auth.api.dto.Adm2RoleQueryDTO;
import cn.xyz.io.admin.auth.api.dto.Adm2UserRoleRelateQueryDTO;
import cn.xyz.io.admin.auth.api.dto.AdmOrganizeDTO;
import cn.xyz.io.admin.auth.api.dto.AdmOrganizeQueryDTO;
import cn.xyz.io.admin.auth.api.dto.AdmUserDTO;
import cn.xyz.io.admin.auth.api.dto.AdmUserQueryDTO;
import cn.xyz.io.admin.auth.api.dto.SimpleAdm2RolePermRelateDTO;
import cn.xyz.io.admin.auth.api.dto.SimpleAdm2UserRoleRelateDTO;
import cn.xyz.medusa.authc.UserMenuRelateService;
import cn.xyz.medusa.authc.entity.SyncCacheMsg;
import cn.xyz.medusa.authc.entity.SyncUpdateTime;
import cn.xyz.medusa.constants.MQConst;
import cn.xyz.medusa.constants.MedusaAuthConstants;
import cn.xyz.medusa.constants.MedusaConstants;
import cn.xyz.medusa.dto.SecondCacheChangedDTO;
import cn.xyz.medusa.utils.CollectionUtils;
import cn.xyz.medusa.utils.FrontendAppHelper;
import cn.xyz.medusa.utils.MqUtils;
import cn.xyz.medusa.utils.StringUtils;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.Pipeline;

/**
 * <pre>
 * 同步缓存服务
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年8月9日 上午9:17:49
 *
 */
@Service
public class SyncCacheService {

    @Autowired
    private JedisTemplate jedisTemplate;

    @Autowired
    private AdmUserProvider userProvider;

    @Autowired
    private AdmOrganizeProvider organProvider;

    @Autowired
    private Adm2RoleProvider roleProvider;

    @Autowired
    private Adm2PermissionProvider permissionProvider;

    @Autowired
    private Adm2ModuleProvider moduleProvider;

    @Autowired
    private Adm2MenuProvider menuProvider;

    @Autowired
    private UserMenuRelateService userMenuRelateService;

    private Logger log = LoggerFactory.getLogger(getClass());

    /**
     * 是否全量缓存同步可用(即当前不存在进行中的全量缓存同步)
     * @return
     */
    public Boolean isTotalSyncAvailable() {
        return this.jedisTemplate.execute(new JedisAction<Boolean>() {
            @Override
            public Boolean action(Jedis jedis) {
                jedis.select(Integer.valueOf(ConfigUtils.getProperty(MedusaConstants.COMMON_REDIS_DATABASE)));
                String totalSyncFlag = jedis.get(MedusaAuthConstants.TOTAL_SYNCCACHE_FLAG);
                return StringUtils.isBlank(totalSyncFlag)
                        || totalSyncFlag.equals(MedusaAuthConstants.TOTAL_SYNCCACHE_FLAG_COMMIT);
            }
        });
    }

    /**
     * 开始全量缓存同步
     */
    public void beginTotalSync() {
        this.jedisTemplate.execute(new JedisActionNoResult() {
            @Override
            public void action(Jedis jedis) {
                jedis.select(Integer.valueOf(ConfigUtils.getProperty(MedusaConstants.COMMON_REDIS_DATABASE)));
                jedis.setex(MedusaAuthConstants.TOTAL_SYNCCACHE_FLAG, MedusaAuthConstants.TOTAL_SYNCCACHE_FLAG_EXPIRE,
                        MedusaAuthConstants.TOTAL_SYNCCACHE_FLAG_PROCESS);
            }
        });
    }

    /**
     * 提交全量缓存同步
     */
    public void commitTotalSync() {
        this.jedisTemplate.execute(new JedisActionNoResult() {
            @Override
            public void action(Jedis jedis) {
                jedis.select(Integer.valueOf(ConfigUtils.getProperty(MedusaConstants.COMMON_REDIS_DATABASE)));
                jedis.setex(MedusaAuthConstants.TOTAL_SYNCCACHE_FLAG, MedusaAuthConstants.TOTAL_SYNCCACHE_FLAG_EXPIRE,
                        MedusaAuthConstants.TOTAL_SYNCCACHE_FLAG_COMMIT);
            }
        });
    }

    /**
     * 同步缓存(db->redis)
     */
    public void syncCache(SyncCacheMsg syncCacheMsg) {
        SecondCacheChangedDTO scChangedDTO = new SecondCacheChangedDTO();
        try {
            SyncUpdateTime syncUpdateTime = null;
            if (syncCacheMsg.isTotalSync()) {
                this.beginTotalSync();
                syncUpdateTime = new SyncUpdateTime();
                // 先清空redis缓存
                this.jedisTemplate.execute(new JedisActionNoResult() {
                    @Override
                    public void action(Jedis jedis) {
                        jedis.select(Integer.valueOf(ConfigUtils.getProperty(MedusaConstants.COMMON_REDIS_DATABASE)));
                        jedis.del(MedusaAuthConstants.CACHE_ORGAN_KEY, MedusaAuthConstants.CACHE_USER_KEY,
                                MedusaAuthConstants.CACHE_ROLE_KEY, MedusaAuthConstants.CACHE_MODULE_KEY,
                                MedusaAuthConstants.CACHE_PERMISSION_KEY, MedusaAuthConstants.CACHE_MENU_KEY,
                                MedusaAuthConstants.SYNCCACHE_KEY);
                    }
                });
                scChangedDTO.setIsTotalSync(Boolean.TRUE);
            } else {
                syncUpdateTime = this.jedisTemplate.execute(new JedisAction<SyncUpdateTime>() {

                    @Override
                    public SyncUpdateTime action(Jedis jedis) {
                        SyncUpdateTime syncUpdateTime = new SyncUpdateTime();
                        jedis.select(Integer.valueOf(ConfigUtils.getProperty(MedusaConstants.COMMON_REDIS_DATABASE)));
                        Optional<Map<String, String>> updateTimeMapOptioal = Optional
                                .ofNullable(jedis.hgetAll(MedusaAuthConstants.SYNCCACHE_KEY));
                        updateTimeMapOptioal.ifPresent(updateTimeMap -> {
                            if (StringUtils.isNotBlank(updateTimeMap.get(MedusaAuthConstants.SYNCCACHE_ORGAN_FIELD))) {
                                syncUpdateTime.setOrganUpdateTime(new Date(
                                        Long.valueOf(updateTimeMap.get(MedusaAuthConstants.SYNCCACHE_ORGAN_FIELD))));
                            }
                            if (StringUtils.isNotBlank(updateTimeMap.get(MedusaAuthConstants.SYNCCACHE_USER_FIELD))) {
                                syncUpdateTime.setUserUpdateTime(new Date(
                                        Long.valueOf(updateTimeMap.get(MedusaAuthConstants.SYNCCACHE_USER_FIELD))));
                            }
                            if (StringUtils.isNotBlank(updateTimeMap.get(MedusaAuthConstants.SYNCCACHE_ROLE_FIELD))) {
                                syncUpdateTime.setRoleUpdateTime(new Date(
                                        Long.valueOf(updateTimeMap.get(MedusaAuthConstants.SYNCCACHE_ROLE_FIELD))));
                            }
                            if (StringUtils.isNotBlank(updateTimeMap.get(MedusaAuthConstants.SYNCCACHE_MODULE_FIELD))) {
                                syncUpdateTime.setModuleUpdateTime(new Date(
                                        Long.valueOf(updateTimeMap.get(MedusaAuthConstants.SYNCCACHE_MODULE_FIELD))));
                            }
                            if (StringUtils
                                    .isNotBlank(updateTimeMap.get(MedusaAuthConstants.SYNCCACHE_PERMISSION_FIELD))) {
                                syncUpdateTime.setPermissionUpdateTime(new Date(Long
                                        .valueOf(updateTimeMap.get(MedusaAuthConstants.SYNCCACHE_PERMISSION_FIELD))));
                            }
                            if (StringUtils.isNotBlank(updateTimeMap.get(MedusaAuthConstants.SYNCCACHE_MENU_FIELD))) {
                                syncUpdateTime.setMenuUpdateTime(new Date(
                                        Long.valueOf(updateTimeMap.get(MedusaAuthConstants.SYNCCACHE_MENU_FIELD))));
                            }
                            if (StringUtils
                                    .isNotBlank(updateTimeMap.get(MedusaAuthConstants.SYNCCACHE_USERROLE_FIELD))) {
                                syncUpdateTime.setUserRoleUpdateTime(new Date(
                                        Long.valueOf(updateTimeMap.get(MedusaAuthConstants.SYNCCACHE_USERROLE_FIELD))));
                            }
                            if (StringUtils
                                    .isNotBlank(updateTimeMap.get(MedusaAuthConstants.SYNCCACHE_ROLEPERM_FIELD))) {
                                syncUpdateTime.setRolePermissionUpdateTime(new Date(
                                        Long.valueOf(updateTimeMap.get(MedusaAuthConstants.SYNCCACHE_ROLEPERM_FIELD))));
                            }

                        });
                        return syncUpdateTime;
                    }

                });
            }

            // 是否需要用户关联菜单
            boolean needRelateMenu = false;
            /**
             * <pre>
             * 需要关联菜单的用户Id集合,当needRelateMenu为true时:
             * (1) 如果relateMenuUserIds为空集合, 表示所有用户都需要重新关联菜单
             * (2) 否则, 只有指定用户需要重新关联菜单
             * </pre>
             */
            Set<Long> relateMenuUserIds = new HashSet<>();
            if (syncCacheMsg.isSyncOrgan()) {
                AdmOrganizeQueryDTO organQueryDTO = new AdmOrganizeQueryDTO();
                if (null != syncUpdateTime.getOrganUpdateTime()) {
                    organQueryDTO.setUpdateTimeGt(syncUpdateTime.getOrganUpdateTime());
                }
                List<AdmOrganizeDTO> organDTOs = this.organProvider.queryBySelective(organQueryDTO);
                if (CollectionUtils.isNotEmpty(organDTOs)) {
                    Optional<AdmOrganizeDTO> organUpdateTimeOptional = organDTOs.stream()
                            .reduce((organDTO1, organDTO2) -> {
                                return organDTO1.getModifyTime().compareTo(organDTO2.getModifyTime()) > 0 ? organDTO1
                                        : organDTO2;
                            });

                    this.jedisTemplate.execute(new JedisActionNoResult() {
                        @Override
                        public void action(Jedis jedis) {
                            jedis.select(
                                    Integer.valueOf(ConfigUtils.getProperty(MedusaConstants.COMMON_REDIS_DATABASE)));
                            final Pipeline p = jedis.pipelined();
                            organDTOs.forEach((organDTO) -> {
                                p.hset(MedusaAuthConstants.CACHE_ORGAN_KEY,
                                        MedusaAuthConstants.CACHE_ORGAN_FIELD_PREFIX + organDTO.getOrganizeId(),
                                        FrontendAppHelper.toJson(organDTO));
                            });
                            organUpdateTimeOptional.ifPresent((organDTO) -> {
                                p.hset(MedusaAuthConstants.SYNCCACHE_KEY, MedusaAuthConstants.SYNCCACHE_ORGAN_FIELD,
                                        String.valueOf(organDTO.getModifyTime().getTime()));
                            });
                            p.sync();
                        }

                    });

                    organDTOs.forEach((organDTO) -> {
                        if (null != organDTO.getOrganizeId()) {
                            scChangedDTO.getOrganIds().add(organDTO.getOrganizeId());
                        }
                    });
                }
            }

            if (syncCacheMsg.isSyncUser()) {
                AdmUserQueryDTO userQueryDTO = new AdmUserQueryDTO();
                if (null != syncUpdateTime.getUserUpdateTime()) {
                    userQueryDTO.setModifyTimeGt(syncUpdateTime.getUserUpdateTime());
                }

                List<AdmUserDTO> userDTOs = this.userProvider.queryExtBySelective(userQueryDTO);
                if (CollectionUtils.isNotEmpty(userDTOs)) {
                    needRelateMenu = true; /** 存在用户loginname发生变化的情况 **/
                    Optional<AdmUserDTO> userUpdateTimeOptional = userDTOs.stream().reduce((userDTO1, userDTO2) -> {
                        return userDTO1.getModifyTime().compareTo(userDTO2.getModifyTime()) > 0 ? userDTO1 : userDTO2;
                    });

                    this.jedisTemplate.execute(new JedisActionNoResult() {
                        @Override
                        public void action(Jedis jedis) {
                            jedis.select(
                                    Integer.valueOf(ConfigUtils.getProperty(MedusaConstants.COMMON_REDIS_DATABASE)));
                            userDTOs.forEach((userDTO) -> {
                                // 注意: 不能jedis和pipeline混用,否则会抛出异常
                                String userJson = jedis.hget(MedusaAuthConstants.CACHE_USER_KEY,
                                        MedusaAuthConstants.CACHE_USER_FIELD_PREFIX + userDTO.getUserId());
                                if (StringUtils.isNotBlank(userJson)) {
                                    AdmUserDTO oriUserDTO = FrontendAppHelper.fromJson(userJson, AdmUserDTO.class);
                                    userDTO.setRoleIds(oriUserDTO.getRoleIds());
                                    userDTO.setMenuIds(oriUserDTO.getMenuIds());
                                }
                                jedis.hset(MedusaAuthConstants.CACHE_USER_KEY,
                                        MedusaAuthConstants.CACHE_USER_FIELD_PREFIX + userDTO.getUserId(),
                                        FrontendAppHelper.toJson(userDTO));
                            });
                            userUpdateTimeOptional.ifPresent((userDTO) -> {
                                jedis.hset(MedusaAuthConstants.SYNCCACHE_KEY, MedusaAuthConstants.SYNCCACHE_USER_FIELD,
                                        String.valueOf(userDTO.getModifyTime().getTime()));
                            });
                        }

                    });

                    userDTOs.forEach((userDTO) -> {
                        if (null != userDTO.getUserId()) {
                            scChangedDTO.getUserIds().add(userDTO.getUserId());
                            // 可能存在用户登录名(loginname)变更的情况,此种情况下菜单需要重新鉴权
                            relateMenuUserIds.add(userDTO.getUserId());
                        }
                    });
                }
            }

            if (syncCacheMsg.isSyncRole()) {
                Adm2RoleQueryDTO roleQueryDTO = new Adm2RoleQueryDTO();
                if (null != syncUpdateTime.getRoleUpdateTime()) {
                    roleQueryDTO.setModifyTimeGt(syncUpdateTime.getRoleUpdateTime());
                }
                List<Adm2RoleDTO> roleDTOs = this.roleProvider.queryBySelective(roleQueryDTO);
                if (CollectionUtils.isNotEmpty(roleDTOs)) {
                    needRelateMenu = true; /** 存在角色key发生变化的情况 **/
                    Optional<Adm2RoleDTO> roleUpdateTimeOptional = roleDTOs.stream().reduce((roleDTO1, roleDTO2) -> {
                        return roleDTO1.getModifyTime().compareTo(roleDTO2.getModifyTime()) > 0 ? roleDTO1 : roleDTO2;
                    });

                    this.jedisTemplate.execute(new JedisActionNoResult() {
                        @Override
                        public void action(Jedis jedis) {
                            jedis.select(
                                    Integer.valueOf(ConfigUtils.getProperty(MedusaConstants.COMMON_REDIS_DATABASE)));
                            roleDTOs.forEach((roleDTO) -> {
                                String roleJson = jedis.hget(MedusaAuthConstants.CACHE_ROLE_KEY,
                                        MedusaAuthConstants.CACHE_ROLE_FIELD_PREFIX + roleDTO.getRoleId());
                                if (StringUtils.isNotBlank(roleJson)) {
                                    Adm2RoleDTO oriRoleDTO = FrontendAppHelper.fromJson(roleJson, Adm2RoleDTO.class);
                                    roleDTO.setPermissionIds(oriRoleDTO.getPermissionIds());
                                }
                                jedis.hset(MedusaAuthConstants.CACHE_ROLE_KEY,
                                        MedusaAuthConstants.CACHE_ROLE_FIELD_PREFIX + roleDTO.getRoleId(),
                                        FrontendAppHelper.toJson(roleDTO));
                            });
                            roleUpdateTimeOptional.ifPresent((roleDTO) -> {
                                jedis.hset(MedusaAuthConstants.SYNCCACHE_KEY, MedusaAuthConstants.SYNCCACHE_ROLE_FIELD,
                                        String.valueOf(roleDTO.getModifyTime().getTime()));
                            });
                        }

                    });

                    roleDTOs.forEach((roleDTO) -> {
                        if (null != roleDTO.getRoleId()) {
                            scChangedDTO.getRoleIds().add(roleDTO.getRoleId());
                            // 可能存在角色key变更的情况,此种情况下菜单需要重新鉴权
                            relateMenuUserIds.addAll(getUserIdsByRoleIdFromCache(roleDTO.getRoleId()));
                        }
                    });
                }
            }

            if (syncCacheMsg.isSyncModule()) {
                Adm2ModuleQueryDTO moduleQueryDTO = new Adm2ModuleQueryDTO();
                if (null != syncUpdateTime.getModuleUpdateTime()) {
                    moduleQueryDTO.setModifyTimeGt(syncUpdateTime.getModuleUpdateTime());
                }
                List<Adm2ModuleDTO> moduleDTOs = this.moduleProvider.queryBySelective(moduleQueryDTO);
                if (CollectionUtils.isNotEmpty(moduleDTOs)) {
                    Optional<Adm2ModuleDTO> moduleUpdateTimeOptional = moduleDTOs.stream()
                            .reduce((mouleDTO1, mouleDTO2) -> {
                                return mouleDTO1.getModifyTime().compareTo(mouleDTO2.getModifyTime()) > 0 ? mouleDTO1
                                        : mouleDTO2;
                            });

                    this.jedisTemplate.execute(new JedisActionNoResult() {
                        @Override
                        public void action(Jedis jedis) {
                            jedis.select(
                                    Integer.valueOf(ConfigUtils.getProperty(MedusaConstants.COMMON_REDIS_DATABASE)));
                            final Pipeline p = jedis.pipelined();
                            moduleDTOs.forEach((moduleDTO) -> {
                                p.hset(MedusaAuthConstants.CACHE_MODULE_KEY,
                                        MedusaAuthConstants.CACHE_MODULE_FIELD_PREFIX + moduleDTO.getModuleId(),
                                        FrontendAppHelper.toJson(moduleDTO));
                            });
                            moduleUpdateTimeOptional.ifPresent((moduleDTO) -> {
                                p.hset(MedusaAuthConstants.SYNCCACHE_KEY, MedusaAuthConstants.SYNCCACHE_MODULE_FIELD,
                                        String.valueOf(moduleDTO.getModifyTime().getTime()));
                            });
                            p.sync();
                        }

                    });

                    moduleDTOs.forEach((moduleDTO) -> {
                        if (null != moduleDTO.getModuleId()) {
                            scChangedDTO.getModuleIds().add(moduleDTO.getModuleId());
                        }
                    });
                }
            }

            if (syncCacheMsg.isSyncPerm()) {
                Adm2PermissionQueryDTO permQueryDTO = new Adm2PermissionQueryDTO();
                if (null != syncUpdateTime.getPermissionUpdateTime()) {
                    permQueryDTO.setModifyTimeGt(syncUpdateTime.getPermissionUpdateTime());
                }
                List<Adm2PermissionDTO> permissionDTOs = this.permissionProvider.queryBySelective(permQueryDTO);
                if (CollectionUtils.isNotEmpty(permissionDTOs)) {
                    needRelateMenu = true; /** 存在权限表达式发生变化的情况 **/
                    Optional<Adm2PermissionDTO> permissionUpdateTimeOptional = permissionDTOs.stream()
                            .reduce((permDTO1, permDTO2) -> {
                                return permDTO1.getModifyTime().compareTo(permDTO2.getModifyTime()) > 0 ? permDTO1
                                        : permDTO2;
                            });

                    this.jedisTemplate.execute(new JedisActionNoResult() {
                        @Override
                        public void action(Jedis jedis) {
                            jedis.select(
                                    Integer.valueOf(ConfigUtils.getProperty(MedusaConstants.COMMON_REDIS_DATABASE)));
                            final Pipeline p = jedis.pipelined();
                            permissionDTOs.forEach((permDTO) -> {
                                p.hset(MedusaAuthConstants.CACHE_PERMISSION_KEY,
                                        MedusaAuthConstants.CACHE_PERMISSION_FIELD_PREFIX + permDTO.getPermissionId(),
                                        FrontendAppHelper.toJson(permDTO));
                            });
                            permissionUpdateTimeOptional.ifPresent((permDTO) -> {
                                p.hset(MedusaAuthConstants.SYNCCACHE_KEY,
                                        MedusaAuthConstants.SYNCCACHE_PERMISSION_FIELD,
                                        String.valueOf(permDTO.getModifyTime().getTime()));
                            });
                            p.sync();
                        }

                    });

                    permissionDTOs.forEach((permissionDTO) -> {
                        if (null != permissionDTO.getPermissionId()) {
                            scChangedDTO.getPermIds().add(permissionDTO.getPermissionId());
                            // 可能存在权限表达式(permExpr)变更的情况,此种情况下菜单需要重新鉴权
                            relateMenuUserIds.addAll(getUserIdsByPermIdFromCache(permissionDTO.getPermissionId()));
                        }
                    });
                }
            }

            /**
             * <pre>
             * 注意: 关联关系删除和上面的实体对象删除不一样
             * 实体对象删除是逻辑删除(status变更), 而关联关系删除是物理删除
             * 为保证关联关系删除后能正确通过关系中的UPDATE_TIME找到变更的关系, 要求:
             * (1) 所有对关系的修改都是先删除, 后添加的操作, 且UPDATE_TIME为当前时间
             * (2) 如果解除关联关系,也要求必须插入一条-1的记录,UPDATE_TIME为当前时间, 便于同步时好定位哪些关系发生了变化
             * </pre>
             */
            if (syncCacheMsg.isSyncUserRole()) {
                Adm2UserRoleRelateQueryDTO userRoleQueryDTO = new Adm2UserRoleRelateQueryDTO();
                if (null != syncUpdateTime.getUserRoleUpdateTime()) {
                    userRoleQueryDTO.setModifyTimeGt(syncUpdateTime.getUserRoleUpdateTime());
                }
                List<SimpleAdm2UserRoleRelateDTO> userRoleRelateDTOs = this.userProvider
                        .queryUserRoleRelationBySelective2(userRoleQueryDTO);
                if (CollectionUtils.isNotEmpty(userRoleRelateDTOs)) {
                    needRelateMenu = true;
                    Map<Long, Set<Long>> userRoleMap = new HashMap<>();
                    userRoleRelateDTOs.forEach((userRoleRelateDTO) -> {
                        Optional<List<String>> roleIdListOptional = Optional
                                .ofNullable(Arrays.asList(userRoleRelateDTO.getRoleIds().split(",")));
                        roleIdListOptional.ifPresent((roleIdList) -> {
                            Set<Long> roleIdSet = roleIdList.stream().map((roleId) -> {
                                return Long.valueOf(roleId);
                            }).collect(Collectors.toSet());
                            userRoleMap.put(userRoleRelateDTO.getUserId(), roleIdSet);
                        });
                    });

                    Optional<SimpleAdm2UserRoleRelateDTO> userRoleRelateDTOOptinoal = userRoleRelateDTOs.stream()
                            .reduce((userRoleRelateDTO1, userRoleRelateDTO2) -> {
                                return userRoleRelateDTO1.getModifyTime()
                                        .compareTo(userRoleRelateDTO2.getModifyTime()) > 0 ? userRoleRelateDTO1
                                                : userRoleRelateDTO2;
                            });

                    this.jedisTemplate.execute(new JedisActionNoResult() {
                        @Override
                        public void action(Jedis jedis) {
                            jedis.select(
                                    Integer.valueOf(ConfigUtils.getProperty(MedusaConstants.COMMON_REDIS_DATABASE)));
                            List<AdmUserDTO> userDTOs = new ArrayList<>();
                            for (Long userId : userRoleMap.keySet()) {
                                String userJson = jedis.hget(MedusaAuthConstants.CACHE_USER_KEY,
                                        MedusaAuthConstants.CACHE_USER_FIELD_PREFIX + userId);
                                if (StringUtils.isNotBlank(userJson)) {
                                    AdmUserDTO userDTO = FrontendAppHelper.fromJson(userJson, AdmUserDTO.class);
                                    // 判断roleId是否为PSEUDO_ID,是的话表示用户未绑定任何角色
                                    Set<Long> roleIdSet = userRoleMap.get(userId);
                                    // 注意: 这里不是增量更新. 当修改用户角色绑定关系时, 此用户所绑定的所有角色都会更新UPDATE_TIME
                                    if (roleIdSet.contains(AuthConstants.PSEUDO_ID)) {
                                        userDTO.setRoleIds(null);
                                    } else {
                                        userDTO.setRoleIds(roleIdSet);
                                    }
                                    userDTOs.add(userDTO);
                                }
                            }
                            final Pipeline p = jedis.pipelined();
                            userDTOs.forEach((userDTO -> {
                                p.hset(MedusaAuthConstants.CACHE_USER_KEY,
                                        MedusaAuthConstants.CACHE_USER_FIELD_PREFIX + userDTO.getUserId(),
                                        FrontendAppHelper.toJson(userDTO));
                            }));

                            userRoleRelateDTOOptinoal.ifPresent((userRoleDTO) -> {
                                p.hset(MedusaAuthConstants.SYNCCACHE_KEY, MedusaAuthConstants.SYNCCACHE_USERROLE_FIELD,
                                        String.valueOf(userRoleDTO.getModifyTime().getTime()));
                            });

                            p.sync();
                        }
                    });

                    userRoleRelateDTOs.forEach((userRoleDTO) -> {
                        if (null != userRoleDTO.getUserId()) {
                            scChangedDTO.getUserIds().add(userRoleDTO.getUserId());
                            relateMenuUserIds.add(userRoleDTO.getUserId());
                        }
                    });

                }
            }

            if (syncCacheMsg.isSyncRolePerm()) {
                Adm2RolePermRelateQueryDTO rolePermQueryDTO = new Adm2RolePermRelateQueryDTO();
                if (null != syncUpdateTime.getRolePermissionUpdateTime()) {
                    rolePermQueryDTO.setModifyTimeGt(syncUpdateTime.getRolePermissionUpdateTime());
                }

                List<SimpleAdm2RolePermRelateDTO> rolePermRelateDTOs = this.roleProvider
                        .queryRolePermRelationBySelective2(rolePermQueryDTO);
                if (CollectionUtils.isNotEmpty(rolePermRelateDTOs)) {
                    needRelateMenu = true;
                    Map<Long, Set<Long>> rolePermMap = new HashMap<>();
                    rolePermRelateDTOs.forEach((rolePermRelateDTO) -> {
                        Optional<List<String>> permIdListOptional = Optional
                                .ofNullable(Arrays.asList(rolePermRelateDTO.getPermIds().split(",")));
                        permIdListOptional.ifPresent((permIdList) -> {
                            Set<Long> permIdSet = permIdList.stream().map((permId) -> {
                                return Long.valueOf(permId);
                            }).collect(Collectors.toSet());
                            rolePermMap.put(rolePermRelateDTO.getRoleId(), permIdSet);
                        });
                    });

                    Optional<SimpleAdm2RolePermRelateDTO> rolePermRelateDTOOptinoal = rolePermRelateDTOs.stream()
                            .reduce((rolePermRelateDTO1, rolePermRelateDTO2) -> {
                                return rolePermRelateDTO1.getModifyTime()
                                        .compareTo(rolePermRelateDTO2.getModifyTime()) > 0 ? rolePermRelateDTO1
                                                : rolePermRelateDTO2;
                            });

                    this.jedisTemplate.execute(new JedisActionNoResult() {
                        @Override
                        public void action(Jedis jedis) {
                            jedis.select(
                                    Integer.valueOf(ConfigUtils.getProperty(MedusaConstants.COMMON_REDIS_DATABASE)));
                            List<Adm2RoleDTO> roleDTOs = new ArrayList<>();
                            for (Long roleId : rolePermMap.keySet()) {
                                String roleJson = jedis.hget(MedusaAuthConstants.CACHE_ROLE_KEY,
                                        MedusaAuthConstants.CACHE_ROLE_FIELD_PREFIX + roleId);
                                if (StringUtils.isNotBlank(roleJson)) {
                                    Adm2RoleDTO roleDTO = FrontendAppHelper.fromJson(roleJson, Adm2RoleDTO.class);
                                    Set<Long> permIdSet = rolePermMap.get(roleId);
                                    // 注意: 这里不是增量更新. 当修改角色权限绑定关系时, 此角色所绑定的所有权限都会更新UPDATE_TIME
                                    if (permIdSet.contains(AuthConstants.PSEUDO_ID)) {
                                        roleDTO.setPermissionIds(null);
                                    } else {
                                        roleDTO.setPermissionIds(permIdSet);
                                    }

                                    roleDTOs.add(roleDTO);
                                }
                            }
                            final Pipeline p = jedis.pipelined();
                            roleDTOs.forEach((roleDTO -> {
                                p.hset(MedusaAuthConstants.CACHE_ROLE_KEY,
                                        MedusaAuthConstants.CACHE_ROLE_FIELD_PREFIX + roleDTO.getRoleId(),
                                        FrontendAppHelper.toJson(roleDTO));
                            }));

                            rolePermRelateDTOOptinoal.ifPresent((rolePermDTO) -> {
                                p.hset(MedusaAuthConstants.SYNCCACHE_KEY, MedusaAuthConstants.SYNCCACHE_ROLEPERM_FIELD,
                                        String.valueOf(rolePermDTO.getModifyTime().getTime()));
                            });

                            p.sync();
                        }
                    });

                    rolePermRelateDTOs.forEach((rolePermDTO) -> {
                        if (null != rolePermDTO.getRoleId()) {
                            scChangedDTO.getRoleIds().add(rolePermDTO.getRoleId());
                            // 缓存中查询此角色关联的用户
                            relateMenuUserIds.addAll(getUserIdsByRoleIdFromCache(rolePermDTO.getRoleId()));
                        }
                    });
                }
            }

            // 注意: 需要放在最后
            if (syncCacheMsg.isSyncMenu()) {
                Adm2MenuQueryDTO menuQueryDTO = new Adm2MenuQueryDTO();
                if (null != syncUpdateTime.getMenuUpdateTime()) {
                    menuQueryDTO.setModifyTimeGt(syncUpdateTime.getMenuUpdateTime());
                }
                List<Adm2MenuDTO> menuDTOs = this.menuProvider.queryBySelective(menuQueryDTO);
                if (CollectionUtils.isNotEmpty(menuDTOs)) {
                    needRelateMenu = true;
                    // 菜单发生变化, 所有用户都需要重新加载
                    relateMenuUserIds.clear();
                    Optional<Adm2MenuDTO> menuUpdateTimeOptional = menuDTOs.stream().reduce((menuDTO1, menuDTO2) -> {
                        return menuDTO1.getModifyTime().compareTo(menuDTO2.getModifyTime()) > 0 ? menuDTO1 : menuDTO2;
                    });

                    this.jedisTemplate.execute(new JedisActionNoResult() {
                        @Override
                        public void action(Jedis jedis) {
                            jedis.select(
                                    Integer.valueOf(ConfigUtils.getProperty(MedusaConstants.COMMON_REDIS_DATABASE)));
                            final Pipeline p = jedis.pipelined();
                            menuDTOs.forEach((menuDTO) -> {
                                p.hset(MedusaAuthConstants.CACHE_MENU_KEY,
                                        MedusaAuthConstants.CACHE_MENU_FIELD_PREFIX + menuDTO.getMenuId(),
                                        FrontendAppHelper.toJson(menuDTO));
                            });
                            menuUpdateTimeOptional.ifPresent((menuDTO) -> {
                                p.hset(MedusaAuthConstants.SYNCCACHE_KEY, MedusaAuthConstants.SYNCCACHE_MENU_FIELD,
                                        String.valueOf(menuDTO.getModifyTime().getTime()));
                            });
                            p.sync();
                        }

                    });

                    // 将菜单放入用户中

                    menuDTOs.forEach((menuDTO) -> {
                        if (null != menuDTO.getMenuId()) {
                            scChangedDTO.getMenuIds().add(menuDTO.getMenuId());
                        }
                    });

                }
            }

            // 重新加载用户菜单
            if (needRelateMenu) {
                Map<Long, Set<Long>> userMenuMap = userMenuRelateService.userMenuRelate(relateMenuUserIds);
                if (CollectionUtils.isNotMapEmpty(userMenuMap)) {
                    this.jedisTemplate.execute(new JedisActionNoResult() {
                        @Override
                        public void action(Jedis jedis) {
                            jedis.select(
                                    Integer.valueOf(ConfigUtils.getProperty(MedusaConstants.COMMON_REDIS_DATABASE)));
                            List<AdmUserDTO> userDTOs = new ArrayList<>();
                            for (Long userId : userMenuMap.keySet()) {
                                Optional<AdmUserDTO> userDTOOptional = Optional.ofNullable(FrontendAppHelper.fromJson(
                                        jedis.hget(MedusaAuthConstants.CACHE_USER_KEY,
                                                MedusaAuthConstants.CACHE_USER_FIELD_PREFIX + userId),
                                        AdmUserDTO.class));
                                userDTOOptional.ifPresent((userDTO) -> {
                                    userDTO.setMenuIds(userMenuMap.get(userId));
                                    userDTOs.add(userDTO);
                                });
                            }
                            if (CollectionUtils.isNotEmpty(userDTOs)) {
                                final Pipeline p = jedis.pipelined();
                                userDTOs.forEach((userDTO) -> {
                                    p.hset(MedusaAuthConstants.CACHE_USER_KEY,
                                            MedusaAuthConstants.CACHE_USER_FIELD_PREFIX + userDTO.getUserId(),
                                            FrontendAppHelper.toJson(userDTO));
                                });
                                p.sync();
                            }
                        }
                    });
                    // 注意: 别忘了更新用户缓存
                    scChangedDTO.getUserIds().addAll(userMenuMap.keySet());
                }
            }
        } finally {
            if (!this.isTotalSyncAvailable()) {
                this.commitTotalSync();
            }
        }

        // 发二级缓存同步消息
        MqUtils.sendSyncMsg(MQConst.TOPIC_SSO_SECONDCACHESYNC, scChangedDTO, "二级缓存同步");

    }

    /**
     * 缓存中根据roleId获取对应的userId集合
     * @param roleId
     * @return
     */
    private Set<Long> getUserIdsByRoleIdFromCache(Long roleId) {
        return this.jedisTemplate.execute(new JedisAction<Set<Long>>() {

            @Override
            public Set<Long> action(Jedis jedis) {
                Set<Long> userIds = new HashSet<>();
                Optional<Map<String, String>> userMapOptional = Optional
                        .ofNullable(jedis.hgetAll(MedusaAuthConstants.CACHE_USER_KEY));
                userMapOptional.ifPresent((userMap) -> {
                    for (String value : userMap.values()) {
                        Optional<AdmUserDTO> userDTOOptional = Optional
                                .ofNullable(FrontendAppHelper.fromJson(value, AdmUserDTO.class));
                        userDTOOptional.ifPresent((userDTO) -> {
                            if (CollectionUtils.isNotEmpty(userDTO.getRoleIds())
                                    && userDTO.getRoleIds().contains(roleId)) {
                                userIds.add(userDTO.getUserId());
                            }
                        });
                    }
                });
                return userIds;
            }
        });
    }

    /**
     * 缓存中根据permId获取对应的userId集合
     * @param permId
     * @return
     */
    private Set<Long> getUserIdsByPermIdFromCache(Long permId) {
        return this.jedisTemplate.execute(new JedisAction<Set<Long>>() {

            @Override
            public Set<Long> action(Jedis jedis) {
                Set<Long> userIds = new HashSet<>();
                Optional<Map<String, String>> userMapOptional = Optional
                        .ofNullable(jedis.hgetAll(MedusaAuthConstants.CACHE_USER_KEY));
                userMapOptional.ifPresent((userMap) -> {
                    for (String value : userMap.values()) {
                        Optional<AdmUserDTO> userDTOOptional = Optional
                                .ofNullable(FrontendAppHelper.fromJson(value, AdmUserDTO.class));
                        userDTOOptional.ifPresent((userDTO) -> {
                            if (CollectionUtils.isNotEmpty(userDTO.getRoleIds())) {
                                userDTO.getRoleIds().forEach((roleId) -> {
                                    String roleJson = jedis.hget(MedusaAuthConstants.CACHE_ROLE_KEY,
                                            MedusaAuthConstants.CACHE_ROLE_FIELD_PREFIX + roleId);
                                    Optional<Adm2RoleDTO> roleDTOOptional = Optional
                                            .ofNullable(FrontendAppHelper.fromJson(roleJson, Adm2RoleDTO.class));
                                    roleDTOOptional.ifPresent((roleDTO) -> {
                                        if (CollectionUtils.isNotEmpty(roleDTO.getPermissionIds())
                                                && roleDTO.getPermissionIds().contains(permId)) {
                                            userIds.add(userDTO.getUserId());
                                        }
                                    });
                                });
                            }
                        });
                    }
                });
                return userIds;
            }
        });
    }

}
