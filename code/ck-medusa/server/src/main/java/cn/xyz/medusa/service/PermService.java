package cn.xyz.medusa.service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import cn.xyz.io.admin.auth.api.dto.Adm2PermissionDTO;
import cn.xyz.medusa.utils.AuthzCacheUtils;
import cn.xyz.medusa.utils.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import cn.xyz.io.admin.auth.api.Adm2PermissionProvider;
import cn.xyz.io.admin.auth.api.dto.Adm2ModuleQueryDTO;
import cn.xyz.io.admin.auth.api.dto.Adm2RoleDTO;
import cn.xyz.io.admin.auth.api.dto.FrontAdm2ModuleDTO;

import static cn.xyz.medusa.utils.AuthzCacheUtils.getCachedRoles;

/**
 * @author zhangpeng0913
 * @date 2017/9/7.
 */
@Service
public class PermService {

    @Autowired
    private RoleService roleService;

    @Autowired
    private Adm2PermissionProvider permProvider;

    public List<FrontAdm2ModuleDTO> getModules(Adm2ModuleQueryDTO queryDTO) {
        List<FrontAdm2ModuleDTO> moduleDTOs = Arrays
                .asList(roleService.getValidModulesWithCascade().toArray(new FrontAdm2ModuleDTO[0]));

        // 过滤
        moduleDTOs = moduleDTOs.stream().filter((moduleDTO) -> {
            if (null != queryDTO.getModifyTimeGt()) {
                return queryDTO.getModifyTimeGt().compareTo(moduleDTO.getModifyTime()) < 0;
            }
            return true;
        }).collect(Collectors.toList());

        return moduleDTOs;
    }

    public List<Adm2RoleDTO> getRolesByPermId(Long permId) {
        List<Adm2RoleDTO> currentRoleDTOs = new ArrayList<>();
        List<Adm2RoleDTO> allRoleDTOs = Arrays.asList(AuthzCacheUtils.getCachedRoles().values().toArray(new Adm2RoleDTO[0]));
        for (Adm2RoleDTO roleDTO : allRoleDTOs) {
            if (CollectionUtils.isNotEmpty(roleDTO.getPermissionIds())) {
                for (Long id : roleDTO.getPermissionIds()) {
                    if (id.longValue() == permId.longValue()) {
                        currentRoleDTOs.add(roleDTO);
                    }
                }
            }
        }
        return currentRoleDTOs;
    }
}
