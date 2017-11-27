package cn.xyz.medusa.web.controller;

import static cn.xyz.chaos.mvc.web.api.BaseResponseDTO.DEFAULT_RESPONSE_RESULT.DATA_MALFORMAT;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import cn.xyz.chaos.mvc.web.api.BaseController;
import cn.xyz.chaos.mvc.web.api.BaseResponseDTO;
import cn.xyz.io.admin.auth.api.base.dto.AuditDTO;
import cn.xyz.io.admin.auth.api.dto.AdmUserDTO;
import cn.xyz.medusa.authc.AuthUtils;
import cn.xyz.medusa.authc.entity.TicketInfo;
import cn.xyz.medusa.mq.LogoutMsg;
import cn.xyz.medusa.service.AuthService;
import cn.xyz.medusa.utils.AuthzCacheUtils;
import cn.xyz.medusa.utils.FrontendAppHelper;
import cn.xyz.medusa.utils.MedusaUtils;
import cn.xyz.medusa.utils.StringUtils;

/**
 * 认证Controller
 *
 */
@RequestMapping("/auth")
@Controller
public class AuthController extends BaseController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    @Autowired
    private AuthService authService;

    @RequestMapping(value = "login")
    public String login() {
        return "auth/auth_login";
    }

    /**
     * <pre>
     * client端通知server端注销,原先采用的是消息通知的方式,
     * 这种异步方式在使用过程中发现存在有些问题, 因此改为同步调用方式
     * </pre>
     *
     * @param logoutMsg
     * @return
     */
    @RequestMapping(value = "clientLogout", method = RequestMethod.POST)
    @ResponseBody
    public BaseResponseDTO<Void> logout(@RequestBody LogoutMsg logoutMsg) {
        this.authService.logout(logoutMsg);
        return new BaseResponseDTO(null);
    }

    @RequestMapping(value = "login", method = RequestMethod.POST)
    public String loginYet(HttpServletRequest request, HttpServletResponse response) {
        if (MedusaUtils.isLogined()) {
            BaseResponseDTO<Map> responseDTO = new BaseResponseDTO<>();
            responseDTO.setRet(BaseResponseDTO.DEFAULT_RESPONSE_RESULT.AUTHEN_FAIL.value());
            responseDTO.addError("您已经登录，不可重复登录。如需切换账号请先登出！");
            FrontendAppHelper.writeJsonResponse(response, responseDTO);
            return null;
        } else {
            return "auth/auth_login";
        }
    }

    @RequestMapping(value = "getLoginUserInfo", method = RequestMethod.GET)
    @ResponseBody
    public BaseResponseDTO<AdmUserDTO> getLoginUserInfo(TicketInfo ticketInfo) {
        if (null != ticketInfo && StringUtils.isNotBlank(ticketInfo.getTicket())) {
            AdmUserDTO admUserDTO = authService.getTicketCache(ticketInfo.getTicket());
            return new BaseResponseDTO<>(admUserDTO);
        } else {
            BaseResponseDTO<AdmUserDTO> responseDTO = new BaseResponseDTO<>(null);
            responseDTO.setRet(DATA_MALFORMAT.value());
            responseDTO.addError(DATA_MALFORMAT.desc());
            return responseDTO;
        }
    }

    @RequestMapping(value = "getUserInfo", method = RequestMethod.GET)
    @ResponseBody
    public Object getUserInfo() {
        HashMap<String, Object> rsMap = new HashMap<>();
        if (MedusaUtils.isLogined()) {
            rsMap.put("userDTO", AuthzCacheUtils.getFrontUserDTO(AuthUtils.getCurrentUser().getId()));
            rsMap.put("isLogin", true);
        } else {
            rsMap.put("isLogin", false);
        }
        return new BaseResponseDTO<>(rsMap);
    }

    @RequestMapping(value = "getSingleCache", method = RequestMethod.GET)
    @ResponseBody
    public BaseResponseDTO<? extends AuditDTO> getSingleCache(@RequestParam("cacheKey") String cacheKey,
            @RequestParam("id") Long id) {
        return new BaseResponseDTO<>(this.authService.getSingleCache(cacheKey, id));
    }

    @RequestMapping(value = "getWholeCacheKeys", method = RequestMethod.GET)
    @ResponseBody
    public BaseResponseDTO<Set<Long>> getWholeCacheKeys(@RequestParam("cacheKey") String cacheKey) {
        return new BaseResponseDTO<>(this.authService.getWholeCacheKeys(cacheKey));
    }

    @RequestMapping(value = "getAuthLevelByName", method = RequestMethod.GET)
    @ResponseBody
    public BaseResponseDTO<Integer> getAuthLevelByName(@RequestParam("loginname") String loginname) {
        Integer authLevel = this.authService.getAuthLevelByName(loginname);
        if (null != authLevel) {
            return this.returnWithSuccess(authLevel);
        }

        List<String> errMsgList = new ArrayList<>();
        errMsgList.add("登录名不存在。");
        return this.returnWithFail(BaseResponseDTO.DEFAULT_RESPONSE_RESULT.RESOURCE_NOT_EXIST.value(), errMsgList);
    }

}
