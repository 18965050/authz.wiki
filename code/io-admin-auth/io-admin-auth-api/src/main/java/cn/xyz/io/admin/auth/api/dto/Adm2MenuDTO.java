package cn.xyz.io.admin.auth.api.dto;

import java.util.Arrays;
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
 * @date 2017年8月3日 下午1:27:25
 *
 */
@SuppressWarnings("serial")
public class Adm2MenuDTO extends AuditDTO implements Comparable<Adm2MenuDTO> {

    private Long menuId;

    private Long parentId;

    /*
     * 0：普通菜单项 Item（默认选择）、1：子菜单 SubMenu（可以折叠 children的菜单项）、 2：菜单分组 ItemGroup、3：分割线 Divider
     */
    private Integer type;

    private String menuGroup;

    private String key;

    private String title;

    private String icon;

    private String description;

    private String url;

    private String permsExps;

    private Long power;

    private Integer status;

    private String extend;

    private final Set<Adm2MenuDTO> children = new TreeSet<Adm2MenuDTO>();

    // TODO:当参数构造函数删除时, 此默认构造函数也需要删除
    public Adm2MenuDTO() {

    }

    public Adm2MenuDTO clone() {
        Adm2MenuDTO menuDTO = new Adm2MenuDTO();
        menuDTO.setMenuId(menuId);
        menuDTO.setParentId(parentId);
        menuDTO.setType(type);
        menuDTO.setMenuGroup(menuGroup);
        menuDTO.setKey(key);
        menuDTO.setTitle(title);
        menuDTO.setIcon(icon);
        menuDTO.setDescription(description);
        menuDTO.setUrl(url);
        menuDTO.setPermsExps(permsExps);
        menuDTO.setUrl(url);
        menuDTO.setStatus(status);
        menuDTO.setExtend(extend);
        menuDTO.setCreateId(this.getCreateId());
        menuDTO.setCreateTime(this.getCreateTime());
        menuDTO.setModifyId(this.getModifyId());
        menuDTO.setModifyTime(this.getModifyTime());
        return menuDTO;
    }

    // TODO: 后面需要删除
    public Adm2MenuDTO(String key, String title, String icon, Integer type, String url) {
        this.key = key;
        this.title = title;
        this.icon = icon;
        this.type = type;
        this.url = url;
    }

    public Long getMenuId() {
        return menuId;
    }

    public void setMenuId(Long menuId) {
        this.menuId = menuId;
    }

    public Long getParentId() {
        return parentId;
    }

    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public String getMenuGroup() {
        return menuGroup;
    }

    public void setMenuGroup(String menuGroup) {
        this.menuGroup = menuGroup;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getPermsExps() {
        return permsExps;
    }

    public void setPermsExps(String permsExps) {
        this.permsExps = permsExps;
    }

    public Long getPower() {
        return power;
    }

    public void setPower(Long power) {
        this.power = power;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getExtend() {
        return extend;
    }

    public void setExtend(String extend) {
        this.extend = extend;
    }

    public Set<Adm2MenuDTO> getChildren() {
        return children;
    }

    public void addChild(Adm2MenuDTO child) {
        this.children.add(child);
    }

    public void addChildren(Set<Adm2MenuDTO> children) {
        this.children.addAll(children);
    }

    public void addChildren(Adm2MenuDTO[] children) {
        this.children.addAll(Arrays.asList(children));
    }

    /**
     * 组织成树形结构
     * @param menuDTOs
     * @return
     */
    public static Set<Adm2MenuDTO> tree(Set<Adm2MenuDTO> menuDTOs) {
        Set<Adm2MenuDTO> treeMenuDTOs = new TreeSet<Adm2MenuDTO>();
        if (CollectionUtils.isNotEmpty(menuDTOs)) {
            Map<Long, Adm2MenuDTO> map = new HashMap<Long, Adm2MenuDTO>();
            for (Adm2MenuDTO menuDTO : menuDTOs) {
                map.put(menuDTO.getMenuId(), menuDTO.clone());
            }
            for (Adm2MenuDTO menuDTO : map.values()) {
                if (0L == menuDTO.getParentId()) {
                    treeMenuDTOs.add(menuDTO);
                } else {
                    Adm2MenuDTO parentMenuDTO = map.get(menuDTO.getParentId());
                    if (null != parentMenuDTO) {
                        parentMenuDTO.addChild(menuDTO);
                    }
                }
            }
        }
        return treeMenuDTOs;
    }

    @Override
    public boolean equals(Object obj) {
        boolean equals = false;
        if (obj != null && obj instanceof Adm2RoleDTO) {
            Adm2MenuDTO menuDTO = (Adm2MenuDTO) obj;
            equals = (new EqualsBuilder().append(menuId, menuDTO.getMenuId())).isEquals();
        }
        return equals;
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37).append(menuId).toHashCode();
    }

    @Override
    public int compareTo(Adm2MenuDTO otherMenuDTO) {
        return new CompareToBuilder().append(power, otherMenuDTO.getPower()).append(menuId, otherMenuDTO.getMenuId())
                .toComparison();
    }
}
