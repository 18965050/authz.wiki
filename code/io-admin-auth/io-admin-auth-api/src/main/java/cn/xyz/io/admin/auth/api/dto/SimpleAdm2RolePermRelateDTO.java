package cn.xyz.io.admin.auth.api.dto;

import cn.xyz.io.admin.auth.api.base.dto.AuditDTO;

/**
 * <pre>
 * 用于{@link cn.xyz.io.admin.auth.basic.repository.dao.Adm2RolePermsRelateDAO#queryRolePermRelationBySelective}方法
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年8月10日 上午11:00:10
 * 
 */
@SuppressWarnings("serial")
public class SimpleAdm2RolePermRelateDTO extends AuditDTO {

    private Long roleId;

    private String permIds;

    public Long getRoleId() {
        return roleId;
    }

    public void setRoleId(Long roleId) {
        this.roleId = roleId;
    }

    public String getPermIds() {
        return permIds;
    }

    public void setPermIds(String permIds) {
        this.permIds = permIds;
    }

}
