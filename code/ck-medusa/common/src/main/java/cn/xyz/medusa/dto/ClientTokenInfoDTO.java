package cn.xyz.medusa.dto;

import java.util.Date;

/**
 * TODO: 实体中具体参数待定 ClientTokenInfoDTO 中含有登录信息
 * @author zhangpeng0913
 * @date 2017/5/16.
 */
@SuppressWarnings("serial")
public class ClientTokenInfoDTO extends CommonTokenInfoDTO {

    // server认证通过后重定向到client的url
    private String callbackUrl;

    // 请求认证时间
    private Date requestTime;

    public String getCallbackUrl() {
        return callbackUrl;
    }

    public void setCallbackUrl(String callbackUrl) {
        this.callbackUrl = callbackUrl;
    }

    public Date getRequestTime() {
        return requestTime;
    }

    public void setRequestTime(Date requestTime) {
        this.requestTime = requestTime;
    }

    @Override
    public String toString() {
        return "ClientTokenInfoDTO{" + "appId='" + appId + '\'' + ", url='" + url + '\'' + ", authUrl='" + callbackUrl
                + '\'' + ", requestTime=" + requestTime + '}';
    }
}
