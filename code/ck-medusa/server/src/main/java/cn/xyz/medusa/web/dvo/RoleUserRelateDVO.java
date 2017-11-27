package cn.xyz.medusa.web.dvo;

import java.util.Set;

/**
 * <pre>
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年9月15日 上午10:00:43
 * 
 */

public class RoleUserRelateDVO {

    private Long roleId;

    private Set<Long> userIds;

    public Long getRoleId() {
        return roleId;
    }

    public void setRoleId(Long roleId) {
        this.roleId = roleId;
    }

    public Set<Long> getUserIds() {
        return userIds;
    }

    public void setUserIds(Set<Long> userIds) {
        this.userIds = userIds;
    }

}
