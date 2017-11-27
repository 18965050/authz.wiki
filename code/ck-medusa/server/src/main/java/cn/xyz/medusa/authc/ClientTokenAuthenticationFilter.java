package cn.xyz.medusa.authc;

import java.util.Map;
import java.util.Optional;

import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.shiro.web.filter.authc.AuthenticationFilter;
import org.apache.shiro.web.util.WebUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import com.google.common.collect.ImmutableMap;

import cn.xyz.chaos.mvc.web.api.BaseResponseDTO;
import cn.xyz.medusa.authc.entity.AuthUserInfo;
import cn.xyz.medusa.dto.ClientTokenInfoDTO;
import cn.xyz.medusa.dto.ServerTokenInfoDTO;
import cn.xyz.medusa.service.AuthService;
import cn.xyz.medusa.utils.FrontendAppHelper;
import cn.xyz.medusa.utils.MedusaUtils;

/**
 * 处理 ClientToken 过来认证
 */
public class ClientTokenAuthenticationFilter extends AuthenticationFilter implements ClientTokenAware {

    private static final Logger logger = LoggerFactory.getLogger(ClientTokenAuthenticationFilter.class);

    @Autowired
    private AuthService authService;

    private String urlPrefix = "";

    /**
     * 处理
     * @param request
     * @param response
     * @return
     * @throws Exception
     */
    @Override
    protected boolean onAccessDenied(ServletRequest request, ServletResponse response) throws Exception {
        Optional<ClientTokenInfoDTO> clientToken = getClientToken(request);
        if (logger.isDebugEnabled()) {
            logger.debug("Client Token 拦截， Token info : {}", clientToken.orElse(null));
        }
        // 只允许client带clientToken访问, 其他访问方式(包括服务端直接访问)均不允许
        if (!clientToken.isPresent()) {
            sendChallenge(request, response);
            return false;
        }
        authService.saveAuthInfo(request, clientToken.get());
        if (MedusaUtils.isLogined()) {
            // 如果登录了，直接记录相关信息，跳转
            Optional<AuthUserInfo> authUserInfoOptional = AuthUserInfo.getAuthUserInfo(request);
            authUserInfoOptional.ifPresent((authUserInfo) -> {
                // 从 SSO Client 过来的，生成 Token 返回 Client, 否则不处理
                if (authUserInfo.isFromSsoClient()) {
                    if (logger.isDebugEnabled()) {
                        logger.debug("用户已经登录，且来自 sso Client 记录信息，生成 ServerToken 并跳转！");
                    }
                    authUserInfo.setAutoLogin(true);// 设置自动登录
                    authService.logLoginAction(request, authUserInfo);
                    ServerTokenInfoDTO serverTokenInfoDTO = authService.generateServerToken(request, authUserInfo);
                    // 跳转内部含 AJAX 处理
                    authService.ensureRedirectToClient(request, response, authUserInfo, serverTokenInfoDTO);
                }
                // 登录成功, 清除AuthUserInfo
                AuthUserInfo.clearAuthUserInfoFromSession(request);
            });
        } else {
            // 未登录,返回登录页面
            if (logger.isDebugEnabled()) {
                logger.debug("用户未登录，返回浏览器，要求用户登录！");
            }
            if (MedusaUtils.isAjaxRequest(request)) {
                // ajax， 返回对应信息
                ImmutableMap<String, String> param = ImmutableMap.of("loginUrl", getUrlPrefix() + getLoginUrl());
                BaseResponseDTO<Map<String, String>> responseDTO = new BaseResponseDTO<>(param);
                FrontendAppHelper.writeJsonResponse(response, responseDTO);
            } else {
                redirectToLogin(request, response);
            }
        }
        return false;
    }

    /**
     * 返回失败，通过设置响应 HTTP <code>400</code>
     * @param request
     * @param response
     * @return
     */
    protected boolean sendChallenge(ServletRequest request, ServletResponse response) {
        if (logger.isDebugEnabled()) {
            logger.debug("获取ServerToken失败，请求不合法。返回失败响应 400！");
        }
        HttpServletResponse httpResponse = WebUtils.toHttp(response);
        httpResponse.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        return false;
    }

    /**
     * ClientToken 认证 filter 会被配置为只支持一些请求方法。只有在这些情况下才处理。<br/>
     * 不需要处理则直接过；如果没配置任何方法，则默认处理 GET 请求
     *
     * <pre>
     *    [urls]
     *    /getTicket/** = clientToken[GET]
     * </pre>
     *
     * @param request
     * @param response
     * @param mappedValue
     * @return
     */
    @Override
    protected boolean isAccessAllowed(ServletRequest request, ServletResponse response, Object mappedValue) {
        HttpServletRequest httpRequest = WebUtils.toHttp(request);
        String httpMethod = httpRequest.getMethod();
        boolean needHandler = false; // 默认不处理

        // 只有配置的方法会执行 filter，返回正确的结果和处理流程。其他方法一律不处理，直接过
        String[] methods = (String[]) (mappedValue == null ? new String[0] : mappedValue);
        if (methods.length == 0) {
            // 没配置，默认处理 GET
            needHandler = httpMethod.equalsIgnoreCase("GET");
        } else {
            for (String m : methods) {
                if (httpMethod.equalsIgnoreCase(m)) {
                    needHandler = true;
                    break;
                }
            }
        }

        return !needHandler;
    }

    public String getUrlPrefix() {
        return urlPrefix;
    }

    public void setUrlPrefix(String urlPrefix) {
        this.urlPrefix = urlPrefix;
    }
}
