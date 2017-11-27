package cn.xyz.medusa.cache;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.common.base.Optional;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.LoadingCache;
import com.google.common.cache.RemovalListener;
import com.google.common.cache.RemovalNotification;

import cn.xyz.io.admin.auth.api.dto.Adm2MenuDTO;
import cn.xyz.io.admin.auth.api.dto.Adm2ModuleDTO;
import cn.xyz.io.admin.auth.api.dto.Adm2PermissionDTO;
import cn.xyz.io.admin.auth.api.dto.Adm2RoleDTO;
import cn.xyz.io.admin.auth.api.dto.AdmOrganizeDTO;
import cn.xyz.io.admin.auth.api.dto.AdmUserDTO;
import cn.xyz.medusa.constants.MedusaAuthConstants;

/**
 * <pre>
 * 抽象缓存加载器. 有两个子类:
 * MedusaServerCacheLoader : SSO Server缓存加载器
 * MedusaClientCacheLoader : SSO Client缓存加载器
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年8月10日 下午3:44:58
 * 
 */
@SuppressWarnings("unchecked")
public abstract class AbstractMedusaCacheLoader {

    protected Logger log = LoggerFactory.getLogger(getClass());

    // 是否为SSO Server
    private Boolean isServer;

    protected CacheBuilder cacheBuilder;

    // 用户缓存
    protected LoadingCache<String /* key-fieldSuffix格式 */, Optional<AdmUserDTO>/* guava CachingLoader不允许加载值为null */> userCache;
    // 组织缓存
    protected LoadingCache<String, Optional<AdmOrganizeDTO>> organCache;
    // 角色缓存
    protected LoadingCache<String, Optional<Adm2RoleDTO>> roleCache;
    // 模块缓存
    protected LoadingCache<String, Optional<Adm2ModuleDTO>> moduleCache;
    // 权限缓存
    protected LoadingCache<String, Optional<Adm2PermissionDTO>> permCache;
    // 菜单缓存
    protected LoadingCache<String, Optional<Adm2MenuDTO>> menuCache;

    protected AbstractMedusaCacheLoader(Boolean isServer) {
        this.isServer = isServer;
        // init CacheBuilder
        int cpus = Runtime.getRuntime().availableProcessors();
        int concurrencyLevel = (cpus > 1) ? cpus - 1 : cpus;
        cacheBuilder = CacheBuilder.newBuilder().concurrencyLevel(concurrencyLevel).initialCapacity(300)
                .removalListener(new RemovalListener() {
                    @Override
                    public void onRemoval(RemovalNotification notification) {
                        log.warn("缓存(key:" + notification.getKey() + ")已经被删除,原因为:" + notification.getCause().name());
                    }

                });
        if (isServer) {
            // 组织缓存
            this.organCache = createLoadingCache(AdmOrganizeDTO.class);
            // 模块缓存
            this.moduleCache = createLoadingCache(Adm2ModuleDTO.class);
        }

        // 用户缓存
        this.userCache = createLoadingCache(AdmUserDTO.class);
        // 角色缓存
        this.roleCache = createLoadingCache(Adm2RoleDTO.class);
        // 权限缓存
        this.permCache = createLoadingCache(Adm2PermissionDTO.class);
        // 菜单缓存
        this.menuCache = createLoadingCache(Adm2MenuDTO.class);
    }

    /**
     * 创建LoadingCache
     * @param clz
     * @return
     */
    protected abstract <T> LoadingCache<String, Optional<T>> createLoadingCache(final Class<T> clz);

    /**
     * <pre>
     * 加载全局缓存
     * 针对Server: 加载ORGAN,ROLE,MODULE,PERM,MENU的所有缓存
     * 针对Client: 加载ROLE,PERM,MENU的所有缓存
     * </pre>
     */
    public abstract void loadWholeCache();

    public AdmUserDTO loadAndGetSingleUserCache(Long userId) {
        if (null == userId) {
            return null;
        }
        String keyField = MedusaAuthConstants.CACHE_USER_KEY + MedusaAuthConstants.CACHE_FIELD_CONNNECTOR + userId;
        return this.userCache.getUnchecked(keyField).orNull();
    }

    public AdmOrganizeDTO loadAndGetSingleOrganCache(Long organId) {
        if (null == organId) {
            return null;
        }
        if (this.isServer) {
            String keyField = MedusaAuthConstants.CACHE_ORGAN_KEY + MedusaAuthConstants.CACHE_FIELD_CONNNECTOR
                    + organId;
            return this.organCache.getUnchecked(keyField).orNull();
        } else {
            this.log.warn("client端不能加载组织信息");
            return null;
        }

    }

    public Adm2RoleDTO loadAndGetSingleRoleCache(Long roleId) {
        if (null == roleId) {
            return null;
        }
        String keyField = MedusaAuthConstants.CACHE_ROLE_KEY + MedusaAuthConstants.CACHE_FIELD_CONNNECTOR + roleId;
        return this.roleCache.getUnchecked(keyField).orNull();
    }

    public Adm2ModuleDTO loadAndGetSingleModuleCache(Long moduleId) {
        if (null == moduleId) {
            return null;
        }
        if (this.isServer) {
            String keyField = MedusaAuthConstants.CACHE_MODULE_KEY + MedusaAuthConstants.CACHE_FIELD_CONNNECTOR
                    + moduleId;
            return this.moduleCache.getUnchecked(keyField).orNull();
        } else {
            this.log.warn("client端不能加载模块信息");
            return null;
        }

    }

    public Adm2PermissionDTO loadAndGetSinglePermCache(Long permId) {
        if (null == permId) {
            return null;
        }
        String keyField = MedusaAuthConstants.CACHE_PERMISSION_KEY + MedusaAuthConstants.CACHE_FIELD_CONNNECTOR
                + permId;
        return this.permCache.getUnchecked(keyField).orNull();
    }

    public Adm2MenuDTO loadAndGetSingleMenuCache(Long menuId) {
        if (null == menuId) {
            return null;
        }
        String keyField = MedusaAuthConstants.CACHE_MENU_KEY + MedusaAuthConstants.CACHE_FIELD_CONNNECTOR + menuId;
        return this.menuCache.getUnchecked(keyField).orNull();

    }

    public void reloadSingleUserCache(Long userId) {
        if (null != userId) {
            this.userCache
                    .refresh(MedusaAuthConstants.CACHE_USER_KEY + MedusaAuthConstants.CACHE_FIELD_CONNNECTOR + userId);
        }
    }

    public void reloadSingleOrganCache(Long organId) {
        if (null != organId) {
            this.organCache.refresh(
                    MedusaAuthConstants.CACHE_ORGAN_KEY + MedusaAuthConstants.CACHE_FIELD_CONNNECTOR + organId);

        }
    }

    public void reloadSingleRoleCache(Long roleId) {
        if (null != roleId) {
            this.roleCache
                    .refresh(MedusaAuthConstants.CACHE_ROLE_KEY + MedusaAuthConstants.CACHE_FIELD_CONNNECTOR + roleId);
        }
    }

    public void reloadSingleModuleCache(Long moduleId) {
        if (null != moduleId) {
            this.moduleCache.refresh(
                    MedusaAuthConstants.CACHE_MODULE_KEY + MedusaAuthConstants.CACHE_FIELD_CONNNECTOR + moduleId);

        }
    }

    public void reloadSinglePermCache(Long permId) {
        if (null != permId) {
            this.permCache.refresh(
                    MedusaAuthConstants.CACHE_PERMISSION_KEY + MedusaAuthConstants.CACHE_FIELD_CONNNECTOR + permId);
        }

    }

    public void reloadSingleMenuCache(Long menuId) {
        if (null != menuId) {
            this.menuCache
                    .refresh(MedusaAuthConstants.CACHE_MENU_KEY + MedusaAuthConstants.CACHE_FIELD_CONNNECTOR + menuId);
        }
    }

    public LoadingCache<String, Optional<AdmUserDTO>> getUserCache() {
        return userCache;
    }

    public LoadingCache<String, Optional<AdmOrganizeDTO>> getOrganCache() {
        return organCache;
    }

    public LoadingCache<String, Optional<Adm2RoleDTO>> getRoleCache() {
        return roleCache;
    }

    public LoadingCache<String, Optional<Adm2ModuleDTO>> getModuleCache() {
        return moduleCache;
    }

    public LoadingCache<String, Optional<Adm2PermissionDTO>> getPermCache() {
        return permCache;
    }

    public LoadingCache<String, Optional<Adm2MenuDTO>> getMenuCache() {
        return menuCache;
    }

    public Boolean getIsServer() {
        return isServer;
    }

}
