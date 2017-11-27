package cn.xyz.io.admin.auth.api.dto;

import java.util.Date;

import cn.xyz.chaos.orm.mybatis.easylist.list.base.SearchType;
import cn.xyz.chaos.orm.mybatis.easylist.list.base.annotation.SearchItem;
import cn.xyz.io.admin.auth.api.base.dto.PageQueryDTO;

/**
 * <pre>
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年8月9日 下午3:33:45
 *
 */
@SuppressWarnings("serial")
public class Adm2RolePermRelateQueryDTO extends PageQueryDTO {

    @SearchItem(value = "ADM2_ROLE_PERMS_RELATE.PERMISSION_ID", searchType = SearchType.NUMBER_EQUAL)
    private Long permissionIdEq;

    @SearchItem(value = "ADM2_ROLE_PERMS_RELATE.ROLE_ID", searchType = SearchType.NUMBER_EQUAL)
    private Long roleIdEq;

    @SearchItem(value = "ADM2_ROLE_PERMS_RELATE.MODIFY_TIME", searchType = SearchType.DATE_GT)
    private Date modifyTimeGt;

    @SearchItem(value = "1", searchType = SearchType.NUMBER_EQUAL)
    private final Integer pseudoCon = 1;

    public Long getPermissionIdEq() {
        return permissionIdEq;
    }

    public void setPermissionIdEq(Long permissionIdEq) {
        this.permissionIdEq = permissionIdEq;
    }

    public Date getModifyTimeGt() {
        return modifyTimeGt;
    }

    public void setModifyTimeGt(Date modifyTimeGt) {
        this.modifyTimeGt = modifyTimeGt;
    }

    public Long getRoleIdEq() {
        return roleIdEq;
    }

    public void setRoleIdEq(Long roleIdEq) {
        this.roleIdEq = roleIdEq;
    }

}
