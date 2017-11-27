package cn.xyz.medusa.mq;

import org.apache.shiro.session.Session;
import org.apache.shiro.session.mgt.DefaultSessionKey;
import org.apache.shiro.session.mgt.SessionManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import cn.xyz.chaos.common.utils.ConfigUtils;
import cn.xyz.chaos.mq.fmq.wrapper.AbstractMessageHandler;
import cn.xyz.medusa.constants.MedusaConstants;
import cn.xyz.medusa.mgr.SessionRelationManager;
import cn.xyz.medusa.service.AuthService;
import cn.xyz.medusa.utils.StringUtils;

/**
 * <pre>
 * 已作废, server端logout目前采用http同步的方式处理, 请参见
 * {@link cn.xyz.medusa.web.controller.AuthController#logout}
 * </pre>
 */

@Deprecated
public class LogoutMsgHandler extends AbstractMessageHandler<LogoutMsg> {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    private SessionManager sessionManager;

    private SessionRelationManager sessionRelationManager;

    @Autowired
    private AuthService authService;

    public void setSessionManager(SessionManager sessionManager) {
        this.sessionManager = sessionManager;
    }

    public void setSessionRelationManager(SessionRelationManager sessionRelationManager) {
        this.sessionRelationManager = sessionRelationManager;
    }

    @Override
    public void doHandleMessage(LogoutMsg logoutMsg) {

        String appId = String.valueOf(logoutMsg.getAppId());
        String gsId = logoutMsg.getGsId();

        /**
         * <pre>
         * (1) client触发的server端登出
         * (2) server端timeout登出
         * </pre>
         */
        if (StringUtils.isNotBlank(appId) && !appId.equals(ConfigUtils.getProperty(MedusaConstants.COMMON_APP_ID))) {
            String sid = sessionRelationManager.getSessionIdByGsId(gsId);
            Session session = sessionManager.getSession(new DefaultSessionKey(sid));
            if (null == session) {
                logger.debug("session 为 null");
                return;
            }
            authService.logLogoutAction(logoutMsg);

            // (2)解除sessionId,gsid,userId之间的关联关系
            sessionRelationManager.unbind(gsId);

            // (3) client logout
            session.stop();
        }
        // 通知 spa client 用户退出

        logger.debug("登出成功");
    }

}
