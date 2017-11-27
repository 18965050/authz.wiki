package cn.xyz.medusa.mgr;

import org.springframework.beans.factory.InitializingBean;
import org.springside.modules.nosql.redis.JedisTemplate;
import org.springside.modules.nosql.redis.JedisTemplate.JedisAction;
import org.springside.modules.nosql.redis.JedisTemplate.JedisActionNoResult;

import cn.xyz.chaos.common.utils.ConfigUtils;
import cn.xyz.medusa.constants.MedusaConstants;
import cn.xyz.medusa.utils.StringUtils;
import redis.clients.jedis.Jedis;

/**
 * @author zhangpeng0913
 * @date 2017/7/14.
 */
public class SessionRelationManager implements InitializingBean {

    private JedisTemplate jedisTemplate;

    private String key;

    private Integer db;

    private static final String KEY_PRE = "SSO_RELATION-";

    /**
     * 将 gsId、sessionId绑定，存入缓存
     * <p>
     * 存取方法为jedis.hset(key,feild,value)
     * </p>
     * <p>
     * key: RELATION-XXX，XXX是appId
     * </p>
     * <p>
     * feild: gsId, sessionId，这两个值各存一份
     * </p>
     * @param gsId
     * @param sessionId
     * @return
     */
    public boolean bind(final String gsId, final String sessionId) {
        if (StringUtils.isBlank(gsId) || StringUtils.isBlank(sessionId)) {
            return false;
        }

        return this.jedisTemplate.execute(new JedisAction<Boolean>() {
            @Override
            public Boolean action(Jedis jedis) {
                unbind(gsId);
                jedis.select(db);
                long result1 = jedis.hset(key, gsId, sessionId);
                long result2 = jedis.hset(key, sessionId, gsId);
                return result1 > 0 && result2 > 0;
            }

        });

    }

    /**
     * 获取 gsId 和 sessionId 的关联关系。
     * @param gsId
     * @return
     */
    public String getSessionIdByGsId(final String gsId) {
        return this.jedisTemplate.execute(new JedisAction<String>() {
            @Override
            public String action(Jedis jedis) {
                jedis.select(db);
                return jedis.hget(key, gsId);
            }

        });
    }

    /**
     * 获取 gsId 和 sessionId 的关联关系。
     * @param sessionId
     * @return
     */
    public String getGsIdBySessionId(final String sessionId) {
        return this.jedisTemplate.execute(new JedisAction<String>() {
            @Override
            public String action(Jedis jedis) {
                jedis.select(db);
                return jedis.hget(key, sessionId);
            }

        });
    }

    /**
     * 无论是gsId或sessionId，都是字符串类型。 所以传入二者中任意一个，都可以查到另一个id对应的记录，然后根据这两个field对应的关联关系
     * @param id gsId或sessionId
     */
    public void unbind(final String id) {
        if (StringUtils.isNotBlank(id)) {
            this.jedisTemplate.execute(new JedisActionNoResult() {
                @Override
                public void action(Jedis jedis) {
                    jedis.select(db);
                    String id2 = jedis.hget(key, id);
                    jedis.hdel(key, id);
                    if (StringUtils.isNotBlank(id2)) {
                        jedis.hdel(key, id2);
                    }
                }
            });
        }
    }

    public void setJedisTemplate(JedisTemplate jedisTemplate) {
        this.jedisTemplate = jedisTemplate;
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        this.key = KEY_PRE + ConfigUtils.getProperty(MedusaConstants.COMMON_APP_ID);
        this.db = Integer.valueOf(ConfigUtils.getProperty(MedusaConstants.COMMON_REDIS_DATABASE));
    }
}
