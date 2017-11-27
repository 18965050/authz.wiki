package cn.xyz.medusa.authc.entity;

import org.apache.shiro.authc.HostAuthenticationToken;
import org.apache.shiro.authc.RememberMeAuthenticationToken;

/**
 * KEY 用户名 密码 Token
 */
public class WithPasswordToken implements HostAuthenticationToken, RememberMeAuthenticationToken {

    private static final long serialVersionUID = -6785932617572337980L;
    /**
     * The username
     */
    private String username;

    /**
     * The password
     */
    private String password;

    /**
     * Whether or not 'rememberMe' should be enabled for the corresponding login attempt; default is <code>false</code>
     */
    private boolean rememberMe = false;

    /**
     * The location from where the login attempt occurs, or <code>null</code> if not known or explicitly omitted.
     */
    private String host;

    private String dynamickey;

    private Integer authLevel;

    public WithPasswordToken() {
    }

    public WithPasswordToken(String username, String password, boolean rememberMe, String host, String dynamickey,
            Integer authLevel) {
        this.username = username;
        this.password = password;
        this.rememberMe = rememberMe;
        this.host = host;
        this.dynamickey = dynamickey;
        this.authLevel = authLevel;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    @Override
    public boolean isRememberMe() {
        return rememberMe;
    }

    public void setRememberMe(boolean rememberMe) {
        this.rememberMe = rememberMe;
    }

    @Override
    public String getHost() {
        return host;
    }

    public void setHost(String host) {
        this.host = host;
    }

    public String getDynamickey() {
        return dynamickey;
    }

    public void setDynamickey(String dynamickey) {
        this.dynamickey = dynamickey;
    }

    public Integer getAuthLevel() {
        return authLevel;
    }

    public void setAuthLevel(Integer authLevel) {
        this.authLevel = authLevel;
    }

    @Override
    public Object getPrincipal() {
        return getUsername();
    }

    @Override
    public Object getCredentials() {
        return getPassword();
    }

    @Override
    public String toString() {
        return "WithPasswordToken{" + "username='" + username + '\'' + ", rememberMe=" + rememberMe + ", host='" + host
                + '\'' + ", dynamickey='" + dynamickey + '\'' + '}';
    }
}
