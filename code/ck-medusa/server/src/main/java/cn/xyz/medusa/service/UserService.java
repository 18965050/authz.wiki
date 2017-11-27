package cn.xyz.medusa.service;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import cn.xyz.chaos.common.utils.digest.impl.Md5Digester;
import cn.xyz.io.admin.auth.api.Adm2RoleProvider;
import cn.xyz.io.admin.auth.api.AdmOrganizeProvider;
import cn.xyz.io.admin.auth.api.AdmUserProvider;
import cn.xyz.io.admin.auth.api.base.dto.PageListDTO;
import cn.xyz.io.admin.auth.api.dto.Adm2ModuleDTO;
import cn.xyz.io.admin.auth.api.dto.Adm2RoleDTO;
import cn.xyz.io.admin.auth.api.dto.Adm2RoleQueryDTO;
import cn.xyz.io.admin.auth.api.dto.AdmOrganizeDTO;
import cn.xyz.io.admin.auth.api.dto.AdmOrganizeQueryDTO;
import cn.xyz.io.admin.auth.api.dto.AdmUserDTO;
import cn.xyz.io.admin.auth.api.dto.AdmUserQueryDTO;
import cn.xyz.io.admin.auth.api.dto.FrontAdm2ModuleDTO;
import cn.xyz.io.admin.auth.api.dto.FrontAdm2PermissionDTO;
import cn.xyz.io.admin.auth.api.dto.FrontAdm2RoleDTO;
import cn.xyz.io.admin.auth.api.dto.FrontAdmUserDTO;
import cn.xyz.medusa.authc.AuthUtils;
import cn.xyz.medusa.orika.MappingUtils;
import cn.xyz.medusa.utils.AuthzCacheUtils;
import cn.xyz.medusa.utils.CollectionUtils;
import cn.xyz.medusa.utils.StringUtils;

/**
 * @author zhangpeng0913
 * @date 2017/9/1.
 */
@Service
public class UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserService.class);

    @Autowired
    private AdmUserProvider admUserProvider;

    @Autowired
    private Adm2RoleProvider adm2RoleProvider;

    @Autowired
    private AdmOrganizeProvider admOrganizeProvider;

    @Autowired
    private RoleService roleService;

    public PageListDTO<FrontAdmUserDTO> list(AdmUserQueryDTO queryDTO) {
        PageListDTO<AdmUserDTO> admUserDTOPageListDTO = admUserProvider.pageList(queryDTO);
        return transToFrontAdmUserDTOPageList(admUserDTOPageListDTO);
    }

    private PageListDTO<FrontAdmUserDTO> transToFrontAdmUserDTOPageList(PageListDTO<AdmUserDTO> admUserDTOPageListDTO) {
        PageListDTO<FrontAdmUserDTO> frontAdmUserDTOPageListDTO = new PageListDTO<>();
        frontAdmUserDTOPageListDTO.setDataList(new ArrayList<>());
        frontAdmUserDTOPageListDTO.setTotalCount(admUserDTOPageListDTO.getTotalCount());
        frontAdmUserDTOPageListDTO.setTotalPage(admUserDTOPageListDTO.getTotalPage());
        frontAdmUserDTOPageListDTO.setCurrentPage(admUserDTOPageListDTO.getCurrentPage());

        if (!admUserDTOPageListDTO.isEmpty()) {
            for (AdmUserDTO admUserDTO : admUserDTOPageListDTO.getDataList()) {
                FrontAdmUserDTO frontAdmUserDTO = transToFrontAdmUserDTO(admUserDTO);
                frontAdmUserDTOPageListDTO.getDataList().add(frontAdmUserDTO);
            }
        }
        return frontAdmUserDTOPageListDTO;
    }

    private FrontAdmUserDTO transToFrontAdmUserDTO(AdmUserDTO admUserDTO) {
        FrontAdmUserDTO frontAdmUserDTO = MappingUtils.beanConvert(admUserDTO, FrontAdmUserDTO.class);

        // 填充组织详细信息
        AdmOrganizeQueryDTO organizeQueryDTO = new AdmOrganizeQueryDTO();
        organizeQueryDTO.setOrganizeIdEq(admUserDTO.getOrganizeId());
        AdmOrganizeDTO admOrganizeDTO = admOrganizeProvider.selectByPrimaryKey(admUserDTO.getOrganizeId());
        frontAdmUserDTO.setOrganDTO(admOrganizeDTO);

        // 填充角色详细信息
        Adm2RoleQueryDTO roleQueryDTO = new Adm2RoleQueryDTO();
        if (CollectionUtils.isNotEmpty(admUserDTO.getRoleIds())) {
            Set<FrontAdm2RoleDTO> frontAdm2RoleDTOs = new HashSet<>();
            for (Long roleId : admUserDTO.getRoleIds()) {
                roleQueryDTO.setRoleIdEq(roleId);
                List<Adm2RoleDTO> roleDTOs = adm2RoleProvider.queryBySelective(roleQueryDTO);
                if (CollectionUtils.isNotEmpty(roleDTOs)) {
                    FrontAdm2RoleDTO frontAdm2RoleDTO = MappingUtils.beanConvert(roleDTOs.get(0),
                            FrontAdm2RoleDTO.class);
                    frontAdm2RoleDTOs.add(frontAdm2RoleDTO);
                }
            }
            frontAdmUserDTO.setRoleDTOs(frontAdm2RoleDTOs);
        }
        return frontAdmUserDTO;
    }

    public FrontAdmUserDTO query(Long userId) {
        AdmUserDTO admUserDTO = admUserProvider.queryByUserId(userId);
        return transToFrontAdmUserDTO(admUserDTO);
    }

    public Long save(@RequestBody FrontAdmUserDTO frontAdmUserDTO) {
        AdmUserDTO admUserDTO = MappingUtils.beanConvert(frontAdmUserDTO, AdmUserDTO.class);

        if (null == admUserDTO.getUserId()) {
            admUserDTO.setCreateId(AuthUtils.getCurrentUser().getId());
            admUserDTO.setCreateName(AuthUtils.getCurrentUser().getName());
            admUserDTO.setCreateTime(new Date());
            // 密码存入时要加密
            if (StringUtils.isNotBlank(admUserDTO.getPassword())) {
                Md5Digester md5Digester = new Md5Digester();
                admUserDTO.setPassword(md5Digester.digest(admUserDTO.getPassword()));
            }
        } else {
            admUserDTO.setModifyId(AuthUtils.getCurrentUser().getId());
            admUserDTO.setModifyName(AuthUtils.getCurrentUser().getName());
            admUserDTO.setModifyTime(new Date());
            AdmUserDTO originRecord = admUserProvider.queryByUserId(admUserDTO.getUserId());
            if (null == originRecord) {
                logger.error("要编辑的用户 userId={} 不存在", admUserDTO.getUserId());
                return null;
            }

            if (StringUtils.isNotBlank(admUserDTO.getPassword())) {
                // 如果密码并没有修改，不要重复加密
                if (!admUserDTO.getPassword().equals(originRecord.getPassword())) {
                    // 密码存入时要加密
                    Md5Digester md5Digester = new Md5Digester();
                    admUserDTO.setPassword(md5Digester.digest(admUserDTO.getPassword()));
                }
            }
        }

        Long userId = admUserProvider.saveAdmUser(admUserDTO);

        if (null != frontAdmUserDTO.getOrganizeId()) {
            bindOrganize(userId, frontAdmUserDTO.getOrganizeId());
        }

        if (CollectionUtils.isNotEmpty(frontAdmUserDTO.getRoleDTOs())) {
            Set<Long> roleIds = new HashSet<Long>();
            for (FrontAdm2RoleDTO frontAdm2RoleDTO : frontAdmUserDTO.getRoleDTOs()) {
                roleIds.add(frontAdm2RoleDTO.getRoleId());
            }

            bindRoles(userId, roleIds);
        }
        return userId;
    }

    public Long status(Long userId, Integer status) {
        if (userId == null || status == null) {
            return null;
        }

        AdmUserDTO admUserDTO = new AdmUserDTO();
        admUserDTO.setUserId(userId);
        admUserDTO.setStatus(status);
        admUserDTO.setModifyId(AuthUtils.getCurrentUser().getId());
        admUserDTO.setModifyName(AuthUtils.getCurrentUser().getName());
        admUserDTO.setModifyTime(new Date());
        return admUserProvider.saveAdmUser(admUserDTO);
    }

    public List<Adm2RoleDTO> getRoles(Long userId) {
        return admUserProvider.getRolesByUserId(userId);
    }

    private FrontAdm2ModuleDTO getModule(Long moduleId, Set<FrontAdm2ModuleDTO> moduleDTOs) {
        for (FrontAdm2ModuleDTO item : moduleDTOs) {
            if (item.getModuleId().equals(moduleId)) {
                return item;
            }
        }
        return null;
    }

    public Set<FrontAdm2ModuleDTO> getModulesWithPerms(Long userId) {
        // 查询指定用户的所有角色
        FrontAdmUserDTO admUserDTO = AuthzCacheUtils.getFrontUserDTO(userId);
        Set<FrontAdm2RoleDTO> adm2RoleDTOs = admUserDTO.getRoleDTOs();
        if (CollectionUtils.isEmpty(adm2RoleDTOs)) {
            return null;
        }

        Set<FrontAdm2ModuleDTO> validModuleDTOs = new HashSet<>();

        for (FrontAdm2RoleDTO roleDTO : adm2RoleDTOs) {
            // 查询指定角色的所有权限
            Set<FrontAdm2PermissionDTO> permissionDTOs = roleDTO.getPermDTOs();

            // 遍历权限，将对应模块取出来放到 validModuleDTOs
            for (FrontAdm2PermissionDTO permissionDTO : permissionDTOs) {
                FrontAdm2ModuleDTO adm2ModuleDTO = getModule(permissionDTO.getModuleDTO().getModuleId(),
                        validModuleDTOs);
                if (null == adm2ModuleDTO) {
                    Adm2ModuleDTO module = AuthzCacheUtils.getCachedModule(permissionDTO.getModuleDTO().getModuleId());
                    FrontAdm2ModuleDTO moduleDTO = new FrontAdm2ModuleDTO();
                    moduleDTO.setModuleId(module.getModuleId());
                    moduleDTO.setName(module.getName());
                    moduleDTO.setDescription(module.getDescription());
                    moduleDTO.setParentId(module.getParentId());
                    moduleDTO.setStatus(module.getStatus());
                    moduleDTO.setPower(module.getPower());
                    moduleDTO.setCreateId(module.getCreateId());
                    moduleDTO.setCreateTime(module.getCreateTime());
                    moduleDTO.setModifyId(module.getModifyId());
                    moduleDTO.setModifyTime(module.getModifyTime());
                    moduleDTO.getPermDTOs().add(permissionDTO);
                    validModuleDTOs.add(moduleDTO);
                } else {
                    adm2ModuleDTO.getPermDTOs().add(permissionDTO);
                    validModuleDTOs.add(adm2ModuleDTO);
                }
            }
        }
        return validModuleDTOs;
    }

    public void bindRoles(Long userId, Set<Long> roleIds) {
        Long modifier = AuthUtils.getCurrentUser().getId();
        admUserProvider.saveAdmUserRoleRelate(userId, roleIds, modifier);
    }

    public AdmOrganizeDTO getOrganize(@RequestParam("userId") Long userId) {
        AdmOrganizeDTO admOrganizeDTO = admUserProvider.getOrganizeByUserId(userId);
        return admOrganizeDTO;
    }

    public void bindOrganize(Long userId, Long organizeId) {
        admUserProvider.saveAdmUserOrganizeRelate(userId, organizeId);
    }
}
