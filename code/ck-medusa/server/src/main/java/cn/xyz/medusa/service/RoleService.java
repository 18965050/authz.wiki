package cn.xyz.medusa.service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springside.modules.nosql.redis.JedisTemplate;
import org.springside.modules.nosql.redis.JedisTemplate.JedisActionNoResult;

import cn.xyz.chaos.mvc.web.api.BaseLogComponent;
import cn.xyz.io.admin.auth.api.Adm2RoleProvider;
import cn.xyz.io.admin.auth.api.AdmOrganizeProvider;
import cn.xyz.io.admin.auth.api.AdmUserProvider;
import cn.xyz.io.admin.auth.api.base.dto.PageListDTO;
import cn.xyz.io.admin.auth.api.constant.AuthConstants;
import cn.xyz.io.admin.auth.api.dto.Adm2ModuleDTO;
import cn.xyz.io.admin.auth.api.dto.Adm2PermissionDTO;
import cn.xyz.io.admin.auth.api.dto.Adm2RoleDTO;
import cn.xyz.io.admin.auth.api.dto.Adm2RoleQueryDTO;
import cn.xyz.io.admin.auth.api.dto.Adm2UserRoleRelateQueryDTO;
import cn.xyz.io.admin.auth.api.dto.AdmOrganizeDTO;
import cn.xyz.io.admin.auth.api.dto.AdmUserDTO;
import cn.xyz.io.admin.auth.api.dto.FrontAdm2ModuleDTO;
import cn.xyz.io.admin.auth.api.dto.FrontAdmOrganizeDTO;
import cn.xyz.io.admin.auth.api.dto.SimpleAdm2UserRoleRelateDTO;
import cn.xyz.medusa.authc.AuthUtils;
import cn.xyz.medusa.constants.MedusaAuthConstants;
import cn.xyz.medusa.orika.MappingUtils;
import cn.xyz.medusa.utils.AuthzCacheUtils;
import cn.xyz.medusa.utils.CollectionUtils;
import cn.xyz.medusa.utils.FrontendAppHelper;
import cn.xyz.medusa.utils.MedusaServerUtils;
import cn.xyz.medusa.utils.StringUtils;
import redis.clients.jedis.Jedis;

/**
 * <pre>
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年8月31日 下午1:27:38
 *
 */
@Service
public class RoleService extends BaseLogComponent {

    @Autowired
    private Adm2RoleProvider roleProvider;

    @Autowired
    private AdmOrganizeProvider organProvider;

    @Autowired
    private JedisTemplate jedisTemplate;

    @Autowired
    private AdmUserProvider userProvider;

    public PageListDTO<Adm2RoleDTO> pageListBySelective(Adm2RoleQueryDTO queryDTO) {
        List<Adm2RoleDTO> roleDTOs = Arrays
                .asList(AuthzCacheUtils.getCachedRoles().values().toArray(new Adm2RoleDTO[0]));

        // 过滤
        roleDTOs = roleDTOs.stream().filter((roleDTO) -> {
            if (null != queryDTO.getRoleIdEq()) {
                return queryDTO.getRoleIdEq().equals(roleDTO.getRoleId());
            }
            return true;
        }).filter((roleDTO) -> {
            if (null != queryDTO.getTypeEq()) {
                return queryDTO.getTypeEq().equals(roleDTO.getType());
            }
            return true;
        }).filter((roleDTO) -> {
            if (StringUtils.isNotBlank(queryDTO.getNameLike())) {
                return Optional.ofNullable(roleDTO.getName()).orElse("").contains(queryDTO.getNameLike());
            }
            return true;
        }).filter((roleDTO) -> {
            if (StringUtils.isNotBlank(queryDTO.getKeyEq())) {
                return Optional.ofNullable(roleDTO.getKey()).orElse("").equals(queryDTO.getKeyEq());
            }
            return true;
        }).filter((roleDTO) -> {
            if (null != queryDTO.getStatusEq()) {
                return queryDTO.getStatusEq().equals(roleDTO.getStatus());
            }
            return true;
        }).filter((roleDTO) -> {
            if (null != queryDTO.getModifyTimeLt()) {
                return queryDTO.getModifyTimeLt().compareTo(roleDTO.getModifyTime()) > 0;
            }
            return true;
        }).filter((roleDTO) -> {
            if (null != queryDTO.getModifyTimeGt()) {
                return queryDTO.getModifyTimeGt().compareTo(roleDTO.getModifyTime()) < 0;
            }
            return true;
        }).collect(Collectors.toList());

        PageListDTO<Adm2RoleDTO> pageListDTO = MedusaServerUtils.getPageListDTOAfterFilter(queryDTO, roleDTOs,
                Adm2RoleDTO.class);

        if (CollectionUtils.isNotEmpty(pageListDTO.getDataList())) {
            this.jedisTemplate.execute(new JedisActionNoResult() {
                @Override
                public void action(Jedis jedis) {
                    pageListDTO.getDataList().forEach((roleDTO) -> {
                        if (null != roleDTO.getModifyId()) {
                            String userJson = jedis.hget(MedusaAuthConstants.CACHE_USER_KEY,
                                    MedusaAuthConstants.CACHE_USER_FIELD_PREFIX + roleDTO.getModifyId());
                            if (StringUtils.isNotBlank(userJson)) {
                                AdmUserDTO userDTO = FrontendAppHelper.fromJson(userJson, AdmUserDTO.class);
                                roleDTO.setModifyName(userDTO.getName());
                            }
                        }
                    });
                }
            });
        }

        return pageListDTO;
    }

    public Long addRole(Adm2RoleDTO roleDTO) {
        roleDTO.setCreateId(AuthUtils.getCurrentUser().getId());
        roleDTO.setModifyId(AuthUtils.getCurrentUser().getId());
        Date now = new Date();
        roleDTO.setCreateTime(now);
        roleDTO.setModifyTime(now);
        return this.roleProvider.saveRole(roleDTO);
    }

    public List<String> additionalRoleCheck(Adm2RoleDTO roleDTO) {
        List<String> errMsgList = new ArrayList<>();
        if (AuthConstants.RoleType.BUILDIN.getCode().equals(roleDTO.getType())) {
            errMsgList.add("不能创建或修改内建角色");
        }
        Map<Long, Adm2RoleDTO> roleDTOMap = AuthzCacheUtils.getCachedRoles();
        if (CollectionUtils.isNotMapEmpty(roleDTOMap)) {
            if (null != roleDTO.getRoleId()) {
                roleDTOMap.remove(roleDTO.getRoleId());
            }
            for (Adm2RoleDTO oneRoleDTO : roleDTOMap.values()) {
                if (roleDTO.getName().equals(oneRoleDTO.getName())) {
                    errMsgList.add("角色名称必须唯一");
                    break;
                }
                if (roleDTO.getKey().equals(oneRoleDTO.getKey())) {
                    errMsgList.add("角色key必须唯一");
                    break;
                }
            }
        }
        return errMsgList;
    }

    public List<String> disableRoleCheck(Adm2RoleDTO roleDTO) {
        List<String> errMsgList = new ArrayList<>();
        if (null == roleDTO || AuthConstants.Status.INVALID_STATUS2.getCode().equals(roleDTO.getStatus())) {
            errMsgList.add("角色不存在或角色状态已为无效状态");
        } else {
            // 判断角色是否绑定用户
            Adm2UserRoleRelateQueryDTO queryDTO = new Adm2UserRoleRelateQueryDTO();
            queryDTO.setRoleIdEq(roleDTO.getRoleId());
            List<SimpleAdm2UserRoleRelateDTO> userRoleRelateDTOs = this.userProvider
                    .queryUserRoleRelationBySelective(queryDTO);
            if (CollectionUtils.isNotEmpty(userRoleRelateDTOs)) {
                errMsgList.add("删除失败，角色已绑定用户");
            }
        }
        return errMsgList;
    }

    public Long updateRole(Adm2RoleDTO roleDTO) {
        roleDTO.setModifyId(AuthUtils.getCurrentUser().getId());
        Date now = new Date();
        roleDTO.setModifyTime(now);
        return this.roleProvider.saveRole(roleDTO);
    }

    public void roleUserRelate(Long roleId, Set<Long> userIds) {
        Long modifier = AuthUtils.getCurrentUser().getId();
        this.roleProvider.roleUserRelate(roleId, userIds, modifier);
    }

    public List<String> rolePermRelateCheck(Long roleId, Set<Long> permIds) {
        List<String> errMsgList = new ArrayList<>();
        Adm2RoleDTO roleDTO = AuthzCacheUtils.getCachedRole(roleId);
        if (null == roleDTO || AuthConstants.RoleType.BUILDIN.getCode().equals(roleDTO.getType())) {
            errMsgList.add("角色不存在或角色不能为内置类型");
        }
        if (CollectionUtils.isNotEmpty(permIds) && permIds.contains(AuthConstants.SUPER_PERM_ID)) {
            errMsgList.add("不能给角色绑定超级管理员的权限");
        }
        return errMsgList;
    }

    public void rolePermRelate(Long roleId, Set<Long> permIds) {
        Long modifier = AuthUtils.getCurrentUser().getId();
        this.roleProvider.rolePermRelate(roleId, permIds, modifier);
    }

    public void batchRolePermRelate(Set<Long> roleIds, Set<Long> permIds) {
        Long modifier = AuthUtils.getCurrentUser().getId();
        this.roleProvider.batchRolePermRelate(roleIds, permIds, modifier);
    }

    public List<String> batchRolePermRelateCheck(Set<Long> roleIds, Set<Long> permIds) {
        List<String> errMsgList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(roleIds)) {
            for (Long roleId : roleIds) {
                Adm2RoleDTO roleDTO = AuthzCacheUtils.getCachedRole(roleId);
                if (null == roleDTO || AuthConstants.RoleType.BUILDIN.getCode().equals(roleDTO.getType())) {
                    errMsgList.add("角色不存在或角色不能为内置类型");
                    break;
                }
            }
        } else {
            errMsgList.add("角色集合不能为空");
        }

        if (CollectionUtils.isNotEmpty(permIds) && permIds.contains(AuthConstants.SUPER_PERM_ID)) {
            errMsgList.add("不能给角色绑定超级管理员的权限");
        }
        return errMsgList;
    }

    public Optional<Adm2RoleDTO> validateRole(Long roleId, String name, String key) {
        Map<Long, Adm2RoleDTO> roles = AuthzCacheUtils.getCachedRoles();
        Optional<Adm2RoleDTO> roleDTO = roles.values().stream().filter(
                role -> (role.getName().equals(name) || role.getKey().equals(key)) && !role.getRoleId().equals(roleId))
                .findFirst();
        return roleDTO;
    }

    public void disableRole(Long roleId) {
        Long modifier = AuthUtils.getCurrentUser().getId();
        this.roleProvider.disableRole(roleId, modifier);
    }

    public void enableRole(Long roleId) {
        Long modifier = AuthUtils.getCurrentUser().getId();
        this.roleProvider.enableRole(roleId, modifier);
    }

    public Set<FrontAdm2ModuleDTO> getValidModulesWithCascade() {
        Collection<Adm2ModuleDTO> moduleDTOs = AuthzCacheUtils.getCachedModules().values();

        Set<Adm2ModuleDTO> validModuleDTOs = Adm2ModuleDTO.tree(moduleDTOs.stream().filter(moduleDTO -> {
            return AuthConstants.Status.VALID_STATUS2.getCode().equals(moduleDTO.getStatus());
        }).collect(Collectors.toSet()));

        return convertModuleDTO2FrontModuleDTORecursive(validModuleDTOs);
    }

    private Set<FrontAdm2ModuleDTO> convertModuleDTO2FrontModuleDTORecursive(Set<Adm2ModuleDTO> moduleDTOs) {
        Set<FrontAdm2ModuleDTO> frontModuleDTOs = new TreeSet<>();
        if (CollectionUtils.isNotEmpty(moduleDTOs)) {
            moduleDTOs.forEach((moduleDTO) -> {
                FrontAdm2ModuleDTO frontModuleDTO = MappingUtils.beanConvert(moduleDTO, FrontAdm2ModuleDTO.class);
                // 此数据不需要返回,清除
                frontModuleDTO.getChildrenModuleDTOs().clear();
                Collection<Adm2PermissionDTO> permDTOs = AuthzCacheUtils.getCachedPermissions().values();
                if (CollectionUtils.isNotEmpty(permDTOs)) {
                    permDTOs.forEach((permDTO) -> {
                        if (!AuthConstants.SUPER_PERM_ID.equals(permDTO.getPermissionId()) /* 屏蔽掉超级管理员的权限 */
                                && frontModuleDTO.getModuleId().equals(permDTO.getModuleId())
                                && AuthConstants.Status.VALID_STATUS2.getCode()
                                        .equals(permDTO.getStatus()) /* 过滤出有效的权限 */) {
                            frontModuleDTO.addPermDTO(permDTO);
                        }
                    });
                }
                frontModuleDTOs.add(frontModuleDTO);
                if (CollectionUtils.isNotEmpty(moduleDTO.getChildrenModuleDTOs())) {
                    frontModuleDTO.addChildrenFrontModuleDTOs(
                            convertModuleDTO2FrontModuleDTORecursive(moduleDTO.getChildrenModuleDTOs()));
                }
            });
        }
        return frontModuleDTOs;
    }

    public Set<FrontAdmOrganizeDTO> getValidOrgansWithCascade() {
        Collection<AdmOrganizeDTO> organDTOs = AuthzCacheUtils.getCachedOrgans().values();

        Set<AdmOrganizeDTO> validOrganDTOs = AdmOrganizeDTO.tree(organDTOs.stream().filter(organDTO -> {
            return AuthConstants.Status.VALID_STATUS1.getCode().equals(organDTO.getStatus());
        }).collect(Collectors.toSet()));

        return convertOrganDTO2FrontOrganDTORecursive(validOrganDTOs);
    }

    private Set<FrontAdmOrganizeDTO> convertOrganDTO2FrontOrganDTORecursive(Set<AdmOrganizeDTO> organDTOs) {
        Set<FrontAdmOrganizeDTO> frontOrganDTOs = new HashSet<>();
        if (CollectionUtils.isNotEmpty(organDTOs)) {
            organDTOs.forEach((organDTO) -> {
                FrontAdmOrganizeDTO frontOrganDTO = MappingUtils.beanConvert(organDTO, FrontAdmOrganizeDTO.class);
                // 此数据不需要返回,清除
                frontOrganDTO.getChildrenOrganDTOs().clear();
                // 模块对应的用户不能从缓存中获取,因为缓存中的用户不是全部用户数据
                frontOrganDTO.addUserDTOs(organProvider.queryValidUserDTOsByOrganId(organDTO.getOrganizeId()));
                frontOrganDTOs.add(frontOrganDTO);
                if (CollectionUtils.isNotEmpty(organDTO.getChildrenOrganDTOs())) {
                    frontOrganDTO.addChildrenFrontOrganDTOs(
                            convertOrganDTO2FrontOrganDTORecursive(organDTO.getChildrenOrganDTOs()));
                }
            });
        }
        return frontOrganDTOs;
    }

    public Set<Long> getRolePerms(Long roleId) {
        Adm2RoleDTO roleDTO = AuthzCacheUtils.getCachedRole(roleId);
        return roleDTO.getPermissionIds();
    }

    public Set<Long> getRoleUsers(Long roleId) {
        Set<Long> userIds = new HashSet<>();
        Optional<Set<AdmUserDTO>> userDTOOptional = Optional
                .ofNullable(this.roleProvider.queryUserDTOsByRoleId(roleId));
        userDTOOptional.ifPresent((userDTOs) -> {
            for (AdmUserDTO userDTO : userDTOs) {
                userIds.add(userDTO.getUserId());
            }
        });
        return userIds;
    }

}
