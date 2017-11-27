package cn.xyz.medusa.mq;

import java.io.Serializable;

/**
 * <pre>
 * 登出消息
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年9月12日 下午3:05:06
 * 
 */
@SuppressWarnings("serial")
public class LogoutMsg implements Serializable {

    // gsId,维护server和client的session用
    private String gsId;

    // 用户ID
    private Long userId;

    // 应用ID
    private Integer appId;

    // 应用名称
    private String appName;

    // 应用IP
    private String appIp;

    // 应用URL
    private String appUrl;

    // 登出类型
    private Integer logoutType;

    public String getGsId() {
        return gsId;
    }

    public void setGsId(String gsId) {
        this.gsId = gsId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Integer getAppId() {
        return appId;
    }

    public void setAppId(Integer appId) {
        this.appId = appId;
    }

    public String getAppName() {
        return appName;
    }

    public void setAppName(String appName) {
        this.appName = appName;
    }

    public String getAppIp() {
        return appIp;
    }

    public void setAppIp(String appIp) {
        this.appIp = appIp;
    }

    public String getAppUrl() {
        return appUrl;
    }

    public void setAppUrl(String appUrl) {
        this.appUrl = appUrl;
    }

    public Integer getLogoutType() {
        return logoutType;
    }

    public void setLogoutType(Integer logoutType) {
        this.logoutType = logoutType;
    }

}
