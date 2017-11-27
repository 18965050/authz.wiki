package cn.xyz.io.admin.auth.api.dto;

import java.util.Date;

import cn.xyz.chaos.orm.mybatis.easylist.list.base.SearchType;
import cn.xyz.chaos.orm.mybatis.easylist.list.base.annotation.SearchItem;
import cn.xyz.io.admin.auth.api.base.dto.PageQueryDTO;

@SuppressWarnings("serial")
public class AdmUserQueryDTO extends PageQueryDTO {

    @SearchItem(value = "ADM_USER.USER_ID", searchType = SearchType.NUMBER_EQUAL)
    private Long userIdEq;

    @SearchItem(value = "ADM_USER.LOGINNAME", searchType = SearchType.TEXT_EQUAL)
    private String loginnameEq;

    @SearchItem(value = "ADM_USER.MOBILE", searchType = SearchType.TEXT_EQUAL)
    private String mobileEq;

    @SearchItem(value = "ADM_USER.EMAIL", searchType = SearchType.TEXT_EQUAL)
    private String emailEq;

    @SearchItem(value = "ADM_USER.PASSWORD", searchType = SearchType.TEXT_EQUAL)
    private String passwordEq;

    @SearchItem(value = "ADM_USER.STATUS", searchType = SearchType.NUMBER_EQUAL)
    private Integer statusEq;

    @SearchItem(value = "ADM_USER.NAME", searchType = SearchType.TEXT_LIKE)
    private String nameLike;

    @SearchItem(value = "ADM_USER.WNO", searchType = SearchType.TEXT_EQUAL)
    private String wnoEq;

    @SearchItem(value = "ADM_USER.WNO", searchType = SearchType.TEXT_LIKE)
    private String wnoLike;

    @SearchItem(value = "ADM_USER.UPDATER_NAME", searchType = SearchType.TEXT_LIKE)
    private String modifyNameLike;

    @SearchItem(value = "ADM_USER.UPDATE_TIME", searchType = SearchType.DATE_GT)
    private Date modifyTimeGt;

    @SearchItem(value = "ADM_USER.UPDATE_TIME", searchType = SearchType.DATE_LT)
    private Date modifyTimeLt;

    @SearchItem(value = "ADM_ORGANIZE_X_ADM_USER.ORGANIZE_ID", searchType = SearchType.NUMBER_EQUAL)
    private Long organizeIdEq;

    public Long getUserIdEq() {
        return userIdEq;
    }

    public void setUserIdEq(Long userIdEq) {
        this.userIdEq = userIdEq;
    }

    public String getLoginnameEq() {
        return loginnameEq;
    }

    public void setLoginnameEq(String loginnameEq) {
        this.loginnameEq = loginnameEq;
    }

    public String getMobileEq() {
        return mobileEq;
    }

    public void setMobileEq(String mobileEq) {
        this.mobileEq = mobileEq;
    }

    public String getEmailEq() {
        return emailEq;
    }

    public void setEmailEq(String emailEq) {
        this.emailEq = emailEq;
    }

    public String getPasswordEq() {
        return passwordEq;
    }

    public void setPasswordEq(String passwordEq) {
        this.passwordEq = passwordEq;
    }

    public Integer getStatusEq() {
        return statusEq;
    }

    public void setStatusEq(Integer statusEq) {
        this.statusEq = statusEq;
    }

    public String getNameLike() {
        return nameLike;
    }

    public void setNameLike(String nameLike) {
        this.nameLike = nameLike;
    }

    public String getWnoEq() {
        return wnoEq;
    }

    public void setWnoEq(String wnoEq) {
        this.wnoEq = wnoEq;
    }

    public String getWnoLike() {
        return wnoLike;
    }

    public void setWnoLike(String wnoLike) {
        this.wnoLike = wnoLike;
    }

    public String getModifyNameLike() {
        return modifyNameLike;
    }

    public void setModifyNameLike(String modifyNameLike) {
        this.modifyNameLike = modifyNameLike;
    }

    public Date getModifyTimeGt() {
        return modifyTimeGt;
    }

    public void setModifyTimeGt(Date modifyTimeGt) {
        this.modifyTimeGt = modifyTimeGt;
    }

    public Date getModifyTimeLt() {
        return modifyTimeLt;
    }

    public void setModifyTimeLt(Date modifyTimeLt) {
        this.modifyTimeLt = modifyTimeLt;
    }

    public Long getOrganizeIdEq() {
        return organizeIdEq;
    }

    public void setOrganizeIdEq(Long organizeIdEq) {
        this.organizeIdEq = organizeIdEq;
    }
}
