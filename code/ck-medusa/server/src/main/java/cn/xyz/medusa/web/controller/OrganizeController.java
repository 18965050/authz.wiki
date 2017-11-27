package cn.xyz.medusa.web.controller;

import java.util.List;

import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import cn.xyz.chaos.mvc.web.api.BaseResponseDTO;
import cn.xyz.io.admin.auth.api.AdmOrganizeProvider;
import cn.xyz.io.admin.auth.api.dto.AdmOrganizeDTO;
import cn.xyz.io.admin.auth.api.dto.AdmOrganizeQueryDTO;

/**
 * @author zhangpeng0913
 * @date 2017/9/1.
 */
@Controller
public class OrganizeController {

    @Autowired
    private AdmOrganizeProvider admOrganizeProvider;

    @RequiresPermissions({ "auth:admin:view" })
    @ResponseBody
    @RequestMapping(value = "/org/list", method = RequestMethod.GET)
    public BaseResponseDTO<List<AdmOrganizeDTO>> list() {
        AdmOrganizeQueryDTO admOrganizeQueryDTO = new AdmOrganizeQueryDTO();
        admOrganizeQueryDTO.setStatus(0);
        List<AdmOrganizeDTO> organizeDTOs = admOrganizeProvider.queryBySelective(admOrganizeQueryDTO);
        BaseResponseDTO<List<AdmOrganizeDTO>> responseDTO = new BaseResponseDTO<>();
        responseDTO.setRet(BaseResponseDTO.DEFAULT_RESPONSE_RESULT.SUCCESS.value());
        responseDTO.getMsg().add(BaseResponseDTO.DEFAULT_RESPONSE_RESULT.SUCCESS.desc());
        responseDTO.setData(organizeDTOs);
        return responseDTO;
    }
}
