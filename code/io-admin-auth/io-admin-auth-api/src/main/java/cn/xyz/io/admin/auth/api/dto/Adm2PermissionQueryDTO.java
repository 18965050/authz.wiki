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
 * @date 2017年8月9日 上午11:42:21
 *
 */
@SuppressWarnings("serial")
public class Adm2PermissionQueryDTO extends PageQueryDTO {

    @SearchItem(value = "ADM2_PERMISSION.PERMISSION_ID", searchType = SearchType.NUMBER_EQUAL)
    private Long permissionIdEq;

    @SearchItem(value = "ADM2_PERMISSION.MODULE_ID", searchType = SearchType.NUMBER_EQUAL)
    private Long moduleIdEq;

    @SearchItem(value = "ADM2_PERMISSION.NAME", searchType = SearchType.TEXT_LIKE)
    private String nameLike;

    @SearchItem(value = "ADM2_PERMISSION.MODIFY_TIME", searchType = SearchType.DATE_GT)
    private Date modifyTimeGt;

    public Long getPermissionIdEq() {
        return permissionIdEq;
    }

    public void setPermissionIdEq(Long permissionIdEq) {
        this.permissionIdEq = permissionIdEq;
    }

    public Long getModuleIdEq() {
        return moduleIdEq;
    }

    public void setModuleIdEq(Long moduleIdEq) {
        this.moduleIdEq = moduleIdEq;
    }

    public String getNameLike() {
        return nameLike;
    }

    public void setNameLike(String nameLike) {
        this.nameLike = nameLike;
    }

    public Date getModifyTimeGt() {
        return modifyTimeGt;
    }

    public void setModifyTimeGt(Date modifyTimeGt) {
        this.modifyTimeGt = modifyTimeGt;
    }

}
