package cn.xyz.io.admin.auth.basic.repository;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import cn.xyz.chaos.orm.mybatis.easylist.paginator.domain.PageBounds;
import cn.xyz.chaos.orm.mybatis.easylist.paginator.domain.PageList;
import cn.xyz.io.admin.auth.api.base.dto.PageListDTO;
import cn.xyz.io.admin.auth.api.dto.AdmOrganizeDTO;
import cn.xyz.io.admin.auth.api.dto.AdmUserDTO;
import cn.xyz.io.admin.auth.basic.entity.AdmOrganize;
import cn.xyz.io.admin.auth.basic.entity.AdmOrganizeCriteria;
import cn.xyz.io.admin.auth.basic.entity.AdmUser;
import cn.xyz.io.admin.auth.basic.repository.dao.AdmOrganizeDAO;
import cn.xyz.io.admin.auth.basic.repository.dao.AdmOrganizeXAdmUserDAO;
import cn.xyz.io.admin.auth.basic.utils.CommonUtils;

/**
 * <pre>
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年8月9日 上午11:49:16
 *
 */
@Repository
public class AdmOrganizeRepository {

    @Autowired
    private AdmOrganizeDAO organizeDAO;

    @Autowired
    private AdmOrganizeXAdmUserDAO organUserDAO;

    public PageListDTO<AdmOrganizeDTO> pageListBySelective(PageBounds pageBounds) {
        PageListDTO<AdmOrganizeDTO> records = new PageListDTO<>();
        List<AdmOrganize> admOrganList = organizeDAO.selectByCriteriaWithRowbounds(new AdmOrganizeCriteria(),
                pageBounds);
        if (pageBounds.isContainsTotalCount()) {
            CommonUtils.pageList2PageListDTO((PageList<AdmOrganize>) admOrganList, records, AdmOrganizeDTO.class);
        } else {
            records.setDataList(CommonUtils.beanListConvert(admOrganList, AdmOrganizeDTO.class));
        }
        return records;
    }

    public AdmOrganizeDTO selectByPrimaryKey(Long organizeId) {
        AdmOrganize admOrganize = organizeDAO.selectByPrimaryKey(organizeId);
        if (null == admOrganize) {
            return null;
        }
        return CommonUtils.beanConvert(admOrganize, AdmOrganizeDTO.class);
    }

    public Set<AdmUserDTO> queryUserDTOsByOrganId(Long organId) {
        Set<AdmUserDTO> userDTOs = new HashSet<>();
        List<AdmUser> admUsers = this.organUserDAO.queryUserDTOsByOrganId(organId);
        if (CollectionUtils.isNotEmpty(admUsers)) {
            admUsers.forEach((admUser) -> {
                userDTOs.add(CommonUtils.beanConvert(admUser, AdmUserDTO.class));
            });
        }
        return userDTOs;
    }

}
