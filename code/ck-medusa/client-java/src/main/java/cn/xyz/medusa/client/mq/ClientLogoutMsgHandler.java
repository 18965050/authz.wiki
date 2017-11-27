package cn.xyz.medusa.client.mq;

import org.apache.shiro.session.Session;
import org.apache.shiro.session.UnknownSessionException;
import org.apache.shiro.session.mgt.DefaultSessionKey;
import org.apache.shiro.session.mgt.SessionManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import cn.xyz.chaos.common.utils.ConfigUtils;
import cn.xyz.chaos.common.utils.SpringContextUtils;
import cn.xyz.chaos.mq.fmq.wrapper.AbstractMessageHandler;
import cn.xyz.medusa.constants.MedusaConstants;
import cn.xyz.medusa.mgr.SessionRelationManager;
import cn.xyz.medusa.mq.LogoutMsg;
import cn.xyz.medusa.utils.StringUtils;

/**
 * <pre>
 * Client logout消息处理器
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年10月16日 下午1:19:36
 * 
 */

public class ClientLogoutMsgHandler extends AbstractMessageHandler<LogoutMsg> {

    private final Logger log = LoggerFactory.getLogger(this.getClass());

    private SessionManager sessionManager;

    @Override
    public void doHandleMessage(LogoutMsg logoutMsg) {
        // 判断是否不为自身logout
        String appId = String.valueOf(logoutMsg.getAppId());
        String gsId = logoutMsg.getGsId();
        if (StringUtils.isNotBlank(appId) && !appId.equals(ConfigUtils.getProperty(MedusaConstants.COMMON_APP_ID))) {
            SessionRelationManager sessionRelationManager = SpringContextUtils.getBean(SessionRelationManager.class);
            String sid = sessionRelationManager.getSessionIdByGsId(gsId);
            // (1)解除sessionId,gsid,userId之间的关联关系
            sessionRelationManager.unbind(gsId);

            if (StringUtils.isNotBlank(sid)) {
                /**
                 * session可以由于自身的timeout而导致不存在了
                 */
                try {
                    Session session = sessionManager.getSession(new DefaultSessionKey(sid));
                    // (2) client logout
                    session.stop();
                    // (3) 其他client端的清理
                    logoutExtensive(logoutMsg);
                } catch (UnknownSessionException e) {
                    log.warn("未查询到sid对应的Session,应该由于client session timeout导致session已经不存在了");
                }

            }
        }
    }

    public void setSessionManager(SessionManager sessionManager) {
        this.sessionManager = sessionManager;
    }

    protected void logoutExtensive(LogoutMsg logoutMsg) {

    }

}
