package cn.xyz.io.admin.auth.basic.repository;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import cn.xyz.chaos.orm.mybatis.easylist.paginator.domain.PageBounds;
import cn.xyz.chaos.orm.mybatis.easylist.paginator.domain.PageList;
import cn.xyz.io.admin.auth.api.base.dto.PageListDTO;
import cn.xyz.io.admin.auth.api.dto.Adm2PermissionDTO;
import cn.xyz.io.admin.auth.basic.entity.Adm2Permission;
import cn.xyz.io.admin.auth.basic.entity.Adm2PermissionCriteria;
import cn.xyz.io.admin.auth.basic.repository.dao.Adm2PermissionDAO;
import cn.xyz.io.admin.auth.basic.utils.CommonUtils;

/**
 * <pre>
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年8月9日 上午11:49:36
 * 
 */
@Repository
public class Adm2PermissionRepository {

    @Autowired
    private Adm2PermissionDAO permissionDAO;

    public PageListDTO<Adm2PermissionDTO> pageListBySelective(PageBounds pageBounds) {
        PageListDTO<Adm2PermissionDTO> records = new PageListDTO<>();
        List<Adm2Permission> adm2PermissionList = permissionDAO
                .selectByCriteriaWithRowbounds(new Adm2PermissionCriteria(), pageBounds);
        if (pageBounds.isContainsTotalCount()) {
            CommonUtils.pageList2PageListDTO((PageList<Adm2Permission>) adm2PermissionList, records,
                    Adm2PermissionDTO.class);
        } else {
            records.setDataList(CommonUtils.beanListConvert(adm2PermissionList, Adm2PermissionDTO.class));
        }
        return records;
    }

}
