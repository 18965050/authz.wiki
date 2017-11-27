package cn.xyz.medusa.examplea.web;

import javax.servlet.ServletContextEvent;

import org.springframework.web.context.ContextLoaderListener;

import cn.xyz.chaos.common.utils.SpringContextUtils;
import cn.xyz.medusa.cache.AbstractMedusaCacheLoader;

/**
 * <pre>
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年8月25日 下午2:41:37
 * 
 */

public class ExampleContextLoaderListener extends ContextLoaderListener {

    @Override
    public void contextInitialized(ServletContextEvent event) {
        super.contextInitialized(event);

        AbstractMedusaCacheLoader medusaCacheLoader = SpringContextUtils.getBean(AbstractMedusaCacheLoader.class);
        medusaCacheLoader.loadWholeCache();
    }

}
