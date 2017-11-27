package cn.xyz.io.admin.auth.api.base.dto;

import java.io.Serializable;
import java.util.List;

/**
 * @author chaochenghan
 */
public class PageListDTO<T> implements Serializable {

	private int currentPage;
	private int totalPage;
	private int totalCount;

	private List<T> dataList;

	public int getCurrentPage() {
		return currentPage;
	}

	public void setCurrentPage(int currentPage) {
		this.currentPage = currentPage;
	}

	public int getTotalPage() {
		return totalPage;
	}

	public void setTotalPage(int totalPage) {
		this.totalPage = totalPage;
	}

	public List<T> getDataList() {
		return dataList;
	}

	public void setDataList(List<T> dataList) {
		this.dataList = dataList;
	}

	public boolean isEmpty() {
		return null == dataList || dataList.isEmpty();
	}

	public int getTotalCount() {
		return totalCount;
	}

	public void setTotalCount(int totalCount) {
		this.totalCount = totalCount;
	}
}
