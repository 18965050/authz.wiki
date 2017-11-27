package cn.xyz.medusa.web.dvo;

import java.util.Set;

/**
 * <pre>
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年9月15日 上午9:59:21
 * 
 */

public class RolePermRelateDVO {

    private Long roleId;

    private Set<Long> roleIds;

    private Set<Long> permIds;

    public Long getRoleId() {
        return roleId;
    }

    public void setRoleId(Long roleId) {
        this.roleId = roleId;
    }

    public Set<Long> getPermIds() {
        return permIds;
    }

    public void setPermIds(Set<Long> permIds) {
        this.permIds = permIds;
    }

    public Set<Long> getRoleIds() {
        return roleIds;
    }

    public void setRoleIds(Set<Long> roleIds) {
        this.roleIds = roleIds;
    }

}
