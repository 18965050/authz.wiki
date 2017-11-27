package cn.xyz.io.admin.auth.basic.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;

import cn.xyz.chaos.orm.mybatis.easylist.list.EasyListHelper;
import cn.xyz.chaos.orm.mybatis.easylist.paginator.domain.PageBounds;
import cn.xyz.io.admin.auth.api.Adm2PermissionProvider;
import cn.xyz.io.admin.auth.api.base.dto.PageListDTO;
import cn.xyz.io.admin.auth.api.dto.Adm2PermissionDTO;
import cn.xyz.io.admin.auth.api.dto.Adm2PermissionQueryDTO;
import cn.xyz.io.admin.auth.api.dto.Adm2RoleDTO;
import cn.xyz.io.admin.auth.api.dto.Adm2RolePermRelateQueryDTO;
import cn.xyz.io.admin.auth.api.dto.SimpleAdm2RolePermRelateDTO;
import cn.xyz.io.admin.auth.basic.repository.Adm2PermissionRepository;
import cn.xyz.io.admin.auth.basic.repository.Adm2RoleRepository;

/**
 * <pre>
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年8月9日 上午11:34:21
 *
 */

public class Adm2PermissionProviderImpl implements Adm2PermissionProvider {

    @Autowired
    private Adm2PermissionRepository permissionRepo;

    @Autowired
    private Adm2RoleRepository roleRepository;

    @Override
    public List<Adm2PermissionDTO> queryBySelective(Adm2PermissionQueryDTO queryDTO) {
        PageBounds pageBounds = EasyListHelper.getPageBounds(queryDTO);
        PageListDTO<Adm2PermissionDTO> adm2PermissionPageListDTO = permissionRepo.pageListBySelective(pageBounds);
        return adm2PermissionPageListDTO.getDataList();
    }

    @Override
    public List<Adm2RoleDTO> queryRolesByPermId(Long permID) {
        if (null == permID) {
            return null;
        }

        Adm2RolePermRelateQueryDTO queryDTO = new Adm2RolePermRelateQueryDTO();
        queryDTO.setPermissionIdEq(permID);
        PageBounds pageBounds = EasyListHelper.getPageBounds(queryDTO);

        List<SimpleAdm2RolePermRelateDTO> rolePermRelateDTOs = roleRepository
                .queryRolePermRelationBySelective(pageBounds);

        List<Adm2RoleDTO> roleDTOs = new ArrayList<>();
        for (SimpleAdm2RolePermRelateDTO item : rolePermRelateDTOs) {
            Adm2RoleDTO roleDTO = roleRepository.selectByPK(item.getRoleId());
            if (null != roleDTO) {
                roleDTOs.add(roleDTO);
            }
        }
        return roleDTOs;
    }
}
