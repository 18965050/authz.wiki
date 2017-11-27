package cn.xyz.io.admin.auth.api.dto;

import java.util.Set;

import org.apache.commons.lang.builder.EqualsBuilder;
import org.apache.commons.lang.builder.HashCodeBuilder;

import cn.xyz.io.admin.auth.api.base.dto.AuditDTO;

/**
 * <pre>
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年8月3日 下午1:24:03
 * 
 */
@SuppressWarnings("serial")
public class Adm2RoleDTO extends AuditDTO {

    private Long roleId;

    private Integer type;

    private String key;

    private String name;

    private String description;

    private Integer status;

    // 一个角色对应多个权限
    private Set<Long> permissionIds;

    public Long getRoleId() {
        return roleId;
    }

    public void setRoleId(Long roleId) {
        this.roleId = roleId;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Set<Long> getPermissionIds() {
        return permissionIds;
    }

    public void setPermissionIds(Set<Long> permissionIds) {
        this.permissionIds = permissionIds;
    }

    @Override
    public boolean equals(Object obj) {
        boolean equals = false;
        if (obj != null && obj instanceof Adm2RoleDTO) {
            Adm2RoleDTO roleDTO = (Adm2RoleDTO) obj;
            equals = (new EqualsBuilder().append(roleId, roleDTO.getRoleId())).isEquals();
        }
        return equals;
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37).append(roleId).toHashCode();
    }

}
