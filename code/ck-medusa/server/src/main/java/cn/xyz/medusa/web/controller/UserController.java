package cn.xyz.medusa.web.controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.commons.collections.CollectionUtils;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import cn.xyz.chaos.mvc.web.api.BaseController;
import cn.xyz.chaos.mvc.web.api.BaseResponseDTO;
import cn.xyz.io.admin.auth.api.base.dto.PageListDTO;
import cn.xyz.io.admin.auth.api.dto.Adm2RoleDTO;
import cn.xyz.io.admin.auth.api.dto.AdmOrganizeDTO;
import cn.xyz.io.admin.auth.api.dto.AdmUserQueryDTO;
import cn.xyz.io.admin.auth.api.dto.FrontAdm2ModuleDTO;
import cn.xyz.io.admin.auth.api.dto.FrontAdmUserDTO;
import cn.xyz.medusa.cache.SyncCache;
import cn.xyz.medusa.service.UserService;
import cn.xyz.medusa.utils.StringUtils;

/**
 * @author zhangpeng0913
 * @date 2017/8/9.
 */
@Controller
@RequestMapping("/user")
public class UserController extends BaseController {

    @Autowired
    private UserService userService;

    /**
     * 保存一条用户信息
     * @return
     */
    @RequiresPermissions({ "auth:admin:view" })
    @ResponseBody
    @RequestMapping(value = "/user/pageList", method = RequestMethod.GET)
    public BaseResponseDTO<PageListDTO<FrontAdmUserDTO>> list(AdmUserQueryDTO queryDTO) {
        return this.returnWithSuccess(userService.list(queryDTO));
    }

    @RequiresPermissions({ "auth:admin:view" })
    @ResponseBody
    @RequestMapping(value = "/user/query", method = RequestMethod.GET)
    public BaseResponseDTO<FrontAdmUserDTO> query(@RequestParam("userId") Long userId) {
        return this.returnWithSuccess(userService.query(userId));
    }

    /**
     * 保存一条用户信息
     * @return
     */
    @RequiresPermissions({ "auth:admin" })
    @SyncCache({ SyncCache.SyncEntity.USER })
    @ResponseBody
    @RequestMapping(value = "/save", method = RequestMethod.POST)
    public BaseResponseDTO<Long> save(@RequestBody FrontAdmUserDTO admUserDTO) {
        Long userId = userService.save(admUserDTO);

        if (userId != null) {
            return this.returnWithSuccess(userId);
        } else {
            List<String> errMsgList = new ArrayList<>();
            errMsgList.add(BaseResponseDTO.DEFAULT_RESPONSE_RESULT.SYSTEM_ERROR.desc());
            return this.returnWithFail(BaseResponseDTO.DEFAULT_RESPONSE_RESULT.SYSTEM_ERROR.value(), errMsgList);
        }
    }

    @RequiresPermissions({ "auth:admin" })
    @SyncCache({ SyncCache.SyncEntity.USER })
    @ResponseBody
    @RequestMapping(value = "/status", method = RequestMethod.PUT)
    public BaseResponseDTO status(@RequestBody Map<String, String> map) throws IOException {
        // 初始化应答对象
        BaseResponseDTO responseDTO = new BaseResponseDTO();

        // 获取请求参数
        String userId = null;
        String status = null;
        try {
            userId = map.get("userId");
            status = map.get("status");
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (StringUtils.isBlank(userId) || StringUtils.isBlank(status)) {
                responseDTO.setRet(BaseResponseDTO.DEFAULT_RESPONSE_RESULT.MISS_REQUEST_PARAM.value());
                responseDTO.getMsg().add(BaseResponseDTO.DEFAULT_RESPONSE_RESULT.MISS_REQUEST_PARAM.desc());
                return responseDTO;
            }
        }

        Long result = userService.status(Long.valueOf(userId), Integer.valueOf(status));
        if (result != null) {
            responseDTO.setRet(BaseResponseDTO.DEFAULT_RESPONSE_RESULT.SUCCESS.value());
            responseDTO.getMsg().add(BaseResponseDTO.DEFAULT_RESPONSE_RESULT.SUCCESS.desc());
        } else {
            responseDTO.setRet(BaseResponseDTO.DEFAULT_RESPONSE_RESULT.SYSTEM_ERROR.value());
            responseDTO.getMsg().add(BaseResponseDTO.DEFAULT_RESPONSE_RESULT.SYSTEM_ERROR.desc());
        }
        return responseDTO;
    }

    /**
     * 根据用户ID查询对应组织信息
     * @param userId
     * @param organizeId
     * @return
     */
    @RequiresPermissions({ "auth:admin:view" })
    @ResponseBody
    @RequestMapping(value = "/role/list", method = RequestMethod.GET)
    public BaseResponseDTO<List<Adm2RoleDTO>> getRoles(@RequestParam("userId") Long userId) {
        List<Adm2RoleDTO> roleDTOs = userService.getRoles(userId);

        BaseResponseDTO responseDTO = new BaseResponseDTO();
        if (CollectionUtils.isNotEmpty(roleDTOs)) {
            responseDTO.setRet(BaseResponseDTO.DEFAULT_RESPONSE_RESULT.SUCCESS.value());
            responseDTO.getMsg().add(BaseResponseDTO.DEFAULT_RESPONSE_RESULT.SUCCESS.desc());
            responseDTO.setData(roleDTOs);
        } else {
            responseDTO.setRet(BaseResponseDTO.DEFAULT_RESPONSE_RESULT.RESOURCE_NOT_EXIST.value());
            responseDTO.getMsg().add(BaseResponseDTO.DEFAULT_RESPONSE_RESULT.RESOURCE_NOT_EXIST.desc());
        }

        return responseDTO;
    }

    /**
     * 根据用户ID查询所拥有的权限。（应答数据为根据模块划分权限的树形结构）
     * @param userId
     * @param organizeId
     * @return
     */
    @RequiresPermissions({ "auth:admin:view" })
    @ResponseBody
    @RequestMapping(value = "/perm/tree", method = RequestMethod.GET)
    public BaseResponseDTO<Set<FrontAdm2ModuleDTO>> getPermTree(@RequestParam("userId") Long userId) {
        return this.returnWithSuccess(userService.getModulesWithPerms(userId));
    }

    /**
     * 绑定用户和角色
     * @param userId
     * @param roles
     * @return
     */
    @RequiresPermissions({ "auth:admin" })
    @SyncCache({ SyncCache.SyncEntity.USERROLE })
    @ResponseBody
    @RequestMapping(value = "/bindRoles", method = RequestMethod.PUT)
    public BaseResponseDTO bindRoles(@RequestBody Map<String, Object> map) {
        // 初始化应答对象
        BaseResponseDTO responseDTO = new BaseResponseDTO();

        // 获取请求参数
        Integer userId = null;
        List<Integer> roleIds = null;
        try {
            userId = (Integer) map.get("userId");
            roleIds = (ArrayList<Integer>) map.get("roleIds");
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (null == userId) {
                responseDTO.setRet(BaseResponseDTO.DEFAULT_RESPONSE_RESULT.MISS_REQUEST_PARAM.value());
                responseDTO.getMsg().add(BaseResponseDTO.DEFAULT_RESPONSE_RESULT.MISS_REQUEST_PARAM.desc());
                return responseDTO;
            }
        }

        Set<Long> transferRoleIds = new HashSet<>();
        for (Integer item : roleIds) {
            transferRoleIds.add(item.longValue());
        }

        try {
            userService.bindRoles(userId.longValue(), transferRoleIds);
        } catch (NumberFormatException e) {
            responseDTO.setRet(BaseResponseDTO.DEFAULT_RESPONSE_RESULT.DATA_MALFORMAT.value());
            responseDTO.getMsg().add(BaseResponseDTO.DEFAULT_RESPONSE_RESULT.DATA_MALFORMAT.desc());
            return responseDTO;
        }

        responseDTO.setRet(BaseResponseDTO.DEFAULT_RESPONSE_RESULT.SUCCESS.value());
        responseDTO.getMsg().add(BaseResponseDTO.DEFAULT_RESPONSE_RESULT.SUCCESS.desc());
        return responseDTO;
    }

    /**
     * 根据用户ID查询对应组织信息
     * @param userId
     * @param organizeId
     * @return
     */
    @RequiresPermissions({ "auth:admin:view" })
    @ResponseBody
    @RequestMapping(value = "/getOrganize", method = RequestMethod.GET)
    public BaseResponseDTO<AdmOrganizeDTO> getOrganize(@RequestParam("userId") Long userId) {
        AdmOrganizeDTO admOrganizeDTO = userService.getOrganize(userId);

        BaseResponseDTO responseDTO = new BaseResponseDTO();
        if (admOrganizeDTO != null) {
            responseDTO.setRet(BaseResponseDTO.DEFAULT_RESPONSE_RESULT.SUCCESS.value());
            responseDTO.getMsg().add(BaseResponseDTO.DEFAULT_RESPONSE_RESULT.SUCCESS.desc());
            responseDTO.setData(admOrganizeDTO);
        } else {
            responseDTO.setRet(BaseResponseDTO.DEFAULT_RESPONSE_RESULT.RESOURCE_NOT_EXIST.value());
            responseDTO.getMsg().add(BaseResponseDTO.DEFAULT_RESPONSE_RESULT.RESOURCE_NOT_EXIST.desc());
        }
        return responseDTO;
    }

    /**
     * 绑定用户和组织
     *
     * @param userId
     * @param organizeId
     * @return
     */
    @RequiresPermissions({ "auth:admin" })
    @SyncCache({ SyncCache.SyncEntity.USER })
    @ResponseBody
    @RequestMapping(value = "/bindOrganize", method = RequestMethod.PUT)
    public BaseResponseDTO bindOrganize(@RequestBody Map<String, String> map) {
        // 初始化应答对象
        BaseResponseDTO responseDTO = new BaseResponseDTO();

        // 获取请求参数
        String userId = null;
        String organizeId = null;
        try {
            userId = map.get("userId");
            organizeId = map.get("organizeId");
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (StringUtils.isBlank(userId) || StringUtils.isBlank(organizeId)) {
                responseDTO.setRet(BaseResponseDTO.DEFAULT_RESPONSE_RESULT.MISS_REQUEST_PARAM.value());
                responseDTO.getMsg().add(BaseResponseDTO.DEFAULT_RESPONSE_RESULT.MISS_REQUEST_PARAM.desc());
                return responseDTO;
            }
        }

        try {
            userService.bindOrganize(Long.valueOf(userId), Long.valueOf(organizeId));
        } catch (NumberFormatException e) {
            responseDTO.setRet(BaseResponseDTO.DEFAULT_RESPONSE_RESULT.DATA_MALFORMAT.value());
            responseDTO.getMsg().add(BaseResponseDTO.DEFAULT_RESPONSE_RESULT.DATA_MALFORMAT.desc());
            return responseDTO;
        }

        responseDTO.setRet(BaseResponseDTO.DEFAULT_RESPONSE_RESULT.SUCCESS.value());
        responseDTO.getMsg().add(BaseResponseDTO.DEFAULT_RESPONSE_RESULT.SUCCESS.desc());
        return responseDTO;
    }
}
