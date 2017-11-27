package cn.xyz.medusa.dto;

import java.io.Serializable;

/**
 * <pre>
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年5月18日 下午4:21:39
 *
 */
@SuppressWarnings("serial")
public class CommonTokenInfoDTO implements Serializable {

    // 版本号
    protected Integer version;

    // 业务应用ID
    protected Integer appId;

    // client的referer url
    protected String url;

    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }

    public Integer getAppId() {
        return appId;
    }

    public void setAppId(Integer appId) {
        this.appId = appId;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }
}
