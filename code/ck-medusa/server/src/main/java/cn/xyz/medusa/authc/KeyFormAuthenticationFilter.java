package cn.xyz.medusa.authc;

import java.io.IOException;
import java.util.HashMap;
import java.util.Optional;

import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;

import org.apache.shiro.authc.AuthenticationException;
import org.apache.shiro.authc.AuthenticationToken;
import org.apache.shiro.authc.ConcurrentAccessException;
import org.apache.shiro.authc.DisabledAccountException;
import org.apache.shiro.authc.IncorrectCredentialsException;
import org.apache.shiro.authc.LockedAccountException;
import org.apache.shiro.authc.UnknownAccountException;
import org.apache.shiro.subject.Subject;
import org.apache.shiro.web.filter.authc.FormAuthenticationFilter;
import org.apache.shiro.web.util.WebUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import cn.xyz.chaos.mvc.web.api.BaseResponseDTO;
import cn.xyz.io.admin.auth.api.constant.AuthConstants;
import cn.xyz.medusa.authc.entity.AuthUserInfo;
import cn.xyz.medusa.authc.entity.UserInfo;
import cn.xyz.medusa.authc.entity.WithPasswordToken;
import cn.xyz.medusa.dto.ClientTokenInfoDTO;
import cn.xyz.medusa.dto.ServerTokenInfoDTO;
import cn.xyz.medusa.mgr.SessionRelationManager;
import cn.xyz.medusa.service.AuthService;
import cn.xyz.medusa.utils.AuthzCacheUtils;
import cn.xyz.medusa.utils.FrontendAppHelper;
import cn.xyz.medusa.utils.MedusaUtils;

/**
 * 登陆表单验证，处理用户登录 Token 创建，处理登陆成功失败流程
 */
public class KeyFormAuthenticationFilter extends FormAuthenticationFilter implements ClientTokenAware {

    private static final Logger logger = LoggerFactory.getLogger(KeyFormAuthenticationFilter.class);

    public static final String DEFAULT_KEY_PARAM = "dynamickey";
    public static final String DEFAULT_AUTH_LEVEL_PARAM = "authLevel";

    private String keyParam = DEFAULT_KEY_PARAM;
    private String authLevelParam = DEFAULT_AUTH_LEVEL_PARAM;

    @Autowired
    private AuthService authService;

    @Autowired
    private SessionRelationManager sessionRelationManager;

    @Override
    protected void redirectToLogin(ServletRequest request, ServletResponse response) throws IOException {
        if (MedusaUtils.isAjaxRequest(request)) {
            BaseResponseDTO<Object> responseDTO = new BaseResponseDTO<>();
            responseDTO.setRet(BaseResponseDTO.DEFAULT_RESPONSE_RESULT.AUTHEN_FAIL.value());
            responseDTO.addError(BaseResponseDTO.DEFAULT_RESPONSE_RESULT.AUTHEN_FAIL.desc());
            FrontendAppHelper.writeJsonResponse(response, responseDTO);
        } else {
            super.redirectToLogin(request, response);
        }
    }

    @Override
    protected AuthenticationToken createToken(ServletRequest request, ServletResponse response) {
        /**
         * <pre>
         * (1)如果登录传递 clientToken，则更新clientToken==>针对client登录带token信息
         * (2)否则clientToken从authUserInfo中获取==>针对client登录失败,server重新跳转登录接口
         * (3)如果server直接登录,则没有clientToken
         * </pre>
         */
        Optional<ClientTokenInfoDTO> clientToken = getClientToken(request);
        clientToken.ifPresent((token) -> {
            AuthUserInfo authUserInfo = AuthUserInfo.getAuthUserInfo(request).orElseGet(() -> {
                AuthUserInfo userInfo = new AuthUserInfo();
                // 直接登录的，不存到 session 中
                userInfo.saveAuthUserInfo(request, true);
                return userInfo;
            });
            authUserInfo.setClientToken(token);
        });

        String username = getUsername(request);
        String password = getPassword(request);
        boolean rememberMe = isRememberMe(request);
        String dynamickey = getKey(request);
        String host = getHost(request);
        Integer authLevel = getAuthLevel(request);

        return new WithPasswordToken(username, password, rememberMe, host, dynamickey, authLevel);
    }

    @Override
    protected boolean onLoginSuccess(AuthenticationToken token, Subject subject, ServletRequest request,
            ServletResponse response) throws Exception {
        // 用户登录成功,取之前的上下文，看看有没有用户信息
        Optional<AuthUserInfo> authUserInfoOptional = AuthUserInfo.getAuthUserInfo(request);
        // 如果 authUserInfo 木有，应该是从本机过来的.生成一个新的authUserInfo给日志记录使用
        AuthUserInfo authUserInfo = authUserInfoOptional.orElseGet(() -> {
            AuthUserInfo userInfo = new AuthUserInfo();
            return userInfo;
        });

        UserInfo info = (UserInfo) subject.getPrincipal();
        authUserInfo.setUserInfo(info);
        authUserInfo.setSavedRequest(WebUtils.getSavedRequest(request));
        authUserInfo.saveAuthUserInfo(request, true);

        // 记录登录日志及相关信息
        authService.logLoginAction(request, authUserInfo);

        // 从 SSO Client 过来的，生成 Token 返回 Client
        if (authUserInfo.isFromSsoClient()) {
            ServerTokenInfoDTO serverTokenInfoDTO = authService.generateServerToken(request, authUserInfo);
            authService.ensureRedirectToClient(request, response, authUserInfo, serverTokenInfoDTO);
            // 跳转后，不继续后续处理流程, 将 session 内的登录认证信息清理掉
            // TODO 清理 session 内登录信息
        } else {
            // 非 client 过来，ajax 处理或直接跳转
            if (MedusaUtils.isAjaxRequest(request)) {
                // 返回基本的用户信息
                HashMap<String, Object> rsMap = new HashMap<>();
                rsMap.put("isLogin", true);
                rsMap.put("userDTO", AuthzCacheUtils.getFrontUserDTO(AuthUtils.getCurrentUser().getId()));
                FrontendAppHelper.writeJsonResponse(response, new BaseResponseDTO<>(rsMap));
            } else {
                issueSuccessRedirect(request, response);
            }
        }

        // 绑定 gsId、sessionId、userId 关系，存入缓存
        HttpServletRequest httpServletRequest = (HttpServletRequest) request;
        sessionRelationManager.bind(authUserInfo.getGsId(), httpServletRequest.getSession().getId());

        // 登录成功, 清除AuthUserInfo
        AuthUserInfo.clearAuthUserInfoFromSession(request);

        return false;
    }

    @Override
    protected boolean onLoginFailure(AuthenticationToken token, AuthenticationException e, ServletRequest request,
            ServletResponse response) {
        // 日志记录
        Optional<AuthUserInfo> authUserInfoOptional = AuthUserInfo.getAuthUserInfo(request);
        AuthUserInfo authUserInfo = authUserInfoOptional.orElseGet(() -> {
            AuthUserInfo userInfo = new AuthUserInfo();
            return userInfo;
        });

        // 记录登录日志及相关信息
        authService.logLoginAction(request, authUserInfo);

        if (MedusaUtils.isAjaxRequest(request)) {
            // 返回基本的用户信息
            BaseResponseDTO<UserInfo> responseDTO = new BaseResponseDTO<>(AuthUtils.getCurrentUser());
            responseDTO.setRet(BaseResponseDTO.DEFAULT_RESPONSE_RESULT.AUTHEN_FAIL.value());
            responseDTO.addError("认证失败！" + e.getMessage());
            FrontendAppHelper.writeJsonResponse(response, responseDTO);
            // ajax 请求，不用回到登录页
            return false;
        }
        return super.onLoginFailure(token, e, request, response);
    }

    @Override
    protected void setFailureAttribute(ServletRequest request, AuthenticationException ae) {
        String errorMessage = null;
        if (ae instanceof ConcurrentAccessException) {
            // 并发访问（同账号多处登陆）
        } else if (ae instanceof LockedAccountException) {
            // 锁定（DisabledAccountException的一种）
        } else if (ae instanceof UnknownAccountException || ae instanceof DisabledAccountException
                || ae instanceof IncorrectCredentialsException) {
            // 已定义错误消息
            errorMessage = ae.getMessage();
        } else {
            // 非已确定的账号异常，可能是服务器异常
            errorMessage = ae.getMessage();
        }
        request.setAttribute(getFailureKeyAttribute(), errorMessage);
    }

    private Integer getAuthLevel(ServletRequest request) {
        String authLevelString = WebUtils.getCleanParam(request, getAuthLevelParam());
        int authLevel = AuthConstants.AuthTypeEnum.AUTH_TYPE_JDBC.getCode();
        try {
            authLevel = Integer.parseInt(authLevelString);
        } catch (NumberFormatException ignored) {
            if (logger.isDebugEnabled()) {
                logger.debug("表单认证类型解析异常， authLevelString: {}", authLevelString);
            }
        }
        return authLevel;
    }

    /**
     * @param request
     * @return
     */
    protected String getKey(ServletRequest request) {
        return WebUtils.getCleanParam(request, getKeyParam());
    }

    /**
     * @return the keyParam
     */
    public String getKeyParam() {
        return keyParam;
    }

    /**
     * @param keyParam the keyParam to set
     */
    public void setKeyParam(String keyParam) {
        this.keyParam = keyParam;
    }

    public String getAuthLevelParam() {
        return authLevelParam;
    }

    public void setAuthLevelParam(String authLevelParam) {
        this.authLevelParam = authLevelParam;
    }

}
