package cn.xyz.medusa.cache;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.handler.HandlerInterceptorAdapter;

import cn.xyz.medusa.authc.entity.SyncCacheMsg;
import cn.xyz.medusa.cache.SyncCache.SyncEntity;
import cn.xyz.medusa.constants.MQConst;
import cn.xyz.medusa.utils.MqUtils;

/**
 * <pre>
 * 同步缓存拦截器
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年8月29日 上午10:05:47
 * 
 */

public class SyncCacheHandlerInterceptor extends HandlerInterceptorAdapter {

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler,
            ModelAndView modelAndView) throws Exception {
        if (handler instanceof HandlerMethod) {
            HandlerMethod handlerMethod = (HandlerMethod) handler;
            SyncCache syncCacheAnnotation = handlerMethod.getMethodAnnotation(SyncCache.class);
            if (null != syncCacheAnnotation) {
                SyncEntity[] syncEntities = syncCacheAnnotation.value();
                if (null != syncEntities && syncEntities.length > 0) {
                    SyncCacheMsg msg = new SyncCacheMsg();
                    msg.setTotalSync(false);
                    for (SyncEntity syncEntity : syncEntities) {
                        switch (syncEntity) {
                        case ORGAN:
                            msg.setSyncOrgan(true);
                            break;
                        case USER:
                            msg.setSyncUser(true);
                            break;
                        case ROLE:
                            msg.setSyncRole(true);
                            break;
                        // case MODULE:
                        // msg.setSyncModule(true);
                        // break;
                        // case PERMISSION:
                        // msg.setSyncPerm(true);
                        // break;
                        // case MENU:
                        // msg.setSyncMenu(true);
                        // break;
                        case USERROLE:
                            msg.setSyncUserRole(true);
                            break;
                        case ROLEPERM:
                            msg.setSyncRolePerm(true);
                            break;
                        default:
                            // ignore
                        }
                        MqUtils.sendSyncMsg(MQConst.TOPIC_SSO_CACHESYNC, msg, "操作缓存增量同步");
                    }
                }
            }
        }
    }

}
