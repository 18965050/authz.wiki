package cn.xyz.io.admin.auth.basic.repository;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import cn.xyz.chaos.orm.mybatis.easylist.paginator.domain.PageBounds;
import cn.xyz.chaos.orm.mybatis.easylist.paginator.domain.PageList;
import cn.xyz.io.admin.auth.api.base.dto.PageListDTO;
import cn.xyz.io.admin.auth.api.dto.Adm2ModuleDTO;
import cn.xyz.io.admin.auth.basic.entity.Adm2Module;
import cn.xyz.io.admin.auth.basic.entity.Adm2ModuleCriteria;
import cn.xyz.io.admin.auth.basic.repository.dao.Adm2ModuleDAO;
import cn.xyz.io.admin.auth.basic.utils.CommonUtils;

/**
 * <pre>
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年8月21日 上午11:29:37
 * 
 */
@Repository
public class Adm2ModuleRepository {

    @Autowired
    private Adm2ModuleDAO moduleDAO;

    public PageListDTO<Adm2ModuleDTO> pageListBySelective(PageBounds pageBounds) {
        PageListDTO<Adm2ModuleDTO> records = new PageListDTO<>();
        List<Adm2Module> adm2ModuleList = moduleDAO.selectByCriteriaWithRowbounds(new Adm2ModuleCriteria(), pageBounds);
        if (pageBounds.isContainsTotalCount()) {
            CommonUtils.pageList2PageListDTO((PageList<Adm2Module>) adm2ModuleList, records, Adm2ModuleDTO.class);
        } else {
            records.setDataList(CommonUtils.beanListConvert(adm2ModuleList, Adm2ModuleDTO.class));
        }
        return records;
    }

}
