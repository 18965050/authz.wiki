package cn.xyz.medusa.web.controller;

import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import cn.xyz.chaos.mvc.web.api.BaseController;
import cn.xyz.chaos.mvc.web.api.BaseResponseDTO;
import cn.xyz.medusa.service.MenuService;

/**
 * TODO: 为配合前端调试的 mock 接口，后面需要删除
 * @author zhangpeng0913
 * @date 2017/8/23.
 */
@Controller
@RequestMapping("/menu")
public class MenuController extends BaseController {

    @Autowired
    private MenuService menuService;

    @RequiresPermissions({ "auth:admin:view" })
    @ResponseBody
    @RequestMapping(value = "/menu/validList", method = RequestMethod.GET)
    public BaseResponseDTO getValidList() {
        return this.returnWithSuccess(menuService.getValidSet());
    }

    @RequiresPermissions({ "auth:admin:view" })
    @ResponseBody
    @RequestMapping(value = "/menu/list", method = RequestMethod.GET)
    public BaseResponseDTO getAll() {
        return this.returnWithSuccess(this.menuService.getAll());
    }

}
