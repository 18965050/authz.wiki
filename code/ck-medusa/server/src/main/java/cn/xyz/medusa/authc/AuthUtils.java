package cn.xyz.medusa.authc;

import javax.naming.AuthenticationException;

import org.apache.shiro.SecurityUtils;
import org.apache.shiro.ShiroException;
import org.apache.shiro.session.Session;
import org.apache.shiro.subject.PrincipalCollection;
import org.apache.shiro.subject.Subject;

import cn.xyz.medusa.authc.entity.UserInfo;
import cn.xyz.medusa.authc.entity.WithPasswordToken;
import org.apache.shiro.subject.support.DefaultSubjectContext;

import java.util.Optional;

/**
 * 认证相关工具类
 */
public class AuthUtils {

    /**
     * 登陆
     *
     * @param token token
     * @throws AuthenticationException 认证失败
     */
    public static void login(WithPasswordToken token) throws AuthenticationException {
        SecurityUtils.getSubject().login(token);
    }

    /**
     * 获取当前用户
     *
     * @return
     */
    public static UserInfo getCurrentUser() throws ShiroException {
        Subject subject = SecurityUtils.getSubject();
        return null == subject || null == subject.getPrincipal() ? null : (UserInfo) subject.getPrincipal();
    }

    /**
     * 从 Session 中取用户信息
     * @param session
     * @return
     */
    public static Optional<UserInfo> getUserInfoFromSession(Session session) {
        PrincipalCollection principals = (PrincipalCollection) session
                .getAttribute(DefaultSubjectContext.PRINCIPALS_SESSION_KEY);
        if (null != principals && !principals.isEmpty()) {
            return Optional.of((UserInfo) principals.getPrimaryPrincipal());
        }
        return Optional.empty();
    }

}
