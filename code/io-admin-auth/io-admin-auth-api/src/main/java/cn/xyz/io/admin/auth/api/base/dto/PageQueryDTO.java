package cn.xyz.io.admin.auth.api.base.dto;

import java.io.Serializable;
import java.util.List;

public class PageQueryDTO implements Serializable {

    private static final long serialVersionUID = 2516141767665134630L;

    /**
     * 分页参数，第几页
     */
    private int pageIndex = 1;

    /**
     * 分页参数，每页多少条
     */
    private int limit = 10;

    // 排序字段
    private List<String> sortFieldList;

    // 排序方式
    private List<String> sortTypeList;

    /**
     * @return the pageIndex
     */
    public int getPageIndex() {
        return pageIndex;
    }

    /**
     * @param pageIndex the pageIndex to set
     */
    public void setPageIndex(int pageIndex) {
        this.pageIndex = pageIndex;
    }

    /**
     * @return the limit
     */
    public int getLimit() {
        return limit;
    }

    /**
     * @param limit the limit to set
     */
    public void setLimit(int limit) {
        this.limit = limit;
    }

    public List<String> getSortFieldList() {
        return sortFieldList;
    }

    public void setSortFieldList(List<String> sortFieldList) {
        this.sortFieldList = sortFieldList;
    }

    public List<String> getSortTypeList() {
        return sortTypeList;
    }

    public void setSortTypeList(List<String> sortTypeList) {
        this.sortTypeList = sortTypeList;
    }

}
