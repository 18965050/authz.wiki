package cn.xyz.medusa.client.cache;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.apache.shiro.util.Assert;

import com.google.common.base.Optional;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;

import cn.xyz.chaos.common.utils.ConfigUtils;
import cn.xyz.chaos.mvc.web.api.BaseResponseDTO;
import cn.xyz.io.admin.auth.api.base.dto.AuditDTO;
import cn.xyz.io.admin.auth.api.dto.Adm2MenuDTO;
import cn.xyz.io.admin.auth.api.dto.Adm2PermissionDTO;
import cn.xyz.io.admin.auth.api.dto.Adm2RoleDTO;
import cn.xyz.io.admin.auth.api.dto.AdmUserDTO;
import cn.xyz.medusa.cache.AbstractMedusaCacheLoader;
import cn.xyz.medusa.client.util.HttpException;
import cn.xyz.medusa.client.util.HttpParam;
import cn.xyz.medusa.client.util.HttpUtils;
import cn.xyz.medusa.constants.MedusaAuthConstants;
import cn.xyz.medusa.constants.MedusaConstants;
import cn.xyz.medusa.utils.CollectionUtils;

/**
 * <pre>
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年8月10日 下午3:56:03
 * 
 */
@SuppressWarnings("unchecked")
public class MedusaClientCacheLoader extends AbstractMedusaCacheLoader {

    public MedusaClientCacheLoader() {
        super(Boolean.FALSE);
    }

    @Override
    protected <T> LoadingCache<String, Optional<T>> createLoadingCache(final Class<T> clz) {
        return this.cacheBuilder.build(new CacheLoader<String, Optional<T>>() {

            @Override
            public Optional<T> load(String keyField) throws Exception {
                Optional<T> cacheDTO = Optional.absent();
                Map<String, String> paramMap = new HashMap<String, String>();
                String[] arr = keyField.split(MedusaAuthConstants.CACHE_FIELD_CONNNECTOR);
                Assert.isTrue(arr.length == 2, "KeyField格式不正确, 应该为key" + MedusaAuthConstants.CACHE_FIELD_CONNNECTOR
                        + "field, 且key和field中不能含有'" + MedusaAuthConstants.CACHE_FIELD_CONNNECTOR + "'字符");
                paramMap.put("cacheKey", arr[0]);
                paramMap.put("id", arr[1]);
                HttpParam httpParam = new HttpParam()
                        .setScheme(ConfigUtils.getProperty(MedusaConstants.SERVER_PROTOCOL))
                        .setHost(ConfigUtils.getProperty(MedusaConstants.SERVER_DOMAIN_NAME))
                        .setPort(Integer.valueOf(ConfigUtils.getProperty(MedusaConstants.SERVER_PORT)))
                        .setPath(ConfigUtils.getProperty(MedusaConstants.SERVER_SINGLE_CACHED_URL))
                        .setParamMap(paramMap);
                try {
                    BaseResponseDTO<? extends AuditDTO> resDTO = null;
                    if (clz.isAssignableFrom(AdmUserDTO.class)) {
                        resDTO = HttpUtils.doGet(httpParam, AdmUserDTO.class);
                    } else if (clz.isAssignableFrom(Adm2RoleDTO.class)) {
                        resDTO = HttpUtils.doGet(httpParam, Adm2RoleDTO.class);
                    } else if (clz.isAssignableFrom(Adm2PermissionDTO.class)) {
                        resDTO = HttpUtils.doGet(httpParam, Adm2PermissionDTO.class);
                    } else if (clz.isAssignableFrom(Adm2MenuDTO.class)) {
                        resDTO = HttpUtils.doGet(httpParam, Adm2MenuDTO.class);
                    } else {
                        throw new IllegalArgumentException("传入的clz类型不正确(clz:" + clz.getSimpleName() + "), 请检查");
                    }

                    if (0 != resDTO.getRet() || CollectionUtils.isNotEmpty(resDTO.getMsg())) {
                        StringBuilder sb = new StringBuilder(
                                "client端从server端加载单个缓存信息失败(clz:" + clz.getSimpleName() + "),报错如下:\n");
                        for (String errMsg : resDTO.getMsg()) {
                            sb.append(errMsg + "\n");
                        }
                        log.error(sb.toString());
                    } else {
                        cacheDTO = Optional.fromNullable((T) resDTO.getData());
                    }
                } catch (HttpException e) {
                    log.error("client端从server端加载单个缓存信息异常(clz:" + clz.getSimpleName() + ")", e);
                }
                return cacheDTO;

            }

        });
    }

    private Set<Long> getWholeCacheKeys(String key) {
        Set<Long> cacheKeys = null;
        Map<String, String> paramMap = new HashMap<String, String>();
        paramMap.put("cacheKey", key);
        HttpParam httpParam = new HttpParam().setScheme(ConfigUtils.getProperty(MedusaConstants.SERVER_PROTOCOL))
                .setHost(ConfigUtils.getProperty(MedusaConstants.SERVER_DOMAIN_NAME))
                .setPort(Integer.valueOf(ConfigUtils.getProperty(MedusaConstants.SERVER_PORT)))
                .setPath(ConfigUtils.getProperty(MedusaConstants.SERVER_WHOLE_CACHED_KEYS_URL)).setParamMap(paramMap);
        try {
            BaseResponseDTO<Set> resDTO = HttpUtils.doGet(httpParam, Set.class);
            if (0 != resDTO.getRet() || CollectionUtils.isNotEmpty(resDTO.getMsg())) {
                StringBuilder sb = new StringBuilder("client端从server端加载全部缓存key信息失败(key:" + key + "),报错如下:\n");
                for (String errMsg : resDTO.getMsg()) {
                    sb.append(errMsg + "\n");
                }
                log.error(sb.toString());
            } else {
                /**
                 * <pre>
                 *  这里比较恶心,由于返回的data为Set类型, 里面不好指定具体的泛型,因此会造成类型转换的堆污染,
                 *  里面实际存放的是Integer类型, 不能直接赋值给cacheKeys,需要进行转换
                 * </pre>
                 */
                Set<Integer> resData = (Set<Integer>) resDTO.getData();
                if (CollectionUtils.isNotEmpty(resData)) {
                    cacheKeys = new HashSet<Long>();
                    for (Integer resKey : resData) {
                        cacheKeys.add(Long.valueOf(resKey));
                    }
                }
            }
        } catch (HttpException e) {
            log.error("client端从server端加载全部缓存key信息异常(key:" + key + ")", e);
        }
        return cacheKeys;

    }

    @Override
    public void loadWholeCache() {
        Set<Long> roleCacheKeys = getWholeCacheKeys(MedusaAuthConstants.CACHE_ROLE_KEY);
        if (CollectionUtils.isNotEmpty(roleCacheKeys)) {
            for (Long roleId : roleCacheKeys) {
                this.reloadSingleRoleCache(roleId);
            }
        }
        Set<Long> permCacheKeys = getWholeCacheKeys(MedusaAuthConstants.CACHE_PERMISSION_KEY);
        if (CollectionUtils.isNotEmpty(permCacheKeys)) {
            for (Long permId : permCacheKeys) {
                this.reloadSinglePermCache(permId);
            }
        }
        Set<Long> menuCacheKeys = getWholeCacheKeys(MedusaAuthConstants.CACHE_MENU_KEY);
        if (CollectionUtils.isNotEmpty(menuCacheKeys)) {
            for (Long menuId : menuCacheKeys) {
                this.reloadSingleMenuCache(menuId);
            }
        }
    }

}
