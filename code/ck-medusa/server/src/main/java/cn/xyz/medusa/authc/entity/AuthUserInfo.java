package cn.xyz.medusa.authc.entity;

import java.io.Serializable;
import java.util.Optional;

import javax.servlet.ServletRequest;
import javax.servlet.http.HttpSession;

import org.apache.shiro.web.util.SavedRequest;

import cn.xyz.medusa.dto.ClientTokenInfoDTO;
import cn.xyz.medusa.utils.MedusaUtils;

/**
 * 认证相关的用户信息，只用来存放认证过程中的相关信息 <br/>
 * 通常与会话绑定，保存用户认证过程跳转间状态。在认证完成，执行跳转后，该信息即被销毁
 */
public class AuthUserInfo implements Serializable {

    private static final long serialVersionUID = -7592723576237400630L;

    public static final String DEFAULT_AUTH_INFO_KEY = AuthUserInfo.class.getSimpleName() + ".AUTH_INFO_KEY";

    private UserInfo userInfo;
    private ClientTokenInfoDTO clientToken;
    private SavedRequest savedRequest;
    // private AuthenticationToken authToken;
    private String gsId;

    // 是否为非认证自动登录
    private boolean isAutoLogin;

    public boolean isFromSsoClient() {
        return clientToken != null;
    }

    public UserInfo getUserInfo() {
        return userInfo;
    }

    public void setUserInfo(UserInfo userInfo) {
        this.userInfo = userInfo;
    }

    public SavedRequest getSavedRequest() {
        return savedRequest;
    }

    public void setSavedRequest(SavedRequest savedRequest) {
        this.savedRequest = savedRequest;
    }

    public ClientTokenInfoDTO getClientToken() {
        return clientToken;
    }

    public void setClientToken(ClientTokenInfoDTO clientToken) {
        this.clientToken = clientToken;
    }

    // public AuthenticationToken getAuthToken() {
    // return authToken;
    // }

    public String getGsId() {
        return gsId;
    }

    public void setGsId(String gsId) {
        this.gsId = gsId;
    }

    // public void setAuthToken(AuthenticationToken authToken) {
    // this.authToken = authToken;
    // }

    public void saveAuthUserInfo(ServletRequest request) {
        this.saveAuthUserInfo(request, false);
    }

    /**
     * 在 Request 或 Request 关联的 Session 中保存 AuthUserInfo
     * @param request request
     * @param requestOnly 是否只设置到 Request 中
     */
    public void saveAuthUserInfo(ServletRequest request, boolean requestOnly) {
        String gsId = MedusaUtils.getGsId(request);
        this.setGsId(gsId);

        request.setAttribute(getAuthUserInfoSessionKey(), this);
        HttpSession session = MedusaUtils.getSession(request);
        if (null != session) {
            session.setAttribute(getAuthUserInfoSessionKey(), this);
        }
        // if (MedusaUtils.isLogined() || requestOnly) {
        // request.setAttribute(getAuthUserInfoSessionKey(), this);
        // } else {
        // HttpSession session = MedusaUtils.getSession(request);
        // if (null != session) {
        // session.setAttribute(getAuthUserInfoSessionKey(), this);
        // }
        // }
    }

    /**
     * 在 Session 中已存在 AuthUserInfo 的情况下同步数据。否则不处理
     * @param request req
     */
    public void syncSessionInfoIfNeed(ServletRequest request) {
        HttpSession session = MedusaUtils.getSession(request);
        if (session != null) {
            String sessionKey = getAuthUserInfoSessionKey();

            Object attribute = session.getAttribute(sessionKey);
            if (attribute != null) {
                // session 中存在才设置。否则不设置。
                session.setAttribute(sessionKey, this);
            }
        }
    }

    public static Optional<AuthUserInfo> getAuthUserInfo(ServletRequest request) {
        AuthUserInfo userInfo = (AuthUserInfo) request.getAttribute(getAuthUserInfoSessionKey());
        if (null != userInfo) {
            return Optional.of(userInfo);
        }
        HttpSession session = MedusaUtils.getSession(request);
        if (null == session) {
            return Optional.empty();
        }
        return Optional.ofNullable((AuthUserInfo) session.getAttribute(getAuthUserInfoSessionKey()));
    }

    public static void clearAuthUserInfoFromSession(ServletRequest request) {
        HttpSession session = MedusaUtils.getSession(request);
        if (null != session) {
            session.removeAttribute(getAuthUserInfoSessionKey());
        }
    }

    private static String getAuthUserInfoSessionKey() {
        return DEFAULT_AUTH_INFO_KEY;
    }

    // @Override
    // public String toString() {
    // return "AuthUserInfo{" + "userInfo=" + userInfo + ", clientToken=" + clientToken + ", savedRequest="
    // + savedRequest + ", authToken=" + authToken + '}';
    // }

    public boolean isAutoLogin() {
        return isAutoLogin;
    }

    public void setAutoLogin(boolean isAutoLogin) {
        this.isAutoLogin = isAutoLogin;
    }

    @Override
    public String toString() {
        return "AuthUserInfo{" + "userInfo=" + userInfo + ", clientToken=" + clientToken + ", savedRequest="
                + savedRequest + ", isAutoLogin=" + isAutoLogin + '}';
    }

}
