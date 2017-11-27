package cn.xyz.medusa.shiro;

import java.io.Serializable;

import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;

import org.apache.shiro.web.servlet.ShiroHttpServletRequest;
import org.apache.shiro.web.util.WebUtils;

import cn.xyz.chaos.mvc.shiro.session.mgt.XyzWebSessionManager;

/**
 * 重写 getSessionId 方法，只从 Cookie 中取 cookie，防止 cookie 固定攻击
 */
public class XyzNoUrlSessionWebSessionManager extends XyzWebSessionManager {

    @Override
    public boolean isSessionIdCookieEnabled() {
        return true;
    }

    @Override
    public boolean isSessionIdUrlRewritingEnabled() {
        return false;
    }

    /**
     * 参考
     * {@link org.apache.shiro.web.session.mgt.DefaultWebSessionManager#getReferencedSessionId(ServletRequest, ServletResponse)}<br
     * />
     * 将其中的 从 cookie 之外取 SessionId 的功能去掉。防止 Session 固定攻击。
     *
     * @param request
     * @param response
     * @return
     */
    @Override
    protected Serializable getSessionId(ServletRequest request, ServletResponse response) {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        String id = getSessionIdCookie().readValue(httpRequest, WebUtils.toHttp(response));
        if (id != null) {
            request.setAttribute(ShiroHttpServletRequest.REFERENCED_SESSION_ID_SOURCE,
                    ShiroHttpServletRequest.COOKIE_SESSION_ID_SOURCE);
        }
        if (id != null) {
            request.setAttribute(ShiroHttpServletRequest.REFERENCED_SESSION_ID, id);
            // automatically mark it valid here. If it is invalid, the
            // onUnknownSession method below will be invoked and we'll remove the attribute at that time.
            request.setAttribute(ShiroHttpServletRequest.REFERENCED_SESSION_ID_IS_VALID, Boolean.TRUE);
        }
        // always set rewrite flag - SHIRO-361
        request.setAttribute(ShiroHttpServletRequest.SESSION_ID_URL_REWRITING_ENABLED,
                isSessionIdUrlRewritingEnabled());
        return id;
    }

    @Override
    public void setSessionIdCookieEnabled(boolean sessionIdCookieEnabled) {
        if (!sessionIdCookieEnabled) {
            throw new UnsupportedOperationException(
                    this.getClass().getName() + " 只支持从 Cookie 中取 SessionId， 不可以设置[sessionIdCookieEnabled]为 False");
        }
    }

    @Override
    public void setSessionIdUrlRewritingEnabled(boolean sessionIdUrlRewritingEnabled) {
        if (sessionIdUrlRewritingEnabled) {
            throw new UnsupportedOperationException(
                    this.getClass().getName() + " 只支持从 Cookie 中取 SessionId， 不可以设置[sessionIdUrlRewritingEnabled]为 true");
        }
    }
}
