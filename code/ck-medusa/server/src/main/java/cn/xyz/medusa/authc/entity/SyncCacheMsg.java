package cn.xyz.medusa.authc.entity;

import java.io.Serializable;

/**
 * <pre>
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年8月21日 下午4:02:36
 * 
 */
@SuppressWarnings("serial")
public class SyncCacheMsg implements Serializable {

    boolean syncOrgan;

    boolean syncUser;

    boolean syncRole;

    boolean syncModule;

    boolean syncPerm;

    boolean syncMenu;

    boolean syncUserRole;

    boolean syncRolePerm;

    // 是否全量更新
    boolean totalSync;

    public void incrementalSyncAll() {
        this.syncOrgan = true;
        this.syncUser = true;
        this.syncRole = true;
        this.syncModule = true;
        this.syncPerm = true;
        this.syncMenu = true;
        this.syncUserRole = true;
        this.syncRolePerm = true;
        this.totalSync = false;
    }

    public void totalSyncAll() {
        this.syncOrgan = true;
        this.syncUser = true;
        this.syncRole = true;
        this.syncModule = true;
        this.syncPerm = true;
        this.syncMenu = true;
        this.syncUserRole = true;
        this.syncRolePerm = true;
        this.totalSync = true;
    }

    public boolean isSyncOrgan() {
        return syncOrgan;
    }

    public void setSyncOrgan(boolean syncOrgan) {
        this.syncOrgan = syncOrgan;
    }

    public boolean isSyncUser() {
        return syncUser;
    }

    public void setSyncUser(boolean syncUser) {
        this.syncUser = syncUser;
    }

    public boolean isSyncRole() {
        return syncRole;
    }

    public void setSyncRole(boolean syncRole) {
        this.syncRole = syncRole;
    }

    public boolean isSyncModule() {
        return syncModule;
    }

    public void setSyncModule(boolean syncModule) {
        this.syncModule = syncModule;
    }

    public boolean isSyncPerm() {
        return syncPerm;
    }

    public void setSyncPerm(boolean syncPerm) {
        this.syncPerm = syncPerm;
    }

    public boolean isSyncMenu() {
        return syncMenu;
    }

    public void setSyncMenu(boolean syncMenu) {
        this.syncMenu = syncMenu;
    }

    public boolean isSyncUserRole() {
        return syncUserRole;
    }

    public void setSyncUserRole(boolean syncUserRole) {
        this.syncUserRole = syncUserRole;
    }

    public boolean isSyncRolePerm() {
        return syncRolePerm;
    }

    public void setSyncRolePerm(boolean syncRolePerm) {
        this.syncRolePerm = syncRolePerm;
    }

    public boolean isTotalSync() {
        return totalSync;
    }

    public void setTotalSync(boolean totalSync) {
        this.totalSync = totalSync;
    }

}
