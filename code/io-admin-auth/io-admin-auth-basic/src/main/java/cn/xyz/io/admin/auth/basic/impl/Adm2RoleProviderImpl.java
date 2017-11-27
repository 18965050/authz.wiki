package cn.xyz.io.admin.auth.basic.impl;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import cn.xyz.chaos.orm.mybatis.easylist.list.EasyListHelper;
import cn.xyz.chaos.orm.mybatis.easylist.paginator.domain.PageBounds;
import cn.xyz.io.admin.auth.api.Adm2RoleProvider;
import cn.xyz.io.admin.auth.api.base.dto.PageListDTO;
import cn.xyz.io.admin.auth.api.constant.AuthConstants;
import cn.xyz.io.admin.auth.api.dto.Adm2RoleDTO;
import cn.xyz.io.admin.auth.api.dto.Adm2RolePermRelateQueryDTO;
import cn.xyz.io.admin.auth.api.dto.Adm2RoleQueryDTO;
import cn.xyz.io.admin.auth.api.dto.AdmUserDTO;
import cn.xyz.io.admin.auth.api.dto.SimpleAdm2RolePermRelateDTO;
import cn.xyz.io.admin.auth.basic.repository.Adm2RoleRepository;
import cn.xyz.io.admin.auth.basic.repository.AdmUserRepository;

/**
 * <pre>
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年8月9日 上午11:34:02
 * 
 */

public class Adm2RoleProviderImpl implements Adm2RoleProvider {

    @Autowired
    private Adm2RoleRepository roleRepo;

    @Autowired
    private AdmUserRepository userRepo;

    @Override
    public List<Adm2RoleDTO> queryBySelective(Adm2RoleQueryDTO queryDTO) {
        PageBounds pageBounds = EasyListHelper.getPageBounds(queryDTO);
        PageListDTO<Adm2RoleDTO> adm2RolePageListDTO = roleRepo.pageListBySelective(pageBounds);
        return adm2RolePageListDTO.getDataList();
    }

    @Override
    public List<SimpleAdm2RolePermRelateDTO> queryRolePermRelationBySelective(Adm2RolePermRelateQueryDTO queryDTO) {
        PageBounds pageBounds = EasyListHelper.getPageBounds(queryDTO);
        return this.roleRepo.queryRolePermRelationBySelective(pageBounds);
    }

    @Override
    public List<SimpleAdm2RolePermRelateDTO> queryRolePermRelationBySelective2(Adm2RolePermRelateQueryDTO queryDTO) {
        List<SimpleAdm2RolePermRelateDTO> rolePermRelateDTOs = new ArrayList<>();
        PageBounds pageBounds = EasyListHelper.getPageBounds(queryDTO);
        Set<Long> roleIds = this.roleRepo.queryRoleIdBySelective(pageBounds);
        if (CollectionUtils.isNotEmpty(roleIds)) {
            roleIds.forEach((roleId) -> {
                Adm2RolePermRelateQueryDTO queryDTO2 = new Adm2RolePermRelateQueryDTO();
                queryDTO2.setRoleIdEq(roleId);
                PageBounds pageBounds2 = EasyListHelper.getPageBounds(queryDTO2);
                List<SimpleAdm2RolePermRelateDTO> rolePermRelateDTOList = roleRepo
                        .queryRolePermRelationBySelective(pageBounds2);
                if (CollectionUtils.isNotEmpty(rolePermRelateDTOList)) {
                    rolePermRelateDTOs.add(rolePermRelateDTOList.get(0));
                }
            });
        }
        return rolePermRelateDTOs;
    }

    @Override
    public Long saveRole(Adm2RoleDTO roleDTO) {
        return this.roleRepo.saveRole(roleDTO);
    }

    @Override
    public void roleUserRelate(Long roleId, Set<Long> userIds, Long modifier) {
        userRepo.saveRoleUserRelate(roleId, userIds, modifier);
    }

    @Override
    public void rolePermRelate(Long roleId, Set<Long> permIds, Long modifier) {
        roleRepo.saveRolePermRelate(roleId, permIds, modifier);
    }

    @Override
    public void batchRolePermRelate(Set<Long> roleIds, Set<Long> permIds, Long modifier) {
        roleRepo.batchSaveRolePermRelate(roleIds, permIds, modifier);
    }

    @Override
    public void disableRole(Long roleId, Long modifier) {
        Optional<Adm2RoleDTO> roleDTOOptional = Optional.ofNullable(this.roleRepo.selectByPK(roleId));
        roleDTOOptional.ifPresent((roleDTO) -> {
            roleDTO.setStatus(AuthConstants.Status.INVALID_STATUS2.getCode());
            roleDTO.setModifyId(modifier);
            roleDTO.setModifyTime(new Date());
            roleRepo.saveRole(roleDTO);
        });
    }

    @Override
    public void enableRole(Long roleId, Long modifier) {
        Optional<Adm2RoleDTO> roleDTOOptional = Optional.ofNullable(this.roleRepo.selectByPK(roleId));
        roleDTOOptional.ifPresent((roleDTO) -> {
            roleDTO.setStatus(AuthConstants.Status.VALID_STATUS2.getCode());
            roleDTO.setModifyId(modifier);
            roleDTO.setModifyTime(new Date());
            roleRepo.saveRole(roleDTO);
        });
    }

    @Override
    public Set<AdmUserDTO> queryUserDTOsByRoleId(Long roleId) {
        return this.userRepo.queryUserDTOsByRoleId(roleId);
    }

}
