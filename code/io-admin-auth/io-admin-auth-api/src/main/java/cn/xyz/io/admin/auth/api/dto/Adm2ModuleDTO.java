package cn.xyz.io.admin.auth.api.dto;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.builder.CompareToBuilder;
import org.apache.commons.lang.builder.EqualsBuilder;
import org.apache.commons.lang.builder.HashCodeBuilder;

import cn.xyz.io.admin.auth.api.base.dto.AuditDTO;

/**
 * <pre>
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年8月21日 上午10:56:14
 * 
 */
@SuppressWarnings("serial")
public class Adm2ModuleDTO extends AuditDTO implements Comparable<Adm2ModuleDTO> {

    private Long moduleId;

    private String name;

    private String description;

    private Long parentId;

    private Integer status;

    private Long power;

    private final Set<Adm2ModuleDTO> childrenModuleDTOs = new TreeSet<Adm2ModuleDTO>();

    public Adm2ModuleDTO clone() {
        Adm2ModuleDTO moduleDTO = new Adm2ModuleDTO();
        moduleDTO.setModuleId(moduleId);
        moduleDTO.setName(name);
        moduleDTO.setDescription(description);
        moduleDTO.setParentId(parentId);
        moduleDTO.setStatus(status);
        moduleDTO.setPower(power);
        moduleDTO.setCreateId(this.getCreateId());
        moduleDTO.setCreateTime(this.getCreateTime());
        moduleDTO.setModifyId(this.getModifyId());
        moduleDTO.setModifyTime(this.getModifyTime());
        return moduleDTO;
    }

    public Long getModuleId() {
        return moduleId;
    }

    public void setModuleId(Long moduleId) {
        this.moduleId = moduleId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Long getParentId() {
        return parentId;
    }

    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public void addChildModuleDTO(Adm2ModuleDTO child) {
        this.childrenModuleDTOs.add(child);
    }

    public Set<Adm2ModuleDTO> getChildrenModuleDTOs() {
        return childrenModuleDTOs;
    }

    public Long getPower() {
        return power;
    }

    public void setPower(Long power) {
        this.power = power;
    }

    /**
     * 组织成树形结构
     * @param moduleDTOs
     * @return
     */
    public static Set<Adm2ModuleDTO> tree(Set<Adm2ModuleDTO> moduleDTOs) {
        Set<Adm2ModuleDTO> treeModuleDTOs = new TreeSet<Adm2ModuleDTO>();
        if (CollectionUtils.isNotEmpty(moduleDTOs)) {
            Map<Long, Adm2ModuleDTO> map = new HashMap<Long, Adm2ModuleDTO>();
            for (Adm2ModuleDTO moduleDTO : moduleDTOs) {
                map.put(moduleDTO.getModuleId(), moduleDTO.clone());
            }
            for (Adm2ModuleDTO moduleDTO : map.values()) {
                if (null == moduleDTO.getParentId()) {
                    treeModuleDTOs.add(moduleDTO);
                } else {
                    Adm2ModuleDTO parentModuleDTO = map.get(moduleDTO.getParentId());
                    if (null != parentModuleDTO) {
                        parentModuleDTO.addChildModuleDTO(moduleDTO);
                    }
                }
            }
        }
        return treeModuleDTOs;
    }

    @Override
    public boolean equals(Object obj) {
        boolean equals = false;
        if (obj != null && obj instanceof FrontAdm2ModuleDTO) {
            FrontAdm2ModuleDTO moduleDTO = (FrontAdm2ModuleDTO) obj;
            equals = (new EqualsBuilder().append(moduleId, moduleDTO.getModuleId())).isEquals();
        }
        return equals;
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37).append(moduleId).toHashCode();
    }

    @Override
    public int compareTo(Adm2ModuleDTO otherModuleDTO) {
        return new CompareToBuilder().append(power, otherModuleDTO.getPower())
                .append(moduleId, otherModuleDTO.getPower()).toComparison();
    }

}
