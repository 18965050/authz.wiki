package cn.xyz.medusa.client.filter;

import java.util.HashMap;
import java.util.Map;

import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;

import org.apache.shiro.authc.AuthenticationToken;
import org.apache.shiro.session.Session;
import org.apache.shiro.web.filter.authc.LogoutFilter;
import org.apache.shiro.web.util.WebUtils;

import cn.xyz.chaos.common.utils.ConfigUtils;
import cn.xyz.chaos.common.utils.IPUtils;
import cn.xyz.chaos.mvc.web.api.BaseResponseDTO;
import cn.xyz.medusa.client.MedusaPrincipal;
import cn.xyz.medusa.client.realm.MedusaClientRealm;
import cn.xyz.medusa.client.util.AuthUtils;
import cn.xyz.medusa.client.util.HttpParam;
import cn.xyz.medusa.client.util.HttpUtils;
import cn.xyz.medusa.constants.MedusaAuthConstants;
import cn.xyz.medusa.constants.MedusaConstants;
import cn.xyz.medusa.dto.ServerTokenInfoDTO;
import cn.xyz.medusa.mgr.SessionRelationManager;
import cn.xyz.medusa.mq.LogoutMsg;
import cn.xyz.medusa.utils.FrontendAppHelper;
import cn.xyz.medusa.utils.MedusaUtils;

/**
 * <pre>
 * Logout过滤器
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年7月14日 上午10:11:21
 *
 */
public class MedusaLogoutFilter extends LogoutFilter {

    private SessionRelationManager sessionRelationManager;

    @Override
    protected boolean preHandle(ServletRequest request, ServletResponse response) throws Exception {
        // (1) server logout
        Session session = MedusaUtils.getSession(false);
        if (null != session) {
            AuthenticationToken authcToken = (AuthenticationToken) session
                    .getAttribute(MedusaClientRealm.TOKEN_SESSION_KEY);
            if (null != authcToken) {
                ServerTokenInfoDTO stDTO = (ServerTokenInfoDTO) authcToken.getPrincipal();
                LogoutMsg logoutMsg = new LogoutMsg();
                logoutMsg.setGsId(stDTO.getGsId());
                MedusaPrincipal principal = AuthUtils.getCurrentPrincipal();
                if (null != principal) {
                    logoutMsg.setUserId(principal.getUserId());
                }
                logoutMsg.setAppId(Integer.valueOf(ConfigUtils.getProperty(MedusaConstants.COMMON_APP_ID)));
                logoutMsg.setAppName(ConfigUtils.getProperty(MedusaConstants.COMMON_APP_NAME));
                logoutMsg.setAppIp(IPUtils.getIP(WebUtils.toHttp(request)));
                logoutMsg.setAppUrl(WebUtils.toHttp(request).getRequestURI());
                logoutMsg.setLogoutType(MedusaAuthConstants.LogoutTypeEnum.LOGOUT_TYPE_CLIENT.getCode());

                Map<String, String> paramMap = new HashMap<String, String>();
                paramMap.put("logoutMsg", FrontendAppHelper.toJson(logoutMsg));
                HttpParam httpParam = new HttpParam()
                        .setScheme(ConfigUtils.getProperty(MedusaConstants.SERVER_PROTOCOL))
                        .setHost(ConfigUtils.getProperty(MedusaConstants.SERVER_DOMAIN_NAME))
                        .setPort(Integer.valueOf(ConfigUtils.getProperty(MedusaConstants.SERVER_PORT)))
                        .setPath(ConfigUtils.getProperty(MedusaConstants.SERVER_LOGOUT_URL)).setParamMap(paramMap);

                BaseResponseDTO<Void> resDTO = HttpUtils.doPost(httpParam, null);

                // (2) 解除sessionId,gsid,userId之间的关联关系
                sessionRelationManager.unbind(stDTO.getGsId());
                // if (BaseResponseDTO.DEFAULT_RESPONSE_RESULT.SUCCESS.value() == resDTO.getRet()) {
                // (3)自身退出
                // client logout
                if (MedusaUtils.isAjaxRequest(request)) {
                    // 不需要跳转
                    session.stop();
                    FrontendAppHelper.writeJsonResponse(response, new BaseResponseDTO());
                } else {
                    super.preHandle(request, response);
                }

                // }
            }
        }
        return false;
    }

    public void setSessionRelationManager(SessionRelationManager sessionRelationManager) {
        this.sessionRelationManager = sessionRelationManager;
    }

}
