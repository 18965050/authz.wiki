package cn.xyz.medusa.mq;

import cn.xyz.chaos.common.utils.SpringContextUtils;
import cn.xyz.chaos.mq.fmq.wrapper.AbstractMessageHandler;
import cn.xyz.chaos.mvc.shiro.session.RedisCacheSessionDAO;
import cn.xyz.medusa.constants.MedusaConstants;
import cn.xyz.medusa.mgr.SessionRelationManager;
import org.apache.shiro.session.Session;
import org.apache.shiro.session.mgt.DefaultSessionKey;
import org.apache.shiro.session.mgt.SessionManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

/**
 * <pre>
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年7月17日 下午4:54:42
 */

public class KeepAliveMsgHandler extends AbstractMessageHandler<Map<String, String>> {

    private SessionRelationManager sessionRelationManager;

    private RedisCacheSessionDAO sessionDAO;

    private Logger log = LoggerFactory.getLogger(getClass());

    public void setSessionRelationManager(SessionRelationManager sessionRelationManager) {
        this.sessionRelationManager = sessionRelationManager;
    }

    public void setSessionDAO(RedisCacheSessionDAO sessionDAO) {
        this.sessionDAO = sessionDAO;
    }

    @Override
    public void doHandleMessage(Map<String, String> map) {
        SessionManager sm = SpringContextUtils.getBean("sessionManager");
        String sid = sessionRelationManager.getSessionIdByGsId(map.get(MedusaConstants.SERVER_GSID));
        try {
            Session s = sm.getSession(new DefaultSessionKey(sid));
            if (null != s) {
                s.touch();
                /**
                 *  注意, 不能调用sessionDAO.update()方法, 因为此时session为DelegatingSession对象,
                 *  调用update()方法会将此DelegatingSession对象放入cache中, 导致下次执行上面的
                 *  sm.getSession()方法抛出异常
                 */
                this.sessionDAO.clearAndSyncCache();
            }
        } catch (Exception e) {
            log.error("会话续命失败(sid:" + sid + ")", e);
        }

    }

}
