package cn.xyz.medusa.utils;

import javax.servlet.ServletRequest;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.apache.shiro.SecurityUtils;
import org.apache.shiro.session.Session;
import org.apache.shiro.subject.Subject;
import org.apache.shiro.web.util.WebUtils;

import cn.xyz.chaos.common.utils.SpringContextUtils;
import cn.xyz.medusa.mgr.SessionRelationManager;

/**
 * <pre>
 * Shiro中的一些工具类
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年6月1日 上午9:47:05
 * 
 */

public class MedusaUtils {

    public static final String AJAX_HEADER_NAME = "X-Requested-With";
    public static final String AJAX_HEADER_VALUE = "XMLHttpRequest";

    public static Session getSession(Boolean create) {
        Subject subject = SecurityUtils.getSubject();
        return subject.getSession(create);
    }

    public static boolean isAjaxRequest(ServletRequest request) {
        if (request instanceof HttpServletRequest) {
            String header = ((HttpServletRequest) request).getHeader(AJAX_HEADER_NAME);
            return AJAX_HEADER_VALUE.equalsIgnoreCase(header);
        }
        return false;
    }

    public static void logout() {
        SecurityUtils.getSubject().logout();
    }

    public static HttpSession getSession(ServletRequest request) {
        return WebUtils.toHttp(request).getSession();
    }

    public static String getSessionId(ServletRequest request) {
        HttpServletRequest httpServletRequest = (HttpServletRequest) request;
        if (null != httpServletRequest.getSession()) {
            return httpServletRequest.getSession().getId();
        }
        return null;
    }

    /**
     * 取请求相关的 Gsid
     *
     * @param request
     * @return
     */
    public static String getGsId(ServletRequest request) {
        HttpSession session = getSession(request);
        if (null == session) {
            return null;
        }

        // 尝试根据 sessionId 去缓存中查找关联关系
        SessionRelationManager sessionRelationManager = SpringContextUtils.getBean(SessionRelationManager.class);
        String gsId = sessionRelationManager.getGsIdBySessionId(session.getId());
        if (StringUtils.isBlank(gsId)) {
            // json 为空：缓存中没有gsId, sessionId 的关联关系，新建一个关联关系
            gsId = TokenUtils.generateGsId();
            sessionRelationManager.bind(gsId, session.getId());
        }
        return gsId;
    }

    /**
     * 判断当前用户是否已登录
     *
     * @return boolean
     */
    public static boolean isLogined() {
        Subject subject = SecurityUtils.getSubject();
        return null != subject && subject.isAuthenticated();
    }

}
