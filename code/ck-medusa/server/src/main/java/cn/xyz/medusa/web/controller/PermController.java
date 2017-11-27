package cn.xyz.medusa.web.controller;

import java.util.List;

import cn.xyz.medusa.cache.SyncCache;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import cn.xyz.chaos.mvc.web.api.BaseController;
import cn.xyz.chaos.mvc.web.api.BaseResponseDTO;
import cn.xyz.io.admin.auth.api.dto.Adm2ModuleQueryDTO;
import cn.xyz.io.admin.auth.api.dto.Adm2RoleDTO;
import cn.xyz.io.admin.auth.api.dto.FrontAdm2ModuleDTO;
import cn.xyz.medusa.service.PermService;

/**
 * @author zhangpeng0913
 * @date 2017/9/7.
 */
@Controller
@RequestMapping("/perm")
public class PermController extends BaseController {

    @Autowired
    private PermService permService;

    @RequiresPermissions({ "auth:admin:view" })
    @ResponseBody
    @RequestMapping(value = "/perm/list", method = RequestMethod.GET)
    public BaseResponseDTO<List<FrontAdm2ModuleDTO>> getModules() {
        Adm2ModuleQueryDTO queryDTO = new Adm2ModuleQueryDTO();
        List<FrontAdm2ModuleDTO> moduleDTOs = permService.getModules(queryDTO);
        return this.returnWithSuccess(moduleDTOs);
    }

    @RequiresPermissions({ "auth:admin:view" })
    @RequestMapping(value = "/role/list", method = RequestMethod.GET)
    @ResponseBody
    public BaseResponseDTO<List<Adm2RoleDTO>> getRoles(@RequestParam("permId") Long permId) {
        return this.returnWithSuccess(permService.getRolesByPermId(permId));
    }
}
