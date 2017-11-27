package cn.xyz.medusa.dto;

import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;

/**
 * <pre>
 * 二级缓存变更通知消息
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年8月10日 下午1:18:43
 * 
 */

@SuppressWarnings("serial")
public class SecondCacheChangedDTO implements Serializable {

    private Set<Long> organIds = new HashSet<Long>();

    private Set<Long> moduleIds = new HashSet<Long>();

    private Set<Long> userIds = new HashSet<Long>();

    private Set<Long> roleIds = new HashSet<Long>();

    private Set<Long> permIds = new HashSet<Long>();

    private Set<Long> menuIds = new HashSet<Long>();

    private Boolean isTotalSync;

    public Set<Long> getUserIds() {
        return userIds;
    }

    public void setUserIds(Set<Long> userIds) {
        this.userIds = userIds;
    }

    public Set<Long> getOrganIds() {
        return organIds;
    }

    public void setOrganIds(Set<Long> organIds) {
        this.organIds = organIds;
    }

    public Set<Long> getRoleIds() {
        return roleIds;
    }

    public void setRoleIds(Set<Long> roleIds) {
        this.roleIds = roleIds;
    }

    public Set<Long> getPermIds() {
        return permIds;
    }

    public void setPermIds(Set<Long> permIds) {
        this.permIds = permIds;
    }

    public Set<Long> getMenuIds() {
        return menuIds;
    }

    public void setMenuIds(Set<Long> menuIds) {
        this.menuIds = menuIds;
    }

    public Set<Long> getModuleIds() {
        return moduleIds;
    }

    public void setModuleIds(Set<Long> moduleIds) {
        this.moduleIds = moduleIds;
    }

    public Boolean getIsTotalSync() {
        return isTotalSync;
    }

    public void setIsTotalSync(Boolean isTotalSync) {
        this.isTotalSync = isTotalSync;
    }

}
