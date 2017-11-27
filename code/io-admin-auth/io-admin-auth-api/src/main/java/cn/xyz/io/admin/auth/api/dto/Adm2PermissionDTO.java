package cn.xyz.io.admin.auth.api.dto;

import org.apache.commons.lang.builder.EqualsBuilder;
import org.apache.commons.lang.builder.HashCodeBuilder;

import cn.xyz.io.admin.auth.api.base.dto.AuditDTO;

/**
 * <pre>
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年8月3日 下午1:25:41
 * 
 */
@SuppressWarnings("serial")
public class Adm2PermissionDTO extends AuditDTO {

    private Long permissionId;

    private Long moduleId;

    private String name;

    private String expression;

    private String description;

    private Integer type;

    private Integer status;

    public Long getPermissionId() {
        return permissionId;
    }

    public void setPermissionId(Long permissionId) {
        this.permissionId = permissionId;
    }

    public Long getModuleId() {
        return moduleId;
    }

    public void setModuleId(Long moduleId) {
        this.moduleId = moduleId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getExpression() {
        return expression;
    }

    public void setExpression(String expression) {
        this.expression = expression;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    @Override
    public boolean equals(Object obj) {
        boolean equals = false;
        if (obj != null && obj instanceof Adm2PermissionDTO) {
            Adm2PermissionDTO permDTO = (Adm2PermissionDTO) obj;
            equals = (new EqualsBuilder().append(permissionId, permDTO.getPermissionId())).isEquals();
        }
        return equals;
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37).append(permissionId).toHashCode();
    }

}
