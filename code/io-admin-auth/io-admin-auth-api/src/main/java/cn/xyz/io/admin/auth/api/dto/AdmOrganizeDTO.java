package cn.xyz.io.admin.auth.api.dto;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.apache.commons.collections.CollectionUtils;

import cn.xyz.io.admin.auth.api.base.dto.AuditDTO;

/**
 * <pre>
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年8月3日 下午1:22:45
 * 
 */
@SuppressWarnings("serial")
public class AdmOrganizeDTO extends AuditDTO {

    private Long organizeId;

    private String name;

    private String description;

    private Integer status;

    private Integer type;

    private Long parentId;

    private final Set<AdmOrganizeDTO> childrenOrganDTOs = new HashSet<AdmOrganizeDTO>();

    public AdmOrganizeDTO clone() {
        AdmOrganizeDTO organDTO = new AdmOrganizeDTO();
        organDTO.setOrganizeId(organizeId);
        organDTO.setName(name);
        organDTO.setDescription(description);
        organDTO.setStatus(status);
        organDTO.setType(type);
        organDTO.setParentId(parentId);
        organDTO.setCreateId(this.getCreateId());
        organDTO.setCreateTime(this.getCreateTime());
        organDTO.setModifyId(this.getModifyId());
        organDTO.setModifyTime(this.getModifyTime());
        return organDTO;
    }

    public Long getOrganizeId() {
        return organizeId;
    }

    public void setOrganizeId(Long organizeId) {
        this.organizeId = organizeId;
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

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public Long getParentId() {
        return parentId;
    }

    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }

    public void addChildOrganDTO(AdmOrganizeDTO child) {
        this.childrenOrganDTOs.add(child);
    }

    public Set<AdmOrganizeDTO> getChildrenOrganDTOs() {
        return childrenOrganDTOs;
    }

    /**
     * 组织成树形结构
     * @param moduleDTOs
     * @return
     */
    public static Set<AdmOrganizeDTO> tree(Set<AdmOrganizeDTO> organDTOs) {
        Set<AdmOrganizeDTO> treeOrganDTOs = new HashSet<AdmOrganizeDTO>();
        if (CollectionUtils.isNotEmpty(organDTOs)) {
            Map<Long, AdmOrganizeDTO> map = new HashMap<Long, AdmOrganizeDTO>();
            for (AdmOrganizeDTO organDTO : organDTOs) {
                map.put(organDTO.getOrganizeId(), organDTO.clone());
            }
            for (AdmOrganizeDTO organDTO : map.values()) {
                if (-1/* 组织表中-1表示根节点 */ == organDTO.getParentId()) {
                    treeOrganDTOs.add(organDTO);
                } else {
                    AdmOrganizeDTO parentOrganDTO = map.get(organDTO.getParentId());
                    if (null != parentOrganDTO) {
                        parentOrganDTO.addChildOrganDTO(organDTO);
                    }
                }
            }
        }
        return treeOrganDTOs;
    }

}
