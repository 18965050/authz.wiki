package cn.xyz.io.admin.auth.api.dto;

import java.lang.reflect.Field;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Set;

import org.apache.commons.lang.builder.EqualsBuilder;
import org.apache.commons.lang.builder.HashCodeBuilder;

import cn.xyz.io.admin.auth.api.base.dto.AuditDTO;

/**
 * <pre>
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年8月3日 下午1:19:08
 *
 */
@SuppressWarnings("serial")
public class AdmUserDTO extends AuditDTO {

    private Long userId;

    private String loginname;

    private String password;

    // 动态密码
    private String dynamickey;

    private String name;

    private String wno;

    private String email;

    private String tel;

    private Integer authLevel;

    private Integer status;

    private Long parentId;

    private String bak;

    private String mobile;

    private Integer applicationId;

    // 一个用户只能属于一个组织
    private Long organizeId;

    // 一个用户可以有多个角色
    private Set<Long> roleIds;

    // 一个用户可以有多个菜单
    private Set<Long> menuIds;

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getLoginname() {
        return loginname;
    }

    public void setLoginname(String loginname) {
        this.loginname = loginname;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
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

    public Integer getAuthLevel() {
        return authLevel;
    }

    public void setAuthLevel(Integer authLevel) {
        this.authLevel = authLevel;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Long getParentId() {
        return parentId;
    }

    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }

    public String getBak() {
        return bak;
    }

    public void setBak(String bak) {
        this.bak = bak;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public Integer getApplicationId() {
        return applicationId;
    }

    public void setApplicationId(Integer applicationId) {
        this.applicationId = applicationId;
    }

    public Long getOrganizeId() {
        return organizeId;
    }

    public void setOrganizeId(Long organizeId) {
        this.organizeId = organizeId;
    }

    public Set<Long> getRoleIds() {
        return roleIds;
    }

    public void setRoleIds(Set<Long> roleIds) {
        this.roleIds = roleIds;
    }

    public Set<Long> getMenuIds() {
        return menuIds;
    }

    public void setMenuIds(Set<Long> menuIds) {
        this.menuIds = menuIds;
    }

    public String getDynamickey() {
        return dynamickey;
    }

    public void setDynamickey(String dynamickey) {
        this.dynamickey = dynamickey;
    }

    @Override
    public boolean equals(Object obj) {
        boolean equals = false;
        if (obj != null && obj instanceof AdmUserDTO) {
            AdmUserDTO userDTO = (AdmUserDTO) obj;
            equals = (new EqualsBuilder().append(userId, userDTO.getUserId())).isEquals();
        }
        return equals;
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37).append(userId).toHashCode();
    }

    public String toString() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        StringBuffer sb = new StringBuffer();
        Field[] farr = this.getClass().getDeclaredFields();
        for (Field field : farr) {
            try {
                field.setAccessible(true);
                sb.append(field.getName());
                sb.append(":");
                if (field.get(this) instanceof Date) {
                    // 日期的处理
                    sb.append(sdf.format(field.get(this)));
                } else {
                    sb.append(field.get(this));
                }
                sb.append(", ");
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        sb.append(super.toString());
        return sb.toString();
    }
}
