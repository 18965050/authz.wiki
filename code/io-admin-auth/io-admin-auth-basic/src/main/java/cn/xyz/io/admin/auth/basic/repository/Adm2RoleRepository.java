package cn.xyz.io.admin.auth.basic.repository;

import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import cn.xyz.chaos.orm.mybatis.easylist.paginator.domain.PageBounds;
import cn.xyz.chaos.orm.mybatis.easylist.paginator.domain.PageList;
import cn.xyz.io.admin.auth.api.base.dto.PageListDTO;
import cn.xyz.io.admin.auth.api.constant.AuthConstants;
import cn.xyz.io.admin.auth.api.dto.Adm2RoleDTO;
import cn.xyz.io.admin.auth.api.dto.SimpleAdm2RolePermRelateDTO;
import cn.xyz.io.admin.auth.basic.entity.Adm2Role;
import cn.xyz.io.admin.auth.basic.entity.Adm2RoleCriteria;
import cn.xyz.io.admin.auth.basic.entity.Adm2RolePermsRelate;
import cn.xyz.io.admin.auth.basic.entity.Adm2RolePermsRelateCriteria;
import cn.xyz.io.admin.auth.basic.repository.dao.Adm2RoleDAO;
import cn.xyz.io.admin.auth.basic.repository.dao.Adm2RolePermsRelateDAO;
import cn.xyz.io.admin.auth.basic.utils.CommonUtils;

/**
 * <pre>
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年8月9日 上午11:48:46
 * 
 */
@Repository
public class Adm2RoleRepository {

    @Autowired
    private Adm2RoleDAO roleDAO;

    @Autowired
    private Adm2RolePermsRelateDAO rolePermRelateDAO;

    public PageListDTO<Adm2RoleDTO> pageListBySelective(PageBounds pageBounds) {
        PageListDTO<Adm2RoleDTO> records = new PageListDTO<>();
        List<Adm2Role> adm2RoleList = roleDAO.selectByCriteriaWithRowbounds(new Adm2RoleCriteria(), pageBounds);
        if (pageBounds.isContainsTotalCount()) {
            CommonUtils.pageList2PageListDTO((PageList<Adm2Role>) adm2RoleList, records, Adm2RoleDTO.class);
        } else {
            records.setDataList(CommonUtils.beanListConvert(adm2RoleList, Adm2RoleDTO.class));
        }
        return records;
    }

    public List<SimpleAdm2RolePermRelateDTO> queryRolePermRelationBySelective(PageBounds pageBounds) {
        return this.rolePermRelateDAO.queryRolePermRelationBySelective(pageBounds);
    }

    public Set<Long> queryRoleIdBySelective(PageBounds pageBounds) {
        Set<Long> roleIds = new HashSet<>();
        List<Adm2RolePermsRelate> rolePermRelates = this.rolePermRelateDAO
                .selectByCriteriaWithRowbounds(new Adm2RolePermsRelateCriteria(), pageBounds);
        if (CollectionUtils.isNotEmpty(rolePermRelates)) {
            rolePermRelates.forEach(rolePermRelate -> {
                roleIds.add(rolePermRelate.getRoleId());
            });

        }
        return roleIds;
    }

    public Long saveRole(Adm2RoleDTO roleDTO) {
        // (1) 保存产品基本信息
        Adm2Role role = CommonUtils.beanConvert(roleDTO, Adm2Role.class);
        if (null != role.getRoleId()) {
            this.roleDAO.updateByPrimaryKeySelective(role);
        } else {
            this.roleDAO.insertSelective(role);
        }

        return role.getRoleId();
    }

    public Adm2RoleDTO selectByPK(Long roleId) {
        return CommonUtils.beanConvert(this.roleDAO.selectByPrimaryKey(roleId), Adm2RoleDTO.class);
    }

    public void deleteRolePermRelateByPK(Long relateId) {
        this.rolePermRelateDAO.deleteByPrimaryKey(relateId);
    }

    @Transactional
    public void saveRolePermRelate(Long roleId, Set<Long> permIds, Long modifier) {
        Adm2RolePermsRelateCriteria rolePermCriteria = new Adm2RolePermsRelateCriteria();
        Adm2RolePermsRelateCriteria.Criteria criteria = rolePermCriteria.or();
        criteria.andRoleIdEqualTo(roleId);
        Date now = new Date();
        List<Adm2RolePermsRelate> dbRolePermRelates = this.rolePermRelateDAO.selectByCriteria(rolePermCriteria);
        if (CollectionUtils.isNotEmpty(dbRolePermRelates)) {
            // (1) 先解除和此role相关的权限绑定关系
            dbRolePermRelates.forEach((rolePermRelate) -> {
                deleteRolePermRelateByPK(rolePermRelate.getRelateId());
            });
        }

        // (2)再建立角色和权限的关联关系
        if (CollectionUtils.isNotEmpty(permIds)) {
            permIds.forEach((permId) -> {
                Adm2RolePermsRelate rolePermRelate = new Adm2RolePermsRelate();
                rolePermRelate.setRoleId(roleId);
                rolePermRelate.setPermissionId(permId);
                rolePermRelate.setCreateId(modifier);
                rolePermRelate.setModifyId(modifier);
                rolePermRelate.setCreateTime(now);
                rolePermRelate.setModifyTime(now);
                rolePermRelate.setStatus(AuthConstants.Status.VALID_STATUS2.getCode());
                this.rolePermRelateDAO.insertSelective(rolePermRelate);
            });
        } else {
            Adm2RolePermsRelate rolePermRelate = new Adm2RolePermsRelate();
            rolePermRelate.setRoleId(roleId);
            rolePermRelate.setPermissionId(AuthConstants.PSEUDO_ID);
            rolePermRelate.setCreateId(modifier);
            rolePermRelate.setModifyId(modifier);
            rolePermRelate.setCreateTime(now);
            rolePermRelate.setModifyTime(now);
            rolePermRelate.setStatus(AuthConstants.Status.VALID_STATUS2.getCode());
            this.rolePermRelateDAO.insertSelective(rolePermRelate);
        }

    }

    @Transactional
    public void batchSaveRolePermRelate(Set<Long> roleIds, Set<Long> permIds, Long modifier) {
        if (CollectionUtils.isNotEmpty(roleIds)) {
            roleIds.forEach((roleId) -> {
                saveRolePermRelate(roleId, permIds, modifier);
            });
        }
    }

}
