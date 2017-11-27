package cn.xyz.medusa.cache;

import java.util.Set;

import org.apache.shiro.util.Assert;
import org.springframework.beans.factory.annotation.Autowired;
import org.springside.modules.nosql.redis.JedisTemplate;
import org.springside.modules.nosql.redis.JedisTemplate.JedisAction;
import org.springside.modules.nosql.redis.JedisTemplate.JedisActionNoResult;

import com.google.common.base.Optional;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;

import cn.xyz.chaos.common.utils.ConfigUtils;
import cn.xyz.io.admin.auth.api.dto.Adm2MenuDTO;
import cn.xyz.medusa.authc.MenuUrlNotifyListener;
import cn.xyz.medusa.constants.MedusaAuthConstants;
import cn.xyz.medusa.constants.MedusaConstants;
import cn.xyz.medusa.utils.CollectionUtils;
import cn.xyz.medusa.utils.FrontendAppHelper;
import cn.xyz.medusa.utils.StringUtils;
import redis.clients.jedis.Jedis;

/**
 * <pre>
 * Server缓存加载器
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年8月10日 下午3:50:58
 * 
 */
@SuppressWarnings("unchecked")
public class MedusaServerCacheLoader extends AbstractMedusaCacheLoader {

    @Autowired
    private JedisTemplate jedisTemplate;

    @Autowired
    private MenuUrlNotifyListener menuUrlNotifyListener;

    private Integer redisDB = Integer.valueOf(ConfigUtils.getProperty(MedusaConstants.COMMON_REDIS_DATABASE));

    public MedusaServerCacheLoader() {
        super(Boolean.TRUE);
    }

    @Override
    protected <T> LoadingCache<String, Optional<T>> createLoadingCache(final Class<T> clz) {
        return this.cacheBuilder.build(new CacheLoader<String, Optional<T>>() {

            @Override
            public Optional<T> load(final String keyField) throws Exception {

                return jedisTemplate.execute(new JedisAction<Optional<T>>() {

                    @Override
                    public Optional<T> action(Jedis jedis) {
                        T dto = null;
                        jedis.select(redisDB);
                        String[] arr = keyField.split(MedusaAuthConstants.CACHE_FIELD_CONNNECTOR);
                        Assert.isTrue(arr.length == 2,
                                "KeyField格式不正确, 应该为key" + MedusaAuthConstants.CACHE_FIELD_CONNNECTOR
                                        + "field, 且key和field中不能含有'" + MedusaAuthConstants.CACHE_FIELD_CONNNECTOR
                                        + "'字符");
                        String key = arr[0];
                        String fieldPrefix = null;
                        if (key.trim().equals(MedusaAuthConstants.CACHE_ORGAN_KEY)) {
                            fieldPrefix = MedusaAuthConstants.CACHE_ORGAN_FIELD_PREFIX;
                        } else if (key.trim().equals(MedusaAuthConstants.CACHE_USER_KEY)) {
                            fieldPrefix = MedusaAuthConstants.CACHE_USER_FIELD_PREFIX;
                        } else if (key.trim().equals(MedusaAuthConstants.CACHE_ROLE_KEY)) {
                            fieldPrefix = MedusaAuthConstants.CACHE_ROLE_FIELD_PREFIX;
                        } else if (key.trim().equals(MedusaAuthConstants.CACHE_MODULE_KEY)) {
                            fieldPrefix = MedusaAuthConstants.CACHE_MODULE_FIELD_PREFIX;
                        } else if (key.trim().equals(MedusaAuthConstants.CACHE_PERMISSION_KEY)) {
                            fieldPrefix = MedusaAuthConstants.CACHE_PERMISSION_FIELD_PREFIX;
                        } else if (key.trim().equals(MedusaAuthConstants.CACHE_MENU_KEY)) {
                            fieldPrefix = MedusaAuthConstants.CACHE_MENU_FIELD_PREFIX;
                        } else {
                            throw new IllegalArgumentException("无法正确找到key对应的field前缀");
                        }
                        String cacheValue = jedis.hget(key, fieldPrefix + arr[1]);
                        if (StringUtils.isNotBlank(cacheValue)) {
                            dto = FrontendAppHelper.fromJson(cacheValue, clz);
                            // 如果是Adm2MenuDTO,需要转换url
                            if (clz.isAssignableFrom(Adm2MenuDTO.class)) {
                                String oriUrl = ((Adm2MenuDTO) dto).getUrl();
                                if (StringUtils.isNotBlank(oriUrl)) {
                                    String urlKey = oriUrl.substring(oriUrl.indexOf("${") + 2, oriUrl.indexOf("}"));
                                    if (!menuUrlNotifyListener.isCaseSentitive()) {
                                        urlKey = urlKey.toLowerCase();
                                    }
                                    if (StringUtils.isNotBlank(menuUrlNotifyListener.getUrlMap().get(urlKey))) {
                                        ((Adm2MenuDTO) dto).setUrl(oriUrl.replaceAll("\\$\\{" + urlKey + "\\}",
                                                menuUrlNotifyListener.getUrlMap().get(urlKey)));
                                    }
                                }

                            }
                        }
                        return Optional.fromNullable(dto);
                    }

                });
            }

        });
    }

    @Override
    public void loadWholeCache() {
        this.jedisTemplate.execute(new JedisActionNoResult() {
            @Override
            public void action(Jedis jedis) {
                jedis.select(redisDB);
                // load organ
                Set<String> organKeys = jedis.hkeys(MedusaAuthConstants.CACHE_ORGAN_KEY);
                if (CollectionUtils.isNotEmpty(organKeys)) {
                    for (String organKey : organKeys) {
                        String[] keyArr = organKey.split(MedusaAuthConstants.CACHE_FIELD_CONNNECTOR);
                        reloadSingleOrganCache(Long.valueOf(keyArr[1]));
                    }
                }
                // load roles
                Set<String> roleKeys = jedis.hkeys(MedusaAuthConstants.CACHE_ROLE_KEY);
                if (CollectionUtils.isNotEmpty(roleKeys)) {
                    for (String roleKey : roleKeys) {
                        String[] keyArr = roleKey.split(MedusaAuthConstants.CACHE_FIELD_CONNNECTOR);
                        reloadSingleRoleCache(Long.valueOf(keyArr[1]));
                    }
                }
                // load module
                Set<String> moduleKeys = jedis.hkeys(MedusaAuthConstants.CACHE_MODULE_KEY);
                if (CollectionUtils.isNotEmpty(moduleKeys)) {
                    for (String moduleKey : moduleKeys) {
                        String[] keyArr = moduleKey.split(MedusaAuthConstants.CACHE_FIELD_CONNNECTOR);
                        reloadSingleModuleCache(Long.valueOf(keyArr[1]));
                    }
                }
                // load perm
                Set<String> permKeys = jedis.hkeys(MedusaAuthConstants.CACHE_PERMISSION_KEY);
                if (CollectionUtils.isNotEmpty(permKeys)) {
                    for (String permKey : permKeys) {
                        String[] keyArr = permKey.split(MedusaAuthConstants.CACHE_FIELD_CONNNECTOR);
                        reloadSinglePermCache(Long.valueOf(keyArr[1]));
                    }
                }
                // load menu
                Set<String> menuKeys = jedis.hkeys(MedusaAuthConstants.CACHE_MENU_KEY);
                if (CollectionUtils.isNotEmpty(menuKeys)) {
                    for (String menuKey : menuKeys) {
                        String[] keyArr = menuKey.split(MedusaAuthConstants.CACHE_FIELD_CONNNECTOR);
                        reloadSingleMenuCache(Long.valueOf(keyArr[1]));
                    }
                }
            }

        });
    }

}
