package cn.xyz.medusa.client.util;

import org.apache.shiro.SecurityUtils;
import org.apache.shiro.session.Session;
import org.apache.shiro.subject.PrincipalCollection;
import org.apache.shiro.subject.SimplePrincipalCollection;
import org.apache.shiro.subject.Subject;
import org.apache.shiro.subject.support.DefaultSubjectContext;

import cn.xyz.medusa.client.MedusaPrincipal;

/**
 * <pre>
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年8月8日 下午1:43:10
 * 
 */

public class AuthUtils {

    public static MedusaPrincipal getCurrentPrincipal() {
        Subject subject = SecurityUtils.getSubject();
        return null == subject || null == subject.getPrincipal() ? null : (MedusaPrincipal) subject.getPrincipal();
    }

    public static MedusaPrincipal getCurrentPrincipalFromSession(Session session) {
        PrincipalCollection pc = (SimplePrincipalCollection) session
                .getAttribute(DefaultSubjectContext.PRINCIPALS_SESSION_KEY);
        if (null != pc && !pc.isEmpty()) {
            return (MedusaPrincipal) pc.getPrimaryPrincipal();
        } else {
            return null;
        }

    }

}
