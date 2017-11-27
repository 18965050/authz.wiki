package cn.xyz.medusa.orika;

import java.util.ArrayList;
import java.util.List;

import ma.glasnost.orika.MapperFacade;

import org.apache.commons.collections.CollectionUtils;

import cn.xyz.chaos.common.utils.SpringContextUtils;

public final class MappingUtils {

    private static MapperFacade mapperFacade;

    private MappingUtils() {
    }

    /**
     * bean 集合转换
     * @param sourceList
     * @param destClass
     * @return
     */
    public static <T, K> List<K> beanListConvert(List<T> sourceList, Class<K> destClass) {
        List<K> destList = new ArrayList<K>();
        if (CollectionUtils.isNotEmpty(sourceList)) {
            for (T source : sourceList) {
                destList.add(beanConvert(source, destClass));
            }
        }
        return destList;
    }

    /**
     * bean转换
     * @param source
     * @param destClass
     * @return
     */
    public static <T, K> K beanConvert(T source, Class<K> destClass) {
        return getMapperFacade().map(source, destClass);
    }

    public static MapperFacade getMapperFacade() {
        if (null == mapperFacade) {
            synchronized (MappingUtils.class) {
                if (null == mapperFacade) {
                    mapperFacade = SpringContextUtils.getBean(MapperFacade.class);
                }
            }
        }
        return mapperFacade;
    }

}
