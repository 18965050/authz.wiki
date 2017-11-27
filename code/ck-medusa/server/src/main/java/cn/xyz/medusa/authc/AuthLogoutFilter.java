package cn.xyz.medusa.authc;

import java.util.Optional;

import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletResponse;

import org.apache.shiro.session.SessionException;
import org.apache.shiro.subject.Subject;
import org.apache.shiro.web.filter.authc.LogoutFilter;
import org.apache.shiro.web.util.WebUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import com.focustech.fmq.producer.exception.FmqException;

import cn.xyz.chaos.common.utils.ConfigUtils;
import cn.xyz.chaos.common.utils.IPUtils;
import cn.xyz.chaos.mvc.web.api.BaseResponseDTO;
import cn.xyz.medusa.authc.entity.UserInfo;
import cn.xyz.medusa.constants.MQConst;
import cn.xyz.medusa.constants.MedusaAuthConstants;
import cn.xyz.medusa.constants.MedusaConstants;
import cn.xyz.medusa.mgr.SessionRelationManager;
import cn.xyz.medusa.mq.LogoutMsg;
import cn.xyz.medusa.service.AuthService;
import cn.xyz.medusa.utils.FrontendAppHelper;
import cn.xyz.medusa.utils.MedusaUtils;
import cn.xyz.medusa.utils.MqUtils;

/**
 * @author zhangpeng0913
 * @date 2017/6/7.
 */
public class AuthLogoutFilter extends LogoutFilter implements ClientTokenAware {

    private static final Logger logger = LoggerFactory.getLogger(AuthLogoutFilter.class);

    @Autowired
    private AuthService authService;

    @Autowired
    private SessionRelationManager sessionRelationManager;

    @Override
    protected boolean preHandle(ServletRequest request, ServletResponse response) throws Exception {
        Subject subject = getSubject(request, response);
        try {
            // 删除 gsId、sessionId、userId 关联关系
            String gsId = sessionRelationManager.getGsIdBySessionId(MedusaUtils.getSessionId(request));
            sessionRelationManager.unbind(gsId);

            LogoutMsg logoutMsg = new LogoutMsg();
            logoutMsg.setGsId(gsId);
            logoutMsg.setUserId(Optional.ofNullable(AuthUtils.getCurrentUser()).orElse(new UserInfo()).getId());
            logoutMsg.setAppId(Integer.valueOf(ConfigUtils.getProperty(MedusaConstants.COMMON_APP_ID)));
            logoutMsg.setAppName(ConfigUtils.getProperty(MedusaConstants.COMMON_APP_NAME));
            logoutMsg.setAppIp(IPUtils.getIP(WebUtils.toHttp(request)));
            logoutMsg.setAppUrl(WebUtils.toHttp(request).getRequestURI());
            logoutMsg.setLogoutType(MedusaAuthConstants.LogoutTypeEnum.LOGOUT_TYPE_SERVER.getCode());

            logLogoutActionForServer(logoutMsg);
            subject.logout();

            // 将删除的关联关系发送消息到主题
            MqUtils.sendSyncMsg(MQConst.TOPIC_SSO_LOGOUT, logoutMsg, "server端登出");

            if (MedusaUtils.isAjaxRequest(request)) {
                FrontendAppHelper.writeJsonResponse(response, new BaseResponseDTO<>());
            } else {
                issueRedirect(request, response, getRedirectUrl());
            }
        } catch (SessionException ise) {
            if (logger.isDebugEnabled()) {
                logger.debug("在注销期间遇到会话异常。这通常可以安全地忽略。", ise);
            }
        } catch (FmqException fe) {
            if (logger.isDebugEnabled()) {
                logger.debug("登出消息发送失败！", fe);
            }
        } catch (Exception e) {
            logger.error("重定向失败！ \n rdirectUrl: {} \n Exception:{}", getRedirectUrl(), e.getMessage());
        }
        return false;
    }

    /**
     * Issues an HTTP redirect to the specified URL after subject logout. This implementation simply calls
     * {@code WebUtils.}{@link WebUtils#issueRedirect(javax.servlet.ServletRequest, javax.servlet.ServletResponse, String)
     * issueRedirect(request,response,redirectUrl)}.
     *
     * @param request the incoming Servlet request
     * @param response the outgoing Servlet response
     * @param redirectUrl the URL to where the browser will be redirected immediately after Subject logout.
     * @throws Exception if there is any error.
     */
    protected void issueRedirect(ServletRequest request, ServletResponse response, String redirectUrl)
            throws Exception {
        WebUtils.issueRedirect(request, response, redirectUrl);
    }

    private void logLogoutActionForServer(LogoutMsg logoutMsg) {
        if (logger.isDebugEnabled()) {
            logger.info("服务端触发登出请求");
        }

        if (MedusaUtils.isLogined()) {
            authService.logLogoutAction(logoutMsg);
        } else {
            if (logger.isDebugEnabled()) {
                logger.debug("用户未登录，无需执行登出处理");
            }
        }
    }

    /**
     * 返回失败，通过设置响应 HTTP <code>400</code>
     * @param response
     * @return
     */
    protected boolean sendChallenge(ServletResponse response) {
        if (logger.isDebugEnabled()) {
            logger.debug("获取ClientToken失败，请求不合法。返回失败响应 400！");
        }
        HttpServletResponse httpResponse = WebUtils.toHttp(response);
        httpResponse.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        return false;
    }

}
