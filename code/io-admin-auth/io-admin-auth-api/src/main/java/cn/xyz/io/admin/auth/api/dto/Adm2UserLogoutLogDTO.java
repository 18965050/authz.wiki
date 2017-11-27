package cn.xyz.io.admin.auth.api.dto;

import java.util.Date;

import cn.xyz.io.admin.auth.api.base.dto.AuditDTO;

@SuppressWarnings("serial")
public class Adm2UserLogoutLogDTO extends AuditDTO {

    private Long logoutLogId;

    private Long userId;

    private String gsId;

    private Date logoutTime;

    private Integer logoutType;

    private Integer logoutResult;

    private Integer fromApp;

    private String fromUrl;

    private String fromIp;

    private String extend;

    public Long getLogoutLogId() {
        return logoutLogId;
    }

    public void setLogoutLogId(Long logoutLogId) {
        this.logoutLogId = logoutLogId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getFromIp() {
        return fromIp;
    }

    public void setFromIp(String fromIp) {
        this.fromIp = fromIp;
    }

    public String getGsId() {
        return gsId;
    }

    public void setGsId(String gsId) {
        this.gsId = gsId;
    }

    public Date getLogoutTime() {
        return logoutTime;
    }

    public void setLogoutTime(Date logoutTime) {
        this.logoutTime = logoutTime;
    }

    public Integer getLogoutType() {
        return logoutType;
    }

    public void setLogoutType(Integer logoutType) {
        this.logoutType = logoutType;
    }

    public Integer getLogoutResult() {
        return logoutResult;
    }

    public void setLogoutResult(Integer logoutResult) {
        this.logoutResult = logoutResult;
    }

    public Integer getFromApp() {
        return fromApp;
    }

    public void setFromApp(Integer fromApp) {
        this.fromApp = fromApp;
    }

    public String getFromUrl() {
        return fromUrl;
    }

    public void setFromUrl(String fromUrl) {
        this.fromUrl = fromUrl;
    }

    public String getExtend() {
        return extend;
    }

    public void setExtend(String extend) {
        this.extend = extend;
    }
}
