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
 * @date 2017年8月9日 下午3:31:39
 * 
 */
@SuppressWarnings("serial")
public class Adm2UserRoleRelateQueryDTO extends PageQueryDTO {

    @SearchItem(value = "ADM2_USER_ROLE_RELATE.MODIFY_TIME", searchType = SearchType.DATE_GT)
    private Date modifyTimeGt;

    @SearchItem(value = "ADM2_USER_ROLE_RELATE.USER_ID", searchType = SearchType.NUMBER_EQUAL)
    private Long userIdEq;

    @SearchItem(value = "ADM2_USER_ROLE_RELATE.ROLE_ID", searchType = SearchType.NUMBER_EQUAL)
    private Long roleIdEq;

    /**
     * 由于对应的sql语句使用了where占位符,要求必须有个永真的条件
     */
    @SearchItem(value = "1", searchType = SearchType.NUMBER_EQUAL)
    private final Integer pseudoCon = 1;

    public Date getModifyTimeGt() {
        return modifyTimeGt;
    }

    public void setModifyTimeGt(Date modifyTimeGt) {
        this.modifyTimeGt = modifyTimeGt;
    }

    public Long getUserIdEq() {
        return userIdEq;
    }

    public void setUserIdEq(Long userIdEq) {
        this.userIdEq = userIdEq;
    }

    public Long getRoleIdEq() {
        return roleIdEq;
    }

    public void setRoleIdEq(Long roleIdEq) {
        this.roleIdEq = roleIdEq;
    }

}
