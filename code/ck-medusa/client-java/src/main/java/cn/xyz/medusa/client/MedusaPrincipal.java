package cn.xyz.medusa.client;

import java.io.Serializable;

/**
 * <pre>
 * 认证后的Principal
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年5月31日 下午3:37:39
 * 
 */

@SuppressWarnings("serial")
public class MedusaPrincipal implements Serializable {

    private String gsId;

    private Long userId;

    private String loginName;

    private String password;

    private String name;

    private String wno;

    private String email;

    private String tel;

    private String mobile;

    private Integer applicationId;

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

    public String getLoginName() {
        return loginName;
    }

    public void setLoginName(String loginName) {
        this.loginName = loginName;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getWno() {
        return wno;
    }

    public void setWno(String wno) {
        this.wno = wno;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTel() {
        return tel;
    }

    public void setTel(String tel) {
        this.tel = tel;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Integer getApplicationId() {
        return applicationId;
    }

    public void setApplicationId(Integer applicationId) {
        this.applicationId = applicationId;
    }

}
