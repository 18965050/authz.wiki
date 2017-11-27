package cn.xyz.io.admin.auth.api.dto;

import java.util.HashSet;
import java.util.Set;

/**
 * <pre>
 * 给前端使用的OrganDTO
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年9月4日 下午7:27:25
 * 
 */
@SuppressWarnings("serial")
public class FrontAdmOrganizeDTO extends AdmOrganizeDTO {

    private Set<FrontAdmOrganizeDTO> childrenFrontOrganDTOs = new HashSet<FrontAdmOrganizeDTO>();

    private Set<AdmUserDTO> userDTOs = new HashSet<AdmUserDTO>();

    public Set<FrontAdmOrganizeDTO> getChildrenFrontOrganDTOs() {
        return childrenFrontOrganDTOs;
    }

    public Set<AdmUserDTO> getUserDTOs() {
        return userDTOs;
    }

    public void addChildFrontOrganDTO(FrontAdmOrganizeDTO child) {
        this.childrenFrontOrganDTOs.add(child);
    }

    public void addChildrenFrontOrganDTOs(Set<FrontAdmOrganizeDTO> children) {
        this.childrenFrontOrganDTOs.addAll(children);
    }

    public void addUserDTO(AdmUserDTO userDTO) {
        this.userDTOs.add(userDTO);
    }

    public void addUserDTOs(Set<AdmUserDTO> userDTOs) {
        this.userDTOs.addAll(userDTOs);
    }

}
