package cn.xyz.medusa.utils;

import java.util.Collection;
import java.util.Map;

/**
 * <pre>
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年5月22日 下午2:49:41
 * 
 */

public class CollectionUtils {

    public static boolean isEmpty(Collection<?> coll) {
        return (coll == null || coll.isEmpty());
    }

    public static boolean isNotEmpty(Collection<?> coll) {
        return !CollectionUtils.isEmpty(coll);
    }

    public static boolean isMapEmpty(Map<?, ?> map) {
        return (map == null || map.isEmpty());
    }

    public static boolean isNotMapEmpty(Map<?, ?> map) {
        return !CollectionUtils.isMapEmpty(map);
    }

}
