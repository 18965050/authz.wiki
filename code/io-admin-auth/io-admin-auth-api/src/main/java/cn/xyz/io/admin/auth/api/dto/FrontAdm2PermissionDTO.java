package cn.xyz.io.admin.auth.api.dto;

/**
 * <pre>
 * 给前端使用的PermissionDTO
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年8月25日 上午9:50:51
 * 
 */
@SuppressWarnings("serial")
public class FrontAdm2PermissionDTO extends Adm2PermissionDTO {

    private Adm2ModuleDTO moduleDTO;

    public Adm2ModuleDTO getModuleDTO() {
        return moduleDTO;
    }

    public void setModuleDTO(Adm2ModuleDTO moduleDTO) {
        this.moduleDTO = moduleDTO;
    }

}
