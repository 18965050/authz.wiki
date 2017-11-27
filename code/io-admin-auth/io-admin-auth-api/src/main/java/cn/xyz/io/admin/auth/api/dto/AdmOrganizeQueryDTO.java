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
 * @date 2017年8月9日 上午11:41:13
 *
 */
@SuppressWarnings("serial")
public class AdmOrganizeQueryDTO extends PageQueryDTO {

    @SearchItem(value = "ADM_ORGANIZE.ORGANIZE_ID", searchType = SearchType.NUMBER_EQUAL)
    private Long organizeIdEq;

    @SearchItem(value = "ADM_ORGANIZE.STATUS", searchType = SearchType.NUMBER_EQUAL)
    private Integer status;

    @SearchItem(value = "ADM_ORGANIZE.UPDATE_TIME", searchType = SearchType.DATE_GT)
    private Date updateTimeGt;

    public Long getOrganizeIdEq() {
        return organizeIdEq;
    }

    public void setOrganizeIdEq(Long organizeIdEq) {
        this.organizeIdEq = organizeIdEq;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Date getUpdateTimeGt() {
        return updateTimeGt;
    }

    public void setUpdateTimeGt(Date updateTimeGt) {
        this.updateTimeGt = updateTimeGt;
    }

}
