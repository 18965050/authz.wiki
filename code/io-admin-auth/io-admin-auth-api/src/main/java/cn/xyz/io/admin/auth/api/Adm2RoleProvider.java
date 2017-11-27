package cn.xyz.io.admin.auth.api;

import java.util.List;
import java.util.Set;

import cn.xyz.io.admin.auth.api.dto.Adm2RoleDTO;
import cn.xyz.io.admin.auth.api.dto.Adm2RolePermRelateQueryDTO;
import cn.xyz.io.admin.auth.api.dto.Adm2RoleQueryDTO;
import cn.xyz.io.admin.auth.api.dto.AdmUserDTO;
import cn.xyz.io.admin.auth.api.dto.SimpleAdm2RolePermRelateDTO;

/**
 * <pre>
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年8月9日 上午11:30:29
 * 
 */

public interface Adm2RoleProvider {

    Long saveRole(Adm2RoleDTO roleDTO);

    void roleUserRelate(Long roleId, Set<Long> userIds, Long modifier);

    void rolePermRelate(Long roleId, Set<Long> permIds, Long modifier);

    void batchRolePermRelate(Set<Long> roleIds, Set<Long> permIds, Long modifier);

    void disableRole(Long roleId, Long modifier);

    void enableRole(Long roleId, Long modifier);

    List<Adm2RoleDTO> queryBySelective(Adm2RoleQueryDTO queryDTO);

    List<SimpleAdm2RolePermRelateDTO> queryRolePermRelationBySelective(Adm2RolePermRelateQueryDTO queryDTO);

    /**
     * <pre>
     * 和queryRolePermRelationBySelective的区别在于:
     * queryRolePermRelationBySelective: 只在ADM2_ROLE_PERMS_RELATE查询满足条件的记录,并按角色分组(角色绑定权限)
     * queryRolePermRelationBySelective2: 先在ADM2_ROLE_PERMS_RELATE表中查询满足条件的角色记录, 再根据每个角色查询角色绑定的权限
     * </pre>
     * 
     * @param queryDTO
     * @return
     */
    List<SimpleAdm2RolePermRelateDTO> queryRolePermRelationBySelective2(Adm2RolePermRelateQueryDTO queryDTO);

    Set<AdmUserDTO> queryUserDTOsByRoleId(Long roleId);

}
