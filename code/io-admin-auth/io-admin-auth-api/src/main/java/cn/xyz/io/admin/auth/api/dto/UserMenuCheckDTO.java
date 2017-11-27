package cn.xyz.io.admin.auth.api.dto;

import java.util.HashSet;
import java.util.Set;

/**
 * <pre>
 * 用于用户和菜单关联校验
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年8月23日 下午4:30:40
 * 
 */

public class UserMenuCheckDTO {

    // user id
    private Long userId;

    private String loginname;

    // role key
    private final Set<String> roleKeys = new HashSet<String>();

    // perm expr
    private final Set<String> permExprs = new HashSet<String>();

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getLoginname() {
        return loginname;
    }

    public void setLoginname(String loginname) {
        this.loginname = loginname;
    }

    public Set<String> getRoleKeys() {
        return roleKeys;
    }

    public void addRoleKey(String roleKey) {
        this.roleKeys.add(roleKey);
    }

    public Set<String> getPermExprs() {
        return permExprs;
    }

    public void addPermExpr(String permExpr) {
        this.permExprs.add(permExpr);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (null == obj || !(obj instanceof UserMenuCheckDTO)) {
            return false;
        }
        UserMenuCheckDTO userDTO = (UserMenuCheckDTO) obj;
        return this.userId.equals(userDTO.getUserId());
    }

}
