package cn.xyz.medusa.client.entity;

import cn.xyz.io.admin.auth.api.dto.FrontAdmUserDTO;

/**
 * <pre>
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年8月8日 下午1:31:58
 * 
 */

public class SpaLoginInfo {

    private Boolean isLogin;

    private String successUrl;

    private FrontAdmUserDTO userDTO;

    public Boolean getIsLogin() {
        return isLogin;
    }

    public void setIsLogin(Boolean isLogin) {
        this.isLogin = isLogin;
    }

    public String getSuccessUrl() {
        return successUrl;
    }

    public void setSuccessUrl(String successUrl) {
        this.successUrl = successUrl;
    }

    public FrontAdmUserDTO getUserDTO() {
        return userDTO;
    }

    public void setUserDTO(FrontAdmUserDTO userDTO) {
        this.userDTO = userDTO;
    }

}
