package cn.xyz.medusa.utils;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;

import com.google.common.base.Optional;

import cn.xyz.chaos.common.utils.SpringContextUtils;
import cn.xyz.io.admin.auth.api.constant.AuthConstants;
import cn.xyz.io.admin.auth.api.dto.Adm2MenuDTO;
import cn.xyz.io.admin.auth.api.dto.Adm2ModuleDTO;
import cn.xyz.io.admin.auth.api.dto.Adm2PermissionDTO;
import cn.xyz.io.admin.auth.api.dto.Adm2RoleDTO;
import cn.xyz.io.admin.auth.api.dto.AdmOrganizeDTO;
import cn.xyz.io.admin.auth.api.dto.AdmUserDTO;
import cn.xyz.io.admin.auth.api.dto.FrontAdm2PermissionDTO;
import cn.xyz.io.admin.auth.api.dto.FrontAdm2RoleDTO;
import cn.xyz.io.admin.auth.api.dto.FrontAdmUserDTO;
import cn.xyz.medusa.cache.AbstractMedusaCacheLoader;
import cn.xyz.medusa.constants.MedusaAuthConstants;

/**
 * <pre>
 * 认证缓存获取工具类
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年8月7日 上午9:33:27
 * 
 */

public class AuthzCacheUtils {

    private static Logger log = LoggerFactory.getLogger(AuthzCacheUtils.class);

    /**
     * 获取单个组织缓存
     * @param organId
     * @return
     */
    public static AdmOrganizeDTO getCachedOrgan(Long organId) {
        AbstractMedusaCacheLoader medusaCacheLoader = SpringContextUtils.getBean(AbstractMedusaCacheLoader.class);
        return medusaCacheLoader.loadAndGetSingleOrganCache(organId);
    }

    /**
     * 获取单个用户缓存
     * @param userId
     * @return
     */
    public static AdmUserDTO getCachedUser(Long userId) {
        AbstractMedusaCacheLoader medusaCacheLoader = SpringContextUtils.getBean(AbstractMedusaCacheLoader.class);
        return medusaCacheLoader.loadAndGetSingleUserCache(userId);
    }

    /**
     * 给前端返回的用户信息, 只包括有效的数据
     * @param userId
     * @return
     */
    public static FrontAdmUserDTO getFrontUserDTO(Long userId) {
        FrontAdmUserDTO frontUserDTO = null;
        AdmUserDTO userDTO = getCachedUser(userId);
        if (null != userDTO && !AuthConstants.Status.INVALID_STATUS1.getCode().equals(userDTO.getStatus())) {
            frontUserDTO = new FrontAdmUserDTO();
            try {
                BeanUtils.copyProperties(userDTO, frontUserDTO);
                // 不必要的信息清除
                frontUserDTO.setRoleIds(null);
                frontUserDTO.setMenuIds(null);
                frontUserDTO.setOrganizeId(null);
                if (null != userDTO.getOrganizeId()) {
                    AdmOrganizeDTO organDTO = getCachedOrgan(userDTO.getOrganizeId());
                    if (null != organDTO
                            && !AuthConstants.Status.INVALID_STATUS1.getCode().equals(organDTO.getStatus())) {
                        frontUserDTO.setOrganDTO(organDTO);
                    }
                }
                if (CollectionUtils.isNotEmpty(userDTO.getRoleIds())) {
                    Set<FrontAdm2RoleDTO> frontRoleDTOs = new HashSet<FrontAdm2RoleDTO>();
                    frontUserDTO.setRoleDTOs(frontRoleDTOs);
                    for (Long roleId : userDTO.getRoleIds()) {
                        Adm2RoleDTO roleDTO = getCachedRole(roleId);
                        if (null != roleDTO
                                && !AuthConstants.Status.INVALID_STATUS2.getCode().equals(roleDTO.getStatus())) {
                            FrontAdm2RoleDTO frontRoleDTO = new FrontAdm2RoleDTO();
                            BeanUtils.copyProperties(roleDTO, frontRoleDTO);
                            frontRoleDTO.setPermissionIds(null);
                            if (CollectionUtils.isNotEmpty(roleDTO.getPermissionIds())) {
                                Set<FrontAdm2PermissionDTO> frontPermDTOs = new HashSet<FrontAdm2PermissionDTO>();
                                frontRoleDTO.setPermDTOs(frontPermDTOs);
                                for (Long permId : roleDTO.getPermissionIds()) {
                                    Adm2PermissionDTO permDTO = getCachedPerm(permId);
                                    if (null != permDTO && !AuthConstants.Status.INVALID_STATUS2.getCode()
                                            .equals(permDTO.getStatus())) {
                                        FrontAdm2PermissionDTO frontPermDTO = new FrontAdm2PermissionDTO();
                                        BeanUtils.copyProperties(permDTO, frontPermDTO);
                                        frontPermDTO.setModuleId(null);
                                        if (null != permDTO.getModuleId()) {
                                            Adm2ModuleDTO moduleDTO = getCachedModule(permDTO.getModuleId());
                                            if (null != moduleDTO && !AuthConstants.Status.INVALID_STATUS2.getCode()
                                                    .equals(moduleDTO.getStatus())) {
                                                frontPermDTO.setModuleDTO(moduleDTO);
                                            }
                                        }
                                        frontPermDTOs.add(frontPermDTO);
                                    }

                                }
                            }
                            frontRoleDTOs.add(frontRoleDTO);
                        }
                    }
                }
                if (null != userDTO.getMenuIds()) {
                    Set<Adm2MenuDTO> menuDTOs = new HashSet<Adm2MenuDTO>();
                    for (Long menuId : userDTO.getMenuIds()) {
                        Adm2MenuDTO menuDTO = getCachedMenu(menuId);
                        if (null != menuDTO
                                && !AuthConstants.Status.INVALID_STATUS2.getCode().equals(menuDTO.getStatus())) {
                            menuDTOs.add(menuDTO);
                        }
                    }
                    frontUserDTO.setMenuDTOs(Adm2MenuDTO.tree(menuDTOs));
                }
            } catch (Exception e) {
                log.error("获取front user失败", e);
                frontUserDTO = null;
            }

        }
        return frontUserDTO;
    }

    /**
     * 获取单个角色缓存
     * @param roleId
     * @return
     */
    public static Adm2RoleDTO getCachedRole(Long roleId) {
        AbstractMedusaCacheLoader medusaCacheLoader = SpringContextUtils.getBean(AbstractMedusaCacheLoader.class);
        return medusaCacheLoader.loadAndGetSingleRoleCache(roleId);
    }

    /**
     * 获取单个模块缓存
     * @param moduleId
     * @return
     */
    public static Adm2ModuleDTO getCachedModule(Long moduleId) {
        AbstractMedusaCacheLoader medusaCacheLoader = SpringContextUtils.getBean(AbstractMedusaCacheLoader.class);
        return medusaCacheLoader.loadAndGetSingleModuleCache(moduleId);
    }

    /**
     * 获取单个权限缓存
     * @param permId
     * @return
     */
    public static Adm2PermissionDTO getCachedPerm(Long permId) {
        AbstractMedusaCacheLoader medusaCacheLoader = SpringContextUtils.getBean(AbstractMedusaCacheLoader.class);
        return medusaCacheLoader.loadAndGetSinglePermCache(permId);
    }

    /**
     * 获取单个菜单缓存
     * @param menuId
     * @return
     */
    public static Adm2MenuDTO getCachedMenu(Long menuId) {
        AbstractMedusaCacheLoader medusaCacheLoader = SpringContextUtils.getBean(AbstractMedusaCacheLoader.class);
        return medusaCacheLoader.loadAndGetSingleMenuCache(menuId);
    }

    /**
     * 获取所有角色
     * @return
     */
    public static Map<Long, Adm2RoleDTO> getCachedRoles() {
        return getCachedEntities(Adm2RoleDTO.class);
    }

    /**
     * 获取所有权限
     * @return
     */
    public static Map<Long, Adm2PermissionDTO> getCachedPermissions() {
        return getCachedEntities(Adm2PermissionDTO.class);
    }

    /**
     * 获取所有组织
     * @return
     */
    public static Map<Long, AdmOrganizeDTO> getCachedOrgans() {
        return getCachedEntities(AdmOrganizeDTO.class);
    }

    public static Map<Long, AdmUserDTO> getCachedUsers() {
        return getCachedEntities(AdmUserDTO.class);
    }

    /**
     * 获取所有菜单
     * @return
     */
    public static Map<Long, Adm2MenuDTO> getCachedMenus() {
        return getCachedEntities(Adm2MenuDTO.class);
    }

    /**
     * 获取所有模块
     * @return
     */
    public static Map<Long, Adm2ModuleDTO> getCachedModules() {
        return getCachedEntities(Adm2ModuleDTO.class);
    }

    private static <T> Map<Long, T> getCachedEntities(Class<T> clz) {
        AbstractMedusaCacheLoader medusaCacheLoader = SpringContextUtils.getBean(AbstractMedusaCacheLoader.class);
        Map entityMap = null;
        Map<Long, T> resMap = new HashMap<Long, T>();
        if (clz.isAssignableFrom(AdmUserDTO.class)) {
            entityMap = medusaCacheLoader.getUserCache().asMap();
        } else if (clz.isAssignableFrom(AdmOrganizeDTO.class)) {
            entityMap = medusaCacheLoader.getOrganCache().asMap();
        } else if (clz.isAssignableFrom(Adm2RoleDTO.class)) {
            entityMap = medusaCacheLoader.getRoleCache().asMap();
        } else if (clz.isAssignableFrom(Adm2ModuleDTO.class)) {
            entityMap = medusaCacheLoader.getModuleCache().asMap();
        } else if (clz.isAssignableFrom(Adm2PermissionDTO.class)) {
            entityMap = medusaCacheLoader.getPermCache().asMap();
        } else if (clz.isAssignableFrom(Adm2MenuDTO.class)) {
            entityMap = medusaCacheLoader.getMenuCache().asMap();
        }

        if (CollectionUtils.isNotMapEmpty(entityMap)) {
            for (String key : (Set<String>) entityMap.keySet()) {
                String[] keyArr = key.split(MedusaAuthConstants.CACHE_FIELD_CONNNECTOR);
                T value = ((Optional<T>) entityMap.get(key)).orNull();
                if (null != value) {
                    resMap.put(Long.valueOf(keyArr[1]), value);
                }
            }
        }
        return resMap;
    }

}
