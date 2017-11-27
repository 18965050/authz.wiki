package cn.xyz.medusa.authc;

import java.net.InetAddress;
import java.net.UnknownHostException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springside.modules.nosql.redis.JedisTemplate;
import org.springside.modules.nosql.redis.JedisTemplate.JedisActionNoResult;

import cn.xyz.chaos.common.utils.ConfigUtils;
import cn.xyz.medusa.constants.MQConst;
import cn.xyz.medusa.constants.MedusaAuthConstants;
import cn.xyz.medusa.constants.MedusaConstants;
import cn.xyz.medusa.mgr.SessionRelationManager;
import cn.xyz.medusa.mq.LogoutMsg;
import cn.xyz.medusa.service.AuthService;
import cn.xyz.medusa.utils.MqUtils;
import cn.xyz.medusa.utils.StringUtils;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPubSub;

/**
 * <pre>
 * timeout session清理器:
 * (1) 对于client端会话过期, 只需要解绑定sessionid和gsid
 * (2) 对于server端会话过期, 需要解绑定sessionId和gsid和通知client端
 * 通常, 我们使用shiro框架时可通过配置SessionListener来完成对过期会话的清理, 但这种方式存在的问题是:
 * 如果server端异常退出,则没有任何办法清除server端和client端的sessionid和gsid的绑定关系.
 * 由于目前client端和server端的session都是放在redis中的共享会话,
 * 因此我们采用redis(v2.8+)的keyspace notification方式来实现解除绑定关系
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年7月21日 下午4:34:38
 *
 */

public class TimeoutSessionCleaner implements InitializingBean {

    private Integer db;

    private String keyPrefix;

    private JedisTemplate jedisTemplate;

    private static final String PATTERN_TEMPLATE = "__keyspace@%d__:%s*";

    private static final String CMD_EXPIRED = "expired";

    private AuthService authService;

    private Logger log = LoggerFactory.getLogger(getClass());

    @Autowired
    private SessionRelationManager sessionRelationManager;

    public void setDb(Integer db) {
        this.db = db;
    }

    public void setKeyPrefix(String keyPrefix) {
        this.keyPrefix = keyPrefix;
    }

    public void setJedisTemplate(JedisTemplate jedisTemplate) {
        this.jedisTemplate = jedisTemplate;
    }

    public void setAuthService(AuthService authService) {
        this.authService = authService;
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        Thread thread = new Thread() {
            @Override
            public void run() {
                jedisTemplate.execute(new JedisActionNoResult() {

                    @Override
                    public void action(Jedis jedis) {
                        jedis.psubscribe(new JedisPubSub() {

                            @Override
                            public void onMessage(String channel, String message) {
                            }

                            @Override
                            public void onPMessage(String pattern, String channel, String message) {
                                String sessionId = channel.substring(channel.lastIndexOf(":") + 1);
                                String cmd = message;
                                if (StringUtils.isNotBlank(cmd) && cmd.equalsIgnoreCase(CMD_EXPIRED)) {
                                    String gsId = sessionRelationManager.getGsIdBySessionId(sessionId);
                                    /**
                                     * 存在gsId只有在登录情况下才和sessionId绑定,因此未登录情况下不需要记日志及通知client退出
                                     */
                                    if (StringUtils.isNotBlank(gsId)) {
                                        LogoutMsg logoutMsg = new LogoutMsg();
                                        logoutMsg.setGsId(gsId);
                                        logoutMsg.setUserId(null);
                                        logoutMsg.setAppId(Integer
                                                .valueOf(ConfigUtils.getProperty(MedusaConstants.COMMON_APP_ID)));
                                        logoutMsg.setAppName(ConfigUtils.getProperty(MedusaConstants.COMMON_APP_NAME));
                                        try {
                                            logoutMsg.setAppIp(InetAddress.getLocalHost().getHostAddress());
                                        } catch (UnknownHostException e) {
                                            logoutMsg.setAppIp("0.0.0.0");
                                        }
                                        logoutMsg.setAppUrl(null);
                                        logoutMsg.setLogoutType(
                                                MedusaAuthConstants.LogoutTypeEnum.LOGOUT_TYPE_TIMEOUT.getCode());
                                        // 登出日志记录
                                        authService.logLogoutAction(logoutMsg);
                                        MqUtils.sendSyncMsg(MQConst.TOPIC_SSO_LOGOUT, logoutMsg, "server端timeout登出");
                                    }

                                }
                            }

                            @Override
                            public void onSubscribe(String channel, int subscribedChannels) {

                            }

                            @Override
                            public void onUnsubscribe(String channel, int subscribedChannels) {

                            }

                            @Override
                            public void onPUnsubscribe(String pattern, int subscribedChannels) {

                            }

                            @Override
                            public void onPSubscribe(String pattern, int subscribedChannels) {

                            }

                        }, String.format(PATTERN_TEMPLATE, db, keyPrefix));
                    }

                });
            }
        };
        thread.setName("timeoutSessionCleaner");
        thread.setDaemon(true);
        thread.start();
    }

}
