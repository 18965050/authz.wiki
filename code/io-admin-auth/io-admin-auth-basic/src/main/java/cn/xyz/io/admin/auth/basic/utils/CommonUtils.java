package cn.xyz.io.admin.auth.basic.utils;

import cn.xyz.chaos.common.utils.SpringContextUtils;
import cn.xyz.chaos.orm.mybatis.easylist.paginator.domain.PageBounds;
import cn.xyz.chaos.orm.mybatis.easylist.paginator.domain.PageList;
import cn.xyz.chaos.orm.mybatis.easylist.paginator.domain.Paginator;
import cn.xyz.io.admin.auth.api.base.dto.PageListDTO;
import cn.xyz.io.admin.auth.basic.orika.OrikaConfigurableMapper;
import org.apache.commons.collections.CollectionUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * @author zhangpeng0913
 * @date 2017/5/19.
 */
public class CommonUtils {
	/**
	 * bean转换
	 * @param source
	 * @param destClass
	 * @return
	 */
	public static <T, K> K beanConvert(T source, Class<K> destClass) {
		OrikaConfigurableMapper mapperFacade = SpringContextUtils.getBean(OrikaConfigurableMapper.class);
		return mapperFacade.map(source, destClass);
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

    public static void pageList2PageListDTO(PageList pageList, PageListDTO pageListDTO,
                                            Class dtoClass /* 无奈之举, 无法从PageListDTO中获取泛型的真实类型 */) {
        if (CollectionUtils.isNotEmpty(pageList)) {
            Paginator paginator = pageList.getPaginator();
            if (null != paginator) {
                pageListDTO.setCurrentPage(paginator.getPage());
                pageListDTO.setTotalPage(paginator.getTotalPages());
                pageListDTO.setTotalCount(paginator.getTotalCount());
            } else { // 当PageBounds实例化时不采用分页的方式时, PageList走的是默认构造函数实例化的, 此时paginator为null
                pageListDTO.setCurrentPage(PageBounds.NO_PAGE);
                pageListDTO.setTotalPage(PageBounds.NO_PAGE);
                pageListDTO.setTotalCount(pageList.size());
            }

        } else {
            pageListDTO.setCurrentPage(0);
            pageListDTO.setTotalPage(0);
            pageListDTO.setTotalCount(0);
        }

        if (CollectionUtils.isNotEmpty(pageList) && (!pageList.get(0).getClass().equals(dtoClass))) {
            pageListDTO.setDataList(CommonUtils.beanListConvert(pageList, dtoClass));
        } else {
            pageListDTO.setDataList(pageList);
        }

    }
}
