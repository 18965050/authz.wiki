package cn.xyz.io.admin.auth.api.dto;

import cn.xyz.io.admin.auth.api.base.dto.AuditDTO;

/**
 * <pre>
 * 用于{@link cn.xyz.io.admin.auth.basic.repository.dao.Adm2UserRoleRelateDAO#queryUserRoleRelationBySelective}方法
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年8月10日 上午10:23:11
 * 
 */
@SuppressWarnings("serial")
public class SimpleAdm2UserRoleRelateDTO extends AuditDTO {
    private Long userId;

    private String roleIds;

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getRoleIds() {
        return roleIds;
    }

    public void setRoleIds(String roleIds) {
        this.roleIds = roleIds;
    }

}
