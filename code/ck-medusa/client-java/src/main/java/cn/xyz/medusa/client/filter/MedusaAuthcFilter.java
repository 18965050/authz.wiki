package cn.xyz.medusa.client.filter;

import cn.xyz.chaos.common.utils.ConfigUtils;
import cn.xyz.chaos.mvc.web.api.BaseResponseDTO;
import cn.xyz.medusa.client.MedusaPrincipal;
import cn.xyz.medusa.client.entity.SpaGetUserInfo;
import cn.xyz.medusa.client.entity.SpaLoginInfo;
import cn.xyz.medusa.client.entity.SpaRqServer;
import cn.xyz.medusa.client.realm.MedusaClientRealm;
import cn.xyz.medusa.client.token.MedusaToken;
import cn.xyz.medusa.client.util.AuthUtils;
import cn.xyz.medusa.constants.MQConst;
import cn.xyz.medusa.constants.MedusaConstants;
import cn.xyz.medusa.dto.ClientTokenInfoDTO;
import cn.xyz.medusa.dto.ServerTokenInfoDTO;
import cn.xyz.medusa.utils.*;
import org.apache.shiro.ShiroException;
import org.apache.shiro.authc.AuthenticationException;
import org.apache.shiro.authc.AuthenticationToken;
import org.apache.shiro.session.Session;
import org.apache.shiro.subject.Subject;
import org.apache.shiro.util.Initializable;
import org.apache.shiro.web.filter.AccessControlFilter;
import org.apache.shiro.web.filter.authc.AuthenticatingFilter;
import org.apache.shiro.web.util.SavedRequest;
import org.apache.shiro.web.util.WebUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * 认证过滤器
 *
 * @author lvchenggang
 */
public class MedusaAuthcFilter extends AuthenticatingFilter implements Initializable {

    private Logger logger = LoggerFactory.getLogger(this.getClass());

    private static final String DEFAULT_FILTER_NAME = "MEDUSA_AUTHC_FILTER";

    private ExecutorService aliveTouchExecutor;

    /**
     * 认证判断中心流程
     */
    @Override
    protected boolean onAccessDenied(ServletRequest request, ServletResponse response) throws Exception {
        /* 判断是否为SSO Server登录后返回的authUrl, 需要client进行ticket验证 */
        if (this.isClientCallback(request)) {
            return this.executeLogin(request, response);
        } /* 是否为SPA获取用户信息的请求 */ else if (this.isAjaxGetUserInfo(request)) {
            /**
             * <pre>
             * 由于isAccessAllowed方法对SpaGetUserInfo返回的是false, 因此Spa获取用户信息时, 不管是否登录,都一定会走到此处.
             * 所以此处需要判断是否登录
             * 登录: 说明是isAccessAllowed走过来的, spa已经获取到了用户信息
             * 非登录: spa需要获取登录信息
             * </pre>
             */
            if (!MedusaUtils.isLogined()) {
                try {
                    BaseResponseDTO<SpaGetUserInfo> baseResponseDTO = new BaseResponseDTO<SpaGetUserInfo>();
                    SpaGetUserInfo spaGetUserInfo = new SpaGetUserInfo();
                    spaGetUserInfo.setIsLogin(false);
                    String serverFullGetTicketUrl = ConfigUtils.getProperty(MedusaConstants.SERVER_PROTOCOL) + "://"
                        + ConfigUtils.getProperty(MedusaConstants.SERVER_DOMAIN_NAME) + ":"
                        + ConfigUtils.getProperty(MedusaConstants.SERVER_PORT)
                        + ConfigUtils.getProperty(MedusaConstants.SERVER_GETTICKET_URL);
                    spaGetUserInfo.setGetServerTicketUrl(serverFullGetTicketUrl);
                    ClientTokenInfoDTO ctDTO = new ClientTokenInfoDTO();
                    ctDTO.setAppId(Integer.valueOf(ConfigUtils.getProperty(MedusaConstants.COMMON_APP_ID)));
                    ctDTO.setUrl(WebUtils.toHttp(request).getParameter(MedusaConstants.SPA_REFERER_URL));

                    String clientFullCallbackUrl = ConfigUtils.getProperty(MedusaConstants.CLIENT_ADDRESS)
                        + ConfigUtils.getProperty(MedusaConstants.CLIENT_CALLBACK_URL);
                    ctDTO.setCallbackUrl(clientFullCallbackUrl);
                    ctDTO.setRequestTime(new Date());
                    SpaRqServer rqServer = new SpaRqServer();
                    rqServer.set_ct(TokenUtils.generateClientToken(ctDTO));
                    spaGetUserInfo.setRqServer(rqServer);
                    baseResponseDTO.setData(spaGetUserInfo);
                    FrontendAppHelper.writeJsonResponse(response, baseResponseDTO);
                } catch (Exception e) {
                    this.logger.error("SPA获取SSO认证信息失败", e);
                }
            }
        } else {
            WebUtils.saveRequest(request);
            this.issueGetTicketRedirect(request, response);
        }

        return false;
    }

    @Override
    protected boolean isAccessAllowed(ServletRequest request, ServletResponse response, Object mappedValue) {
        // spa请求登录,不管是否已经登录,一律返回false,便于onAccessDenied方法执行登录操作
        if (this.isAjaxClientCallback(request)) {
            return false;
        }
        boolean accessAllowed = super.isAccessAllowed(request, response, mappedValue);
        if (accessAllowed) {
            Session session = MedusaUtils.getSession(false);
            if (null != session) {
                MedusaPrincipal principal = AuthUtils.getCurrentPrincipalFromSession(session);
                if (null != principal) {
                    if (this.isAjaxGetUserInfo(request)) {
                        try {
                            BaseResponseDTO<SpaGetUserInfo> baseResponseDTO = new BaseResponseDTO<SpaGetUserInfo>();
                            SpaGetUserInfo spaGetUserInfo = new SpaGetUserInfo();
                            spaGetUserInfo.setIsLogin(true);
                            spaGetUserInfo.setUserDTO(AuthzCacheUtils.getFrontUserDTO(principal.getUserId()));
                            baseResponseDTO.setData(spaGetUserInfo);
                            FrontendAppHelper.writeJsonResponse(response, baseResponseDTO);
                            // 防止FilterChain继续下一个Filter
                            accessAllowed = false;
                        } catch (Exception e) {
                            this.logger.error("SPA获取用户信息失败", e);
                        }
                    }
                    long lastVisitTime = (Long) session.getAttribute(MedusaClientRealm.LASTALIVETOUCHTIME_SESSION_KEY);
                    ServerTokenInfoDTO stDTO = (ServerTokenInfoDTO) ((AuthenticationToken) session
                        .getAttribute(MedusaClientRealm.TOKEN_SESSION_KEY)).getPrincipal();

                    if (System.currentTimeMillis() - lastVisitTime >= stDTO.getAliveTouchTimeInterval()) {
                        session.setAttribute(MedusaClientRealm.LASTALIVETOUCHTIME_SESSION_KEY, System.currentTimeMillis());
                        this.aliveTouchExecutor.execute(new AliveTouch(principal));
                    }
                }
            }

        }

        return accessAllowed;

    }

    @Override
    protected boolean onLoginFailure(AuthenticationToken token, AuthenticationException e, ServletRequest request,
                                     ServletResponse response) {
        if (MedusaUtils.isAjaxRequest(request)) {
            BaseResponseDTO<SpaLoginInfo> baseResponseDTO = new BaseResponseDTO<SpaLoginInfo>();
            baseResponseDTO.setRet(BaseResponseDTO.DEFAULT_RESPONSE_RESULT.AUTHEN_FAIL.value());
            baseResponseDTO.addError(BaseResponseDTO.DEFAULT_RESPONSE_RESULT.AUTHEN_FAIL.desc());
            SpaLoginInfo spaLoginInfo = new SpaLoginInfo();
            baseResponseDTO.setData(spaLoginInfo);
            spaLoginInfo.setIsLogin(Boolean.FALSE);
            FrontendAppHelper.writeJsonResponse(response, baseResponseDTO);
        } else {
            try {
                this.issueGetTicketRedirect(request, response);
            } catch (IOException ioe) {
                logger.error("不能重定向到SSO Server获取ticket的url", ioe);
            }
        }

        return super.onLoginFailure(token, e, request, response);
    }

    private void issueGetTicketRedirect(ServletRequest request, ServletResponse response) throws IOException {
        String loginUrl = this.getLoginUrl();
        ClientTokenInfoDTO ctDTO = new ClientTokenInfoDTO();
        ctDTO.setAppId(Integer.valueOf(ConfigUtils.getProperty(MedusaConstants.COMMON_APP_ID)));
        ctDTO.setUrl(WebUtils.getSavedRequest(request).getRequestUrl());
        String clientFullCallbackUrl = ConfigUtils.getProperty(MedusaConstants.CLIENT_ADDRESS)
            + ConfigUtils.getProperty(MedusaConstants.CLIENT_CALLBACK_URL);
        ctDTO.setCallbackUrl(clientFullCallbackUrl);
        ctDTO.setRequestTime(new Date());
        Map<String, String> map = new HashMap<String, String>();
        map.put(MedusaConstants.CLIENT_TOKEN, TokenUtils.generateClientToken(ctDTO));
        WebUtils.issueRedirect(request, response, loginUrl, map);
    }

    /**
     * 创建Shiro Token, 给SecurityManager认证用
     */
    @Override
    protected AuthenticationToken createToken(ServletRequest request, ServletResponse response) throws Exception {
        HttpServletRequest httpReq = WebUtils.toHttp(request);
        String st = httpReq.getParameter(MedusaConstants.SERVER_TOKEN);
        ServerTokenInfoDTO stDTO = TokenUtils.resolveServerToken(st);
        return new MedusaToken(stDTO);
    }

    /**
     * 认证成功跳转
     */
    @Override
    protected boolean onLoginSuccess(AuthenticationToken token, Subject subject, ServletRequest request,
                                     ServletResponse response) throws Exception {
        // 判断是否为ajax请求
        if (MedusaUtils.isAjaxRequest(request)) {
            BaseResponseDTO<SpaLoginInfo> baseResponseDTO = new BaseResponseDTO<SpaLoginInfo>();
            SpaLoginInfo spaLoginInfo = new SpaLoginInfo();
            baseResponseDTO.setData(spaLoginInfo);
            spaLoginInfo.setIsLogin(Boolean.TRUE);
            String successUrl = null;
            SavedRequest savedRequest = WebUtils.getAndClearSavedRequest(request);
            if (savedRequest != null && savedRequest.getMethod().equalsIgnoreCase(AccessControlFilter.GET_METHOD)) {
                successUrl = savedRequest.getRequestUrl();
            } else {
                successUrl = this.getSuccessUrl();
            }
            spaLoginInfo.setSuccessUrl(successUrl);
            spaLoginInfo.setUserDTO(AuthzCacheUtils.getFrontUserDTO(AuthUtils.getCurrentPrincipal().getUserId()));
            FrontendAppHelper.writeJsonResponse(response, baseResponseDTO);
        } else {
            issueSuccessRedirect(request, response);
        }

        return false;
    }

    private boolean isClientCallback(ServletRequest request) {
        HttpServletRequest httpReq = WebUtils.toHttp(request);
        String uri = httpReq.getRequestURI();
        String st = httpReq.getParameter(MedusaConstants.SERVER_TOKEN);
        return ConfigUtils.getProperty(MedusaConstants.CLIENT_CALLBACK_URL).equals(uri) && StringUtils.isNotBlank(st);
    }

    private boolean isAjaxClientCallback(ServletRequest request) {
        return this.isClientCallback(request) && MedusaUtils.isAjaxRequest(request);
    }

    private boolean isAjaxGetUserInfo(ServletRequest request) {
        if (MedusaUtils.isAjaxRequest(request)) {
            HttpServletRequest httpReq = WebUtils.toHttp(request);
            String uri = httpReq.getRequestURI();
            String referer = httpReq.getParameter(MedusaConstants.SPA_REFERER_URL);
            return ConfigUtils.getProperty(MedusaConstants.SPA_USERINFO_URL).equals(uri)
                && StringUtils.isNotBlank(referer);
        } else {
            return false;
        }

    }

    /**
     * <pre>
     * 由于 {@link org.apache.shiro.web.filter.mgt.DefaultFilterChainManager#addFilter(String, javax.servlet.Filter, boolean)}
     * 对于添加的自定义Filter不会初始化, 因此初始化方法{@link org.apache.shiro.web.servlet.AbstractFilter#onFilterConfigSet()}不会被调用.
     * 为解决Filter初始化问题, 使之实现{@link org.apache.shiro.util.Initializable}接口. 这样可通过配置{@link org.apache.shiro.spring.LifecycleBeanPostProcessor}
     * 来实现初始化
     * </pre>
     */
    @Override
    public void init() throws ShiroException {
        this.setName(DEFAULT_FILTER_NAME);
        // new ThreadPoolExecutor
        this.aliveTouchExecutor = new ThreadPoolExecutor(1, 1, 0L, TimeUnit.MILLISECONDS,
            new LinkedBlockingQueue<Runnable>(1000), new NamedThreadFactory("aliveTouch", true));
        String serverFullGetTicketUrl = ConfigUtils.getProperty(MedusaConstants.SERVER_PROTOCOL) + "://"
            + ConfigUtils.getProperty(MedusaConstants.SERVER_DOMAIN_NAME) + ":"
            + ConfigUtils.getProperty(MedusaConstants.SERVER_PORT)
            + ConfigUtils.getProperty(MedusaConstants.SERVER_GETTICKET_URL);
        super.setLoginUrl(serverFullGetTicketUrl);
    }

    @Override
    public void destroy() {
        this.aliveTouchExecutor.shutdown();
        super.destroy();
    }

    private class AliveTouch implements Runnable {

        private MedusaPrincipal principal;

        private Logger logger = LoggerFactory.getLogger(this.getClass());

        public AliveTouch(MedusaPrincipal principal) {
            this.principal = principal;
        }

        @Override
        public void run() {
            Map<String, String> data = new HashMap<String, String>();
            data.put(MedusaConstants.SERVER_GSID, principal.getGsId());
            data.put(MedusaConstants.COMMON_APP_NAME, ConfigUtils.getProperty(MedusaConstants.COMMON_APP_NAME));
            MqUtils.sendSyncMsg(MQConst.TOPIC_SSO_KEEPALIVE, data, "client端keepAlive");
        }

    }

}
