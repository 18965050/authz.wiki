package cn.xyz.medusa.client.entity;

import cn.xyz.io.admin.auth.api.dto.FrontAdmUserDTO;

/**
 * <pre>
 * Spa获取用户信息实例
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年7月27日 上午9:39:46
 * 
 */

public class SpaGetUserInfo {

    private Boolean isLogin;

    private SpaRqServer rqServer;

    private String getServerTicketUrl;

    private FrontAdmUserDTO userDTO;

    public Boolean getIsLogin() {
        return isLogin;
    }

    public void setIsLogin(Boolean isLogin) {
        this.isLogin = isLogin;
    }

    public SpaRqServer getRqServer() {
        return rqServer;
    }

    public void setRqServer(SpaRqServer rqServer) {
        this.rqServer = rqServer;
    }

    public String getGetServerTicketUrl() {
        return getServerTicketUrl;
    }

    public void setGetServerTicketUrl(String getServerTicketUrl) {
        this.getServerTicketUrl = getServerTicketUrl;
    }

    public FrontAdmUserDTO getUserDTO() {
        return userDTO;
    }

    public void setUserDTO(FrontAdmUserDTO userDTO) {
        this.userDTO = userDTO;
    }

}
