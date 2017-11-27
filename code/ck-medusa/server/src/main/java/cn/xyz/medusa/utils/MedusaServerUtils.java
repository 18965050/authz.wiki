package cn.xyz.medusa.utils;

import java.lang.reflect.Field;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.ReflectionUtils;

import cn.xyz.io.admin.auth.api.base.dto.PageListDTO;
import cn.xyz.io.admin.auth.api.base.dto.PageQueryDTO;

/**
 * <pre>
 * Server中使用的工具类
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年8月31日 下午3:49:50
 * 
 */
@SuppressWarnings("unchecked")
public class MedusaServerUtils {

    private static final Logger log = LoggerFactory.getLogger(MedusaServerUtils.class);

    private enum SortType {
        ASC,
        DESC;
    }

    /**
     * 根据分页组件中的排序字段组装获取Comparator
     * @param queryDTO
     * @param clz
     * @return
     */
    public static <T> Comparator<T> getSortComparator(PageQueryDTO queryDTO, Class<T> clz) {
        Comparator<T> comparator = null;

        if (CollectionUtils.isNotEmpty(queryDTO.getSortFieldList())) {
            Map<String, String> sortMap = new LinkedHashMap<>();
            for (int i = 0; i < queryDTO.getSortFieldList().size(); i++) {
                sortMap.put(queryDTO.getSortFieldList().get(i), queryDTO.getSortTypeList().get(i));
            }
            for (Map.Entry<String, String> entry : sortMap.entrySet()) {
                String sortField = entry.getKey();
                String sortType = entry.getValue();
                Field field = ReflectionUtils.findField(clz, sortField);
                if (null != field) {
                    if (null == comparator) {
                        if (SortType.ASC.name().equals(sortType)) {
                            comparator = Comparator.comparing((dto) -> {
                                try {
                                    field.setAccessible(true);
                                    return (Comparable) field.get(dto);
                                } catch (Exception e) {
                                    log.error(
                                            "从对象(" + dto.getClass().getName() + ")中获取字段(" + field.getName() + ")值发生错误",
                                            e);
                                    return null;
                                }
                            });
                        } else {
                            comparator = Comparator.comparing((dto) -> {
                                try {
                                    field.setAccessible(true);
                                    return (Comparable) field.get(dto);
                                } catch (Exception e) {
                                    log.error(
                                            "从对象(" + dto.getClass().getName() + ")中获取字段(" + field.getName() + ")值发生错误",
                                            e);
                                    return null;
                                }
                            }).reversed();
                        }
                    } else {
                        if (SortType.ASC.name().equals(sortType)) {
                            comparator = comparator.thenComparing((dto) -> {
                                try {
                                    field.setAccessible(true);
                                    return (Comparable) field.get(dto);
                                } catch (Exception e) {
                                    log.error(
                                            "从对象(" + dto.getClass().getName() + ")中获取字段(" + field.getName() + ")值发生错误",
                                            e);
                                    return null;
                                }
                            });
                        } else {
                            comparator = comparator.thenComparing((dto) -> {
                                try {
                                    field.setAccessible(true);
                                    return (Comparable) field.get(dto);
                                } catch (Exception e) {
                                    log.error(
                                            "从对象(" + dto.getClass().getName() + ")中获取字段(" + field.getName() + ")值发生错误",
                                            e);
                                    return null;
                                }
                            }).reversed();
                        }
                    }
                } else {
                    log.warn("未在类(" + clz.getName() + ")中找到排序字段:" + sortField + ",请检查排序字段是否正确!!!");
                }
            }
        }

        return comparator;
    }

    public static <T> PageListDTO<T> getPageListDTOAfterFilter(PageQueryDTO queryDTO, List<T> dtoList, Class<T> clz) {
        PageListDTO<T> pageListDTO = new PageListDTO<>();
        pageListDTO.setCurrentPage(queryDTO.getPageIndex());
        if (CollectionUtils.isNotEmpty(dtoList)) {
            int totalCount = dtoList.size();
            int totalPage = (dtoList.size() % queryDTO.getLimit() == 0) ? dtoList.size() / queryDTO.getLimit()
                    : dtoList.size() / queryDTO.getLimit() + 1;
            pageListDTO.setTotalCount(totalCount);
            pageListDTO.setTotalPage(totalPage);

            // 排序
            Comparator<T> comparator = getSortComparator(queryDTO, clz);
            if (null != comparator) {
                dtoList = dtoList.stream().sorted(comparator).collect(Collectors.toList());
            }

            // 分页
            dtoList = dtoList.stream().skip((queryDTO.getPageIndex() - 1) * queryDTO.getLimit())
                    .limit(queryDTO.getLimit()).collect(Collectors.toList());
            pageListDTO.setDataList(dtoList);
        }
        return pageListDTO;
    }

}
