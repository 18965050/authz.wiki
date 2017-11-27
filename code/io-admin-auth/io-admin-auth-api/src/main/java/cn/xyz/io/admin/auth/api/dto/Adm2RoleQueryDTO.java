package cn.xyz.io.admin.auth.api.dto;

import java.util.Date;

import cn.xyz.chaos.orm.mybatis.easylist.list.base.SearchType;
import cn.xyz.chaos.orm.mybatis.easylist.list.base.annotation.SearchItem;
import cn.xyz.chaos.orm.mybatis.easylist.list.criteria.SearchLogic;
import cn.xyz.io.admin.auth.api.base.dto.PageQueryDTO;

/**
 * <pre>
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年8月9日 上午11:39:10
 *
 */
@SuppressWarnings("serial")
public class Adm2RoleQueryDTO extends PageQueryDTO {

    private Long roleIdEq;

    private String keyEq;

    private String nameLike;

    private Integer typeEq;

    private Integer statusEq;

    @SearchItem(value = "ADM2_ROLE.MODIFY_TIME", searchType = SearchType.DATE_GT)
    private Date modifyTimeGt;

    private Date modifyTimeLt;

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

    public String getKeyEq() {
        return keyEq;
    }

    public void setKeyEq(String keyEq) {
        this.keyEq = keyEq;
    }

    public String getNameLike() {
        return nameLike;
    }

    public void setNameLike(String nameLike) {
        this.nameLike = nameLike;
    }

    public Integer getTypeEq() {
        return typeEq;
    }

    public void setTypeEq(Integer typeEq) {
        this.typeEq = typeEq;
    }

    public Integer getStatusEq() {
        return statusEq;
    }

    public void setStatusEq(Integer statusEq) {
        this.statusEq = statusEq;
    }

    public Date getModifyTimeLt() {
        return modifyTimeLt;
    }

    public void setModifyTimeLt(Date modifyTimeLt) {
        this.modifyTimeLt = modifyTimeLt;
    }

}
