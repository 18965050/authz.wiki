package cn.xyz.medusa.authc.entity;

import java.io.Serializable;
import java.util.Date;

/**
 * <pre>
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年8月9日 上午9:14:38
 * 
 */
@SuppressWarnings("serial")
public class SyncUpdateTime implements Serializable {

    private Date organUpdateTime;

    private Date userUpdateTime;

    private Date roleUpdateTime;

    private Date menuUpdateTime;

    private Date moduleUpdateTime;

    private Date permissionUpdateTime;

    private Date userRoleUpdateTime;

    private Date rolePermissionUpdateTime;

    public Date getOrganUpdateTime() {
        return organUpdateTime;
    }

    public void setOrganUpdateTime(Date organUpdateTime) {
        this.organUpdateTime = organUpdateTime;
    }

    public Date getUserUpdateTime() {
        return userUpdateTime;
    }

    public void setUserUpdateTime(Date userUpdateTime) {
        this.userUpdateTime = userUpdateTime;
    }

    public Date getRoleUpdateTime() {
        return roleUpdateTime;
    }

    public void setRoleUpdateTime(Date roleUpdateTime) {
        this.roleUpdateTime = roleUpdateTime;
    }

    public Date getMenuUpdateTime() {
        return menuUpdateTime;
    }

    public void setMenuUpdateTime(Date menuUpdateTime) {
        this.menuUpdateTime = menuUpdateTime;
    }

    public Date getPermissionUpdateTime() {
        return permissionUpdateTime;
    }

    public void setPermissionUpdateTime(Date permissionUpdateTime) {
        this.permissionUpdateTime = permissionUpdateTime;
    }

    public Date getUserRoleUpdateTime() {
        return userRoleUpdateTime;
    }

    public void setUserRoleUpdateTime(Date userRoleUpdateTime) {
        this.userRoleUpdateTime = userRoleUpdateTime;
    }

    public Date getRolePermissionUpdateTime() {
        return rolePermissionUpdateTime;
    }

    public void setRolePermissionUpdateTime(Date rolePermissionUpdateTime) {
        this.rolePermissionUpdateTime = rolePermissionUpdateTime;
    }

    public Date getModuleUpdateTime() {
        return moduleUpdateTime;
    }

    public void setModuleUpdateTime(Date moduleUpdateTime) {
        this.moduleUpdateTime = moduleUpdateTime;
    }

}
