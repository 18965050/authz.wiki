package cn.xyz.medusa.service;

import java.io.IOException;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;

import org.apache.commons.lang3.ObjectUtils;
import org.apache.shiro.authc.AuthenticationException;
import org.apache.shiro.authc.AuthenticationInfo;
import org.apache.shiro.authc.AuthenticationToken;
import org.apache.shiro.authc.SimpleAuthenticationInfo;
import org.apache.shiro.session.Session;
import org.apache.shiro.session.mgt.DefaultSessionKey;
import org.apache.shiro.session.mgt.SessionManager;
import org.apache.shiro.web.util.SavedRequest;
import org.apache.shiro.web.util.WebUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springside.modules.nosql.redis.JedisTemplate;
import org.springside.modules.nosql.redis.JedisTemplate.JedisAction;
import org.springside.modules.nosql.redis.JedisTemplate.JedisActionNoResult;

import com.google.common.base.Preconditions;

import cn.xyz.chaos.common.utils.ConfigUtils;
import cn.xyz.chaos.common.utils.IPUtils;
import cn.xyz.chaos.mvc.web.api.BaseResponseDTO;
import cn.xyz.io.admin.auth.api.AdmUserProvider;
import cn.xyz.io.admin.auth.api.LoginAndLogoutLogProvider;
import cn.xyz.io.admin.auth.api.base.dto.AuditDTO;
import cn.xyz.io.admin.auth.api.dto.Adm2PermissionDTO;
import cn.xyz.io.admin.auth.api.dto.Adm2UserLoginLogDTO;
import cn.xyz.io.admin.auth.api.dto.Adm2UserLogoutLogDTO;
import cn.xyz.io.admin.auth.api.dto.AdmUserDTO;
import cn.xyz.medusa.authc.AuthUtils;
import cn.xyz.medusa.authc.entity.AuthUserInfo;
import cn.xyz.medusa.authc.entity.UserInfo;
import cn.xyz.medusa.authc.entity.WithPasswordToken;
import cn.xyz.medusa.constants.MQConst;
import cn.xyz.medusa.constants.MedusaAuthConstants;
import cn.xyz.medusa.constants.MedusaConstants;
import cn.xyz.medusa.dto.ClientTokenInfoDTO;
import cn.xyz.medusa.dto.ServerTokenInfoDTO;
import cn.xyz.medusa.mgr.SessionRelationManager;
import cn.xyz.medusa.mq.LogoutMsg;
import cn.xyz.medusa.utils.AuthzCacheUtils;
import cn.xyz.medusa.utils.FrontendAppHelper;
import cn.xyz.medusa.utils.MedusaUtils;
import cn.xyz.medusa.utils.MqUtils;
import cn.xyz.medusa.utils.StringUtils;
import cn.xyz.medusa.utils.TokenUtils;
import redis.clients.jedis.Jedis;

/**
 * 认证服务
 */
@SuppressWarnings("unchecked")
@Service
public class AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);

    @Autowired
    private AdmUserProvider admUserProvider;

    @Autowired
    private LoginAndLogoutLogProvider loginAndLogoutLogProvider;

    @Autowired
    private JedisTemplate jedisTemplate;

    @Autowired
    private SessionManager sessionManager;

    @Autowired
    private SessionRelationManager sessionRelationManager;

    public void saveAuthInfo(ServletRequest request, ClientTokenInfoDTO clientToken) {
        AuthUserInfo authUserInfo = new AuthUserInfo();
        authUserInfo.setClientToken(clientToken);
        authUserInfo.saveAuthUserInfo(request);
    }

    public ServerTokenInfoDTO generateServerToken(ServletRequest request, AuthUserInfo authUserInfo) {
        Preconditions.checkArgument(null != authUserInfo, "用户认证信息不可以为null");
        ClientTokenInfoDTO clientToken = authUserInfo.getClientToken();
        ServerTokenInfoDTO serverToken = new ServerTokenInfoDTO();
        serverToken.setAppId(clientToken.getAppId());
        serverToken.setGsId(authUserInfo.getGsId());
        serverToken.setUrl(clientToken.getUrl());
        serverToken.setVersion(clientToken.getVersion());
        serverToken.setTicket(TokenUtils.generateTicket());
        serverToken.setTicketLife(Long.valueOf(ConfigUtils.getProperty(MedusaConstants.SERVER_TICKETLIFE)));
        serverToken.setAliveTouchTimeInterval(
                Long.valueOf(ConfigUtils.getProperty(MedusaConstants.SERVER_ALIVETOUCHTIMEINTERVAL)));
        serverToken.setResponseTime(new Date());
        serverToken
                .setLoginType(authUserInfo.isAutoLogin() ? MedusaAuthConstants.LoginTypeEnum.LOGIN_TYPE_AUTO.getCode()
                        : MedusaAuthConstants.LoginTypeEnum.LOGIN_TYPE_UNAUTHERIZED.getCode());
        if (null != AuthUtils.getCurrentUser()) {
            AdmUserDTO admUserDTO = admUserProvider.queryByUserId(AuthUtils.getCurrentUser().getId());
            if (null != admUserDTO) {
                // 记录 Ticket 缓存
                Long expiredSeconds = serverToken.getTicketLife() / 1000;
                saveTicketCache(serverToken.getTicket(), admUserDTO, expiredSeconds.intValue());
            }
        }

        return serverToken;
    }

    /**
     * 登录日志记录
     * @param request
     * @param authUserInfo
     * @return
     */
    public boolean logLoginAction(ServletRequest request, AuthUserInfo authUserInfo) {
        if (null == authUserInfo) {
            return false;
        }
        Adm2UserLoginLogDTO adm2UserLoginLogDTO = new Adm2UserLoginLogDTO();
        UserInfo currentUser = AuthUtils.getCurrentUser();
        if (null != currentUser) {
            adm2UserLoginLogDTO.setUserId(currentUser.getId());
            adm2UserLoginLogDTO.setLoginResult(MedusaAuthConstants.LoginResultEnum.LOGIN_SUCCESS.getCode());
        } else {
            adm2UserLoginLogDTO.setLoginResult(MedusaAuthConstants.LoginResultEnum.LOGIN_FAILED.getCode());
        }
        adm2UserLoginLogDTO.setLoginTime(new Date());
        if (authUserInfo.isFromSsoClient()) { // 客户端登录请求
            adm2UserLoginLogDTO.setFromUrl(authUserInfo.getClientToken().getUrl());
            adm2UserLoginLogDTO.setFromApp(authUserInfo.getClientToken().getAppId());
        } else { // 服务端登录请求
            SavedRequest savedRequest = authUserInfo.getSavedRequest();
            if (savedRequest != null) {
                adm2UserLoginLogDTO.setFromUrl(savedRequest.getRequestURI());
            }
            adm2UserLoginLogDTO.setFromApp(Integer.valueOf(ConfigUtils.getProperty(MedusaConstants.COMMON_APP_ID)));
        }
        adm2UserLoginLogDTO.setFromIp(IPUtils.getIP(WebUtils.toHttp(request)));
        adm2UserLoginLogDTO.setGsId(MedusaUtils.getGsId(request));
        adm2UserLoginLogDTO
                .setLoginType(authUserInfo.isAutoLogin() ? MedusaAuthConstants.LoginTypeEnum.LOGIN_TYPE_AUTO.getCode()
                        : MedusaAuthConstants.LoginTypeEnum.LOGIN_TYPE_UNAUTHERIZED.getCode());
        loginAndLogoutLogProvider.saveAdm2UserLoginLog(adm2UserLoginLogDTO);
        return true;
    }

    /**
     * 记录登出日志
     * @param request
     * @param authUserInfo
     */
    public boolean logLogoutAction(LogoutMsg logoutMsg) {
        if (null == logoutMsg) {
            return false;
        }
        Adm2UserLogoutLogDTO adm2UserLogoutLogDTO = new Adm2UserLogoutLogDTO();
        adm2UserLogoutLogDTO.setUserId(logoutMsg.getUserId());
        adm2UserLogoutLogDTO.setLogoutResult(MedusaAuthConstants.LogoutResultEnum.LOGOUT_SUCCESS.getCode());
        adm2UserLogoutLogDTO.setLogoutTime(new Date());
        adm2UserLogoutLogDTO.setGsId(logoutMsg.getGsId());
        adm2UserLogoutLogDTO.setFromUrl(logoutMsg.getAppUrl());
        adm2UserLogoutLogDTO.setFromApp(logoutMsg.getAppId());
        adm2UserLogoutLogDTO.setFromIp(logoutMsg.getAppIp());
        adm2UserLogoutLogDTO.setLogoutType(logoutMsg.getLogoutType());
        loginAndLogoutLogProvider.saveAdm2UserLogoutLog(adm2UserLogoutLogDTO);
        return true;
    }

    /**
     * 跳转到 sso Client
     * @param request 请求
     * @param response 响应
     * @param authUserInfo 用户认证过程信息
     * @param serverTokenInfoDTO ServerToken
     * @return SUCCESS?
     */
    public boolean ensureRedirectToClient(ServletRequest request, ServletResponse response, AuthUserInfo authUserInfo,
            ServerTokenInfoDTO serverTokenInfoDTO) {
        if (logger.isDebugEnabled()) {
            logger.debug("用户认证通过，跳转到客户端。\n AuthUserInfo: {} \n ServerToken: {}", authUserInfo, serverTokenInfoDTO);
        }
        Preconditions.checkArgument(null != authUserInfo && null != serverTokenInfoDTO, "用户认证信息和ServerToken不可以为null");
        ClientTokenInfoDTO clientToken = authUserInfo.getClientToken();
        String clientCallbackUrl = clientToken.getCallbackUrl();
        // 构造客户端使用参数
        Map<String, String> params = new HashMap<>();
        // serverToken
        String serverToken = ObjectUtils.defaultIfNull(TokenUtils.generateServerToken(serverTokenInfoDTO), "");
        params.put(MedusaConstants.SERVER_TOKEN, serverToken);
        // 是否 Ajax 要不同处理
        if (MedusaUtils.isAjaxRequest(request)) {
            // ajax，同时返回 callbackURL 客户端自己处理
            params.put("clientCallbackUrl", clientCallbackUrl);
            FrontendAppHelper.writeJsonResponse(response, new BaseResponseDTO<>(params));
        } else {
            try {
                WebUtils.issueRedirect(request, response, clientCallbackUrl, params, false, false);
            } catch (IOException e) {
                logger.error("跳转到客户端出错！ \n clientCallbackUrl: {} \n AuthUserInfo: {} \n ServerToken: {}",
                        clientCallbackUrl, authUserInfo, serverTokenInfoDTO);
                return false;
            }
        }
        return true;
    }

    public AuthenticationInfo getAuthInfo(AuthenticationToken token, String realmName) throws AuthenticationException {
        WithPasswordToken authToken = (WithPasswordToken) token;
        AdmUserDTO admUserDTO = new AdmUserDTO();
        admUserDTO.setLoginname(authToken.getUsername());
        admUserDTO.setPassword(authToken.getPassword());
        admUserDTO.setDynamickey(authToken.getDynamickey());
        AdmUserDTO realUser;
        try {
            realUser = admUserProvider.doAuthentication(admUserDTO, authToken.getAuthLevel());
        } catch (cn.xyz.io.admin.auth.api.exception.AuthenticationException e) {
            throw new AuthenticationException(e.getMessage());
        }
        return new SimpleAuthenticationInfo(new UserInfo(realUser), null, realmName);
    }

    public void saveTicketCache(String ticket, AdmUserDTO authUserInfo, Integer expiredSeconds) {
        this.jedisTemplate.execute(new JedisActionNoResult() {
            @Override
            public void action(Jedis jedis) {
                jedis.select(Integer.valueOf(ConfigUtils.getProperty(MedusaConstants.COMMON_REDIS_DATABASE)));
                jedis.setex(MedusaAuthConstants.SERVER_TICKET_PREFIX + ticket, expiredSeconds,
                        FrontendAppHelper.toJson(authUserInfo));
            }

        });
    }

    public AdmUserDTO getTicketCache(String ticket) {
        return this.jedisTemplate.execute(new JedisAction<AdmUserDTO>() {

            @Override
            public AdmUserDTO action(Jedis jedis) {
                jedis.select(Integer.valueOf(ConfigUtils.getProperty(MedusaConstants.COMMON_REDIS_DATABASE)));
                String userDTOJson = jedis.get(MedusaAuthConstants.SERVER_TICKET_PREFIX + ticket);
                if (StringUtils.isNotBlank(userDTOJson)) {
                    return FrontendAppHelper.fromJson(userDTOJson, AdmUserDTO.class);
                } else {
                    return null;
                }
            }

        });
    }

    public <T extends AuditDTO> T getSingleCache(String cacheKey, Long id) {
        switch (cacheKey) {
        case MedusaAuthConstants.CACHE_USER_KEY: {
            AdmUserDTO userDTO = AuthzCacheUtils.getCachedUser(id);
            // 不能修改原始的userDTO,必须重新拷贝一份
            AdmUserDTO resUserDTO = new AdmUserDTO();
            try {
                if (null != userDTO) {
                    BeanUtils.copyProperties(userDTO, resUserDTO);
                    // client用户缓存中不需要知道组织
                    resUserDTO.setOrganizeId(null);
                }
            } catch (Exception e) {
                this.logger.error("bean拷贝失败", e);
                resUserDTO = null;
            }
            return (T) resUserDTO;
        }
        case MedusaAuthConstants.CACHE_ROLE_KEY:
            return (T) AuthzCacheUtils.getCachedRoles().get(id);
        case MedusaAuthConstants.CACHE_PERMISSION_KEY: {
            Adm2PermissionDTO permDTO = AuthzCacheUtils.getCachedPermissions().get(id);
            Adm2PermissionDTO resPermDTO = new Adm2PermissionDTO();
            try {
                // client权限缓存中不需要知道模块
                if (null != permDTO) {
                    BeanUtils.copyProperties(permDTO, resPermDTO);
                    resPermDTO.setModuleId(null);
                }
            } catch (Exception e) {
                this.logger.error("bean拷贝失败", e);
                resPermDTO = null;
            }

            return (T) resPermDTO;
        }

        case MedusaAuthConstants.CACHE_MENU_KEY:
            return (T) AuthzCacheUtils.getCachedMenus().get(id);
        default:
            return null;
        }

    }

    public Set<Long> getWholeCacheKeys(String cacheKey) {
        switch (cacheKey) {
        case MedusaAuthConstants.CACHE_ROLE_KEY:
            return AuthzCacheUtils.getCachedRoles().keySet();
        case MedusaAuthConstants.CACHE_PERMISSION_KEY:
            return AuthzCacheUtils.getCachedPermissions().keySet();
        case MedusaAuthConstants.CACHE_MENU_KEY:
            return AuthzCacheUtils.getCachedMenus().keySet();
        default:
            return null;
        }
    }

    public void logout(LogoutMsg logoutMsg) {
        String appId = String.valueOf(logoutMsg.getAppId());
        String gsId = logoutMsg.getGsId();

        if (StringUtils.isNotBlank(appId) && !appId.equals(ConfigUtils.getProperty(MedusaConstants.COMMON_APP_ID))) {
            String sid = sessionRelationManager.getSessionIdByGsId(gsId);
            Session session = sessionManager.getSession(new DefaultSessionKey(sid));
            if (null == session) {
                logger.debug("session 为 null");
                return;
            }
            // (1)日志记录
            logLogoutAction(logoutMsg);
            // (2)解除sessionId,gsid,userId之间的关联关系
            sessionRelationManager.unbind(gsId);
            // (3) client logout
            session.stop();
            // (4) server转发logout消息
            MqUtils.sendSyncMsg(MQConst.TOPIC_SSO_LOGOUT, logoutMsg, "server转发client端登出");
        }
    }

    public Integer getAuthLevelByName(String loginname) {
        AdmUserDTO admUserDTO = new AdmUserDTO();
        admUserDTO.setLoginname(loginname);
        try {
            AdmUserDTO record = admUserProvider.getValidAdmRecord(admUserDTO);
            return record.getAuthLevel();
        } catch (cn.xyz.io.admin.auth.api.exception.AuthenticationException e) {
            logger.error(e.getMessage());
        }
        return null;
    }
}
