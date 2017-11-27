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
 * @date 2017年8月21日 上午11:28:00
 * 
 */
@SuppressWarnings("serial")
public class Adm2ModuleQueryDTO extends PageQueryDTO {

    @SearchItem(value = "ADM2_MODULE.MODIFY_TIME", searchType = SearchType.DATE_GT)
    private Date modifyTimeGt;

    public Date getModifyTimeGt() {
        return modifyTimeGt;
    }

    public void setModifyTimeGt(Date modifyTimeGt) {
        this.modifyTimeGt = modifyTimeGt;
    }

}
