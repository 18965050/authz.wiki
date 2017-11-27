package cn.xyz.medusa.cache;

import static java.lang.annotation.ElementType.METHOD;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

@Documented
@Retention(RUNTIME)
@Target(METHOD)
/**
 * <pre>
 * 缓存同步注解
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年8月28日 下午4:46:53
 * 
 */

public @interface SyncCache {

    enum SyncEntity {
        ORGAN,
        USER,
        ROLE,
        // MODULE, /*暂时不存在界面修改*/
        // PERMISSION,/*暂时不存在界面修改*/
        USERROLE,
        ROLEPERM,
        // MENU/*暂时不存在界面修改*/
    };

    SyncEntity[] value();

}
