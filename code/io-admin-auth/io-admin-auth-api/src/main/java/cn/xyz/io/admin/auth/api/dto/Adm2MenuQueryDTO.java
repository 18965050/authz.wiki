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
 * @date 2017年8月9日 上午11:43:55
 * 
 */
@SuppressWarnings("serial")
public class Adm2MenuQueryDTO extends PageQueryDTO {

    @SearchItem(value = "ADM2_MENU.MODIFY_TIME", searchType = SearchType.DATE_GT)
    private Date modifyTimeGt;

    public Date getModifyTimeGt() {
        return modifyTimeGt;
    }

    public void setModifyTimeGt(Date modifyTimeGt) {
        this.modifyTimeGt = modifyTimeGt;
    }

}
