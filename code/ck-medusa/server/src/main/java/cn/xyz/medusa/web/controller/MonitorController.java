package cn.xyz.medusa.web.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import cn.xyz.chaos.mvc.web.api.BaseController;
import cn.xyz.chaos.mvc.web.api.BaseResponseDTO;

/**
 * <pre>
 * 监控页面
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年5月22日 下午2:53:33
 * 
 */
@Controller
public class MonitorController extends BaseController {

    @RequestMapping(value = "/monitor", method = RequestMethod.GET)
    @ResponseBody
    public BaseResponseDTO<String> monitor() {
        return this.returnWithSuccess("OK");
    }

}
