package cn.xyz.io.admin.auth.api.dto;

import java.util.Set;

/**
 * <pre>
 * 给前端使用的UserDTO
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年8月25日 上午9:17:40
 * 
 */
@SuppressWarnings("serial")
public class FrontAdmUserDTO extends AdmUserDTO {

    private AdmOrganizeDTO organDTO;

    private Set<FrontAdm2RoleDTO> roleDTOs;

    private Set<Adm2MenuDTO> menuDTOs;

    public AdmOrganizeDTO getOrganDTO() {
        return organDTO;
    }

    public void setOrganDTO(AdmOrganizeDTO organDTO) {
        this.organDTO = organDTO;
    }

    public Set<FrontAdm2RoleDTO> getRoleDTOs() {
        return roleDTOs;
    }

    public void setRoleDTOs(Set<FrontAdm2RoleDTO> roleDTOs) {
        this.roleDTOs = roleDTOs;
    }

    public Set<Adm2MenuDTO> getMenuDTOs() {
        return menuDTOs;
    }

    public void setMenuDTOs(Set<Adm2MenuDTO> menuDTOs) {
        this.menuDTOs = menuDTOs;
    }

}
