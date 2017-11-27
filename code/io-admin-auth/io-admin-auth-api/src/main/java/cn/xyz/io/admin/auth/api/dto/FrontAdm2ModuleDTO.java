package cn.xyz.io.admin.auth.api.dto;

import java.util.HashSet;
import java.util.Set;
import java.util.TreeSet;

/**
 * <pre>
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年9月4日 下午5:16:25
 * 
 */
@SuppressWarnings("serial")
public class FrontAdm2ModuleDTO extends Adm2ModuleDTO {

    private Set<Adm2PermissionDTO> permDTOs = new HashSet<Adm2PermissionDTO>();

    private Set<FrontAdm2ModuleDTO> childrenFrontModuleDTOs = new TreeSet<FrontAdm2ModuleDTO>();

    public void addChildFrontModuleDTO(FrontAdm2ModuleDTO child) {
        this.childrenFrontModuleDTOs.add(child);
    }

    public Set<FrontAdm2ModuleDTO> getChildrenFrontModuleDTOs() {
        return childrenFrontModuleDTOs;
    }

    public void addChildrenFrontModuleDTOs(Set<FrontAdm2ModuleDTO> children) {
        this.childrenFrontModuleDTOs.addAll(children);
    }

    public void addPermDTO(Adm2PermissionDTO permDTO) {
        this.permDTOs.add(permDTO);
    }

    public Set<Adm2PermissionDTO> getPermDTOs() {
        return permDTOs;
    }

}
