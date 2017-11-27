package cn.xyz.medusa.web.controller;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.apache.commons.lang3.StringUtils;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import cn.xyz.chaos.mvc.web.api.BaseController;
import cn.xyz.chaos.mvc.web.api.BaseResponseDTO;
import cn.xyz.chaos.validator.ValidEasy;
import cn.xyz.io.admin.auth.api.base.dto.PageListDTO;
import cn.xyz.io.admin.auth.api.constant.AuthConstants;
import cn.xyz.io.admin.auth.api.dto.Adm2RoleDTO;
import cn.xyz.io.admin.auth.api.dto.Adm2RoleQueryDTO;
import cn.xyz.io.admin.auth.api.dto.FrontAdm2ModuleDTO;
import cn.xyz.io.admin.auth.api.dto.FrontAdmOrganizeDTO;
import cn.xyz.medusa.cache.SyncCache;
import cn.xyz.medusa.cache.SyncCache.SyncEntity;
import cn.xyz.medusa.service.RoleService;
import cn.xyz.medusa.utils.AuthzCacheUtils;
import cn.xyz.medusa.utils.CollectionUtils;
import cn.xyz.medusa.web.dvo.RolePermRelateDVO;
import cn.xyz.medusa.web.dvo.RoleUserRelateDVO;

/**
 * <pre>
 * Role Controller
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年8月31日 下午1:26:25
 *
 */
@Controller
@RequestMapping("/role")
@SuppressWarnings("unchecked")
public class RoleController extends BaseController {

    @Autowired
    private RoleService roleService;

    /**
     * 角色列表
     * @param queryDTO
     * @return
     */
    @RequiresPermissions({ "auth:admin:view" })
    @RequestMapping(value = "/role/pageList", method = RequestMethod.GET)
    @ResponseBody
    public BaseResponseDTO<PageListDTO<Adm2RoleDTO>> pageListBySelective(Adm2RoleQueryDTO queryDTO) {
        return this.returnWithSuccess(this.roleService.pageListBySelective(queryDTO));
    }

    /**
     * 添加角色
     * @param roleDTO
     * @param bindingRes
     * @return
     */
    @RequiresPermissions({ "auth:admin" })
    @SyncCache({ SyncEntity.ROLE })
    @RequestMapping(value = "/role/add", method = RequestMethod.POST)
    @ResponseBody
    public BaseResponseDTO<Long> addRole(@ValidEasy @RequestBody Adm2RoleDTO roleDTO, BindingResult bindingRes) {
        if (bindingRes.hasFieldErrors()) {
            return this.returnWithCheckFail(bindingRes.getFieldErrors());
        }
        List<String> errMsgList = this.roleService.additionalRoleCheck(roleDTO);
        if (CollectionUtils.isNotEmpty(errMsgList)) {
            return this.returnWithFail(BaseResponseDTO.DEFAULT_RESPONSE_RESULT.PARAM_CHECK_FAIL.value(), errMsgList);
        }

        return this.returnWithSuccess(this.roleService.addRole(roleDTO));
    }

    /**
     * 修改角色
     * @param roleDTO
     * @param bindingRes
     * @return
     */
    @RequiresPermissions({ "auth:admin" })
    @SyncCache({ SyncEntity.ROLE })
    @RequestMapping(value = "/role/update", method = RequestMethod.POST)
    @ResponseBody
    public BaseResponseDTO<Long> updateRole(@ValidEasy @RequestBody Adm2RoleDTO roleDTO, BindingResult bindingRes) {
        if (bindingRes.hasFieldErrors()) {
            return this.returnWithCheckFail(bindingRes.getFieldErrors());
        }
        List<String> errMsgList = this.roleService.additionalRoleCheck(roleDTO);
        if (CollectionUtils.isNotEmpty(errMsgList)) {
            return this.returnWithFail(BaseResponseDTO.DEFAULT_RESPONSE_RESULT.PARAM_CHECK_FAIL.value(), errMsgList);
        }

        return this.returnWithSuccess(this.roleService.updateRole(roleDTO));
    }

    /**
     * 角色和用户关联
     * @param roleUserDVO
     * @param bindingRes
     * @return
     */
    @RequiresPermissions({ "auth:admin" })
    @SyncCache({ SyncEntity.USERROLE })
    @RequestMapping(value = "/roleUser/relate", method = RequestMethod.POST)
    @ResponseBody
    public BaseResponseDTO<Void> roleUserRelate(@ValidEasy @RequestBody RoleUserRelateDVO roleUserDVO,
            BindingResult bindingRes) {
        if (bindingRes.hasFieldErrors()) {
            return this.returnWithCheckFail(bindingRes.getFieldErrors());
        }
        this.roleService.roleUserRelate(roleUserDVO.getRoleId(), roleUserDVO.getUserIds());
        return this.returnWithSuccess(null);
    }

    /**
     * 角色和权限关联
     * @param rolePermDVO
     * @param bindingRes
     * @return
     */
    @RequiresPermissions({ "auth:admin" })
    @SyncCache({ SyncEntity.ROLEPERM })
    @RequestMapping(value = "/rolePerm/relate", method = RequestMethod.POST)
    @ResponseBody
    public BaseResponseDTO<Void> rolePermRelate(@ValidEasy @RequestBody RolePermRelateDVO rolePermDVO,
            BindingResult bindingRes) {
        if (bindingRes.hasFieldErrors()) {
            return this.returnWithCheckFail(bindingRes.getFieldErrors());
        }
        List<String> errMsgList = roleService.rolePermRelateCheck(rolePermDVO.getRoleId(), rolePermDVO.getPermIds());
        if (CollectionUtils.isNotEmpty(errMsgList)) {
            return this.returnWithFail(BaseResponseDTO.DEFAULT_RESPONSE_RESULT.PARAM_CHECK_FAIL.value(), errMsgList);
        }
        this.roleService.rolePermRelate(rolePermDVO.getRoleId(), rolePermDVO.getPermIds());
        return this.returnWithSuccess(null);
    }

    @RequiresPermissions({ "auth:admin" })
    @SyncCache({ SyncEntity.ROLEPERM })
    @RequestMapping(value = "/rolePerm/batchRelate", method = RequestMethod.POST)
    @ResponseBody
    public BaseResponseDTO<Void> batchRolePermRelate(@RequestBody RolePermRelateDVO rolePermDVO) {
        List<String> errMsgList = roleService.batchRolePermRelateCheck(rolePermDVO.getRoleIds(),
                rolePermDVO.getPermIds());
        if (CollectionUtils.isNotEmpty(errMsgList)) {
            return this.returnWithFail(BaseResponseDTO.DEFAULT_RESPONSE_RESULT.PARAM_CHECK_FAIL.value(), errMsgList);
        }
        this.roleService.batchRolePermRelate(rolePermDVO.getRoleIds(), rolePermDVO.getPermIds());
        return this.returnWithSuccess(null);
    }

    /**
     * 角色名称已存在？
     *
     * @param name
     * @return
     */
    @RequestMapping(value = "/role/validate", method = RequestMethod.GET)
    @ResponseBody
    public BaseResponseDTO<Void> validate(@RequestParam(value = "roleId") Long roleId,
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "key", required = false) String key) {
        if (StringUtils.isEmpty(name) && StringUtils.isEmpty(key)) {
            return this.returnWithFail(BaseResponseDTO.DEFAULT_RESPONSE_RESULT.PARAM_CHECK_FAIL.value(),
                    Arrays.asList(new String[] { "参数不能为空" }));
        }
        Optional<Adm2RoleDTO> roleDTO = roleService.validateRole(roleId, name, key);
        if (roleDTO.isPresent()) {
            return this.returnWithFail(BaseResponseDTO.DEFAULT_RESPONSE_RESULT.PARAM_CHECK_FAIL.value(),
                    Arrays.asList(new String[] { "角色名称已存在" }));
        }
        return this.returnWithSuccess(null);
    }

    /**
     * 禁用角色
     * @param roleId
     * @return
     */
    @RequiresPermissions({ "auth:admin" })
    @SyncCache({ SyncEntity.ROLE })
    @RequestMapping(value = "/role/disable", method = RequestMethod.POST)
    @ResponseBody
    public BaseResponseDTO<Void> disableRole(@RequestParam("roleId") Long roleId) {
        Adm2RoleDTO roleDTO = AuthzCacheUtils.getCachedRole(roleId);
        List<String> errMsgList = this.roleService.disableRoleCheck(roleDTO);
        if (CollectionUtils.isNotEmpty(errMsgList)) {
            return this.returnWithFail(BaseResponseDTO.DEFAULT_RESPONSE_RESULT.PARAM_CHECK_FAIL.value(), errMsgList);
        }
        this.roleService.disableRole(roleId);
        return this.returnWithSuccess(null);
    }

    /**
     * 启用角色
     * @param roleId
     * @return
     */
    @RequiresPermissions({ "auth:admin" })
    @SyncCache({ SyncEntity.ROLE })
    @RequestMapping(value = "/role/enable", method = RequestMethod.POST)
    @ResponseBody
    public BaseResponseDTO<Void> enableRole(@RequestParam("roleId") Long roleId) {
        Adm2RoleDTO roleDTO = AuthzCacheUtils.getCachedRole(roleId);
        if (null == roleDTO || AuthConstants.Status.VALID_STATUS2.getCode().equals(roleDTO.getStatus())) {
            return this.returnWithFail(BaseResponseDTO.DEFAULT_RESPONSE_RESULT.PARAM_CHECK_FAIL.value(),
                    Arrays.asList(new String[] { "角色不存在或角色状态已为有效状态" }));
        }
        this.roleService.enableRole(roleId);
        return this.returnWithSuccess(null);
    }

    /**
     * 获取有效的组织成树形结构的模块(模块含有权限集合)
     * @return
     */
    @RequestMapping(value = "/validModulesCascade/get", method = RequestMethod.GET)
    @ResponseBody
    public BaseResponseDTO<Set<FrontAdm2ModuleDTO>> getValidModulesCascade() {
        return this.returnWithSuccess(this.roleService.getValidModulesWithCascade());
    }

    /**
     * 获取有效的组织成树形结构的组织(组织含有用户集合)
     * @return
     */
    @RequestMapping(value = "/validOrgansCascade/get", method = RequestMethod.GET)
    @ResponseBody
    public BaseResponseDTO<Set<FrontAdmOrganizeDTO>> getValidOrgansCascade() {
        return this.returnWithSuccess(this.roleService.getValidOrgansWithCascade());
    }

    /**
     * 获取某个角色的权限ID集合
     * @param roleId
     * @return
     */
    @RequestMapping(value = "/rolePerms/get", method = RequestMethod.GET)
    @ResponseBody
    public BaseResponseDTO<Set<Long>> getRolePerms(@RequestParam("roleId") Long roleId) {
        return this.returnWithSuccess(this.roleService.getRolePerms(roleId));
    }

    /**
     * 获取某个角色的用户ID集合
     * @param roleId
     * @return
     */
    @RequestMapping(value = "/roleUsers/get", method = RequestMethod.GET)
    @ResponseBody
    public BaseResponseDTO<Set<Long>> getRoleUsers(@RequestParam("roleId") Long roleId) {
        return this.returnWithSuccess(this.roleService.getRoleUsers(roleId));
    }

}
