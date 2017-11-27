package cn.xyz.medusa.shiro;

import java.util.Collection;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.apache.shiro.authz.Permission;
import org.apache.shiro.authz.permission.RolePermissionResolver;
import org.apache.shiro.authz.permission.WildcardPermission;

import cn.xyz.io.admin.auth.api.dto.Adm2PermissionDTO;
import cn.xyz.io.admin.auth.api.dto.Adm2RoleDTO;
import cn.xyz.medusa.utils.AuthzCacheUtils;
import cn.xyz.medusa.utils.CollectionUtils;
import cn.xyz.medusa.utils.StringUtils;

/**
 * <pre>
 * 角色=>权限解析器
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年8月8日 上午11:06:49
 * 
 */

public class MedusaRolePermissionResolver implements RolePermissionResolver {

    @Override
    public Collection<Permission> resolvePermissionsInRole(String roleString) {
        Set<Permission> permissionSet = new HashSet<Permission>();
        Map<Long, Adm2RoleDTO> roleDTOMap = AuthzCacheUtils.getCachedRoles();
        Map<Long, Adm2PermissionDTO> permissionDTOMap = AuthzCacheUtils.getCachedPermissions();
        for (Adm2RoleDTO roleDTO : roleDTOMap.values()) {
            if (StringUtils.isNotBlank(roleDTO.getKey()) && roleDTO.getKey().equals(roleString)) {
                Set<Long> permissionIds = roleDTO.getPermissionIds();
                if (CollectionUtils.isNotEmpty(permissionIds)) {
                    for (Long permissionId : permissionIds) {
                        if (permissionDTOMap.containsKey(permissionId)) {
                            permissionSet.add(
                                    new WildcardPermission(permissionDTOMap.get(permissionId).getExpression(), false));
                        }
                    }
                }
            }
        }
        return permissionSet;
    }

}
