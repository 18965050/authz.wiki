package cn.xyz.io.admin.auth.basic.repository;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import cn.xyz.chaos.orm.mybatis.easylist.paginator.domain.PageBounds;
import cn.xyz.chaos.orm.mybatis.easylist.paginator.domain.PageList;
import cn.xyz.io.admin.auth.api.base.dto.PageListDTO;
import cn.xyz.io.admin.auth.api.dto.Adm2MenuDTO;
import cn.xyz.io.admin.auth.basic.entity.Adm2Menu;
import cn.xyz.io.admin.auth.basic.entity.Adm2MenuCriteria;
import cn.xyz.io.admin.auth.basic.repository.dao.Adm2MenuDAO;
import cn.xyz.io.admin.auth.basic.utils.CommonUtils;

/**
 * <pre>
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年8月9日 上午11:50:01
 * 
 */
@Repository
public class Adm2MenuRepository {

    @Autowired
    private Adm2MenuDAO menuDAO;

    public PageListDTO<Adm2MenuDTO> pageListBySelective(PageBounds pageBounds) {
        PageListDTO<Adm2MenuDTO> records = new PageListDTO<>();
        List<Adm2Menu> adm2MenuList = menuDAO.selectByCriteriaWithRowbounds(new Adm2MenuCriteria(), pageBounds);
        if (pageBounds.isContainsTotalCount()) {
            CommonUtils.pageList2PageListDTO((PageList<Adm2Menu>) adm2MenuList, records, Adm2MenuDTO.class);
        } else {
            records.setDataList(CommonUtils.beanListConvert(adm2MenuList, Adm2MenuDTO.class));
        }
        return records;
    }

}
