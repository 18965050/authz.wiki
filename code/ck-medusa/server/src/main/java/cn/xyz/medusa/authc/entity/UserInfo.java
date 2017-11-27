package cn.xyz.medusa.authc.entity;

import java.io.Serializable;

import cn.xyz.io.admin.auth.api.dto.AdmUserDTO;
import cn.xyz.medusa.authc.AuthUtils;
import org.apache.commons.lang3.StringUtils;

/**
 * 用户信息，用户用户登录后存放于Session，并同步<br/>
 * 该用户信息，通过 AuthUtils 类静态方法可随时取到
 *
 * @see AuthUtils#getCurrentUser()
 */
public class UserInfo implements Serializable {

    private static final long serialVersionUID = 3215939076900231794L;

    private Long id;

    /**
     * 显示名称
     */
    private String name;

    private String loginName;

    public UserInfo(Long id, String name, String loginName) {
        this.id = id;
        this.name = name;
        this.loginName = loginName;
    }

    public UserInfo() {
    }

    public UserInfo(AdmUserDTO userDTO) {
        this.id = userDTO.getUserId();
        this.loginName = userDTO.getLoginname();
        // 有昵称则显示昵称，无昵称用唯一登录名
        if (StringUtils.isNotBlank(userDTO.getName())) {
            this.name = userDTO.getName();
        } else {
            this.name = this.loginName;
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLoginName() {
        return loginName;
    }

    public void setLoginName(String loginName) {
        this.loginName = loginName;
    }

    @Override
    public String toString() {
        return "UserInfo{" + "id=" + id + ", name='" + name + '\'' + ", loginName='" + loginName + '\'' + '}';
    }
}
