package cn.xyz.io.admin.auth.api.dto;

import java.util.Set;

/**
 * <pre>
 * 给前端使用的RoleDTO
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年8月25日 上午9:54:58
 * 
 */
@SuppressWarnings("serial")
public class FrontAdm2RoleDTO extends Adm2RoleDTO {

    // 一个角色对应多个权限
    private Set<FrontAdm2PermissionDTO> permDTOs;

    public Set<FrontAdm2PermissionDTO> getPermDTOs() {
        return permDTOs;
    }

    public void setPermDTOs(Set<FrontAdm2PermissionDTO> permDTOs) {
        this.permDTOs = permDTOs;
    }

}
