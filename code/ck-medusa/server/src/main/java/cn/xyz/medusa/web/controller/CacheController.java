package cn.xyz.medusa.web.controller;

import java.util.Arrays;

import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import cn.xyz.chaos.mvc.web.api.BaseController;
import cn.xyz.chaos.mvc.web.api.BaseResponseDTO;
import cn.xyz.medusa.cache.SyncCacheService;
import cn.xyz.medusa.service.CacheService;

/**
 * <pre>
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年9月6日 上午9:43:58
 * 
 */
@Controller
@RequestMapping("/cache")
@SuppressWarnings("unchecked")
public class CacheController extends BaseController {

    @Autowired
    private SyncCacheService syncCacheService;

    @Autowired
    private CacheService cacheService;

    @RequiresPermissions({ "auth:other:debug" })
    @RequestMapping(value = "/cache/sync", method = RequestMethod.POST)
    @ResponseBody
    public BaseResponseDTO<Void> syncCache() {
        if (!syncCacheService.isTotalSyncAvailable()) {
            return this.returnWithFail(BaseResponseDTO.DEFAULT_RESPONSE_RESULT.PARAM_CHECK_FAIL.value(),
                    Arrays.asList(new String[] { "正在进行全量缓存同步, 请稍后重试!" }));
        }
        this.cacheService.syncCache();
        return this.returnWithSuccess(null);
    }

}
