package cn.xyz.medusa.authc;

import cn.xyz.medusa.dto.ClientTokenInfoDTO;
import cn.xyz.medusa.utils.TokenUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.shiro.web.util.WebUtils;

import javax.servlet.ServletRequest;
import java.util.Optional;

/**
 * ClientToken
 */
public interface ClientTokenAware {

    String DEFAULT_CLIENT_TOKEN_PARAM = "_ct";

    /**
     * 从 Request 中尝试提取 ClientToken，无该参数或解析错误等情况一律返回
     * @param request
     * @return
     */
    default Optional<ClientTokenInfoDTO> getClientToken(ServletRequest request) {
        String clientTokenString = getClientTokenString(request);
        if (!StringUtils.isBlank(clientTokenString)) {
            try {
                return Optional.ofNullable(TokenUtils.resolveClientToken(clientTokenString));
            } catch (Exception e) {
                return Optional.empty();
            }
        }
        return Optional.empty();
    }

    default String getClientTokenString(ServletRequest request) {
        return WebUtils.getCleanParam(request, getClientTokenParam());
    }

    default String getClientTokenParam() {
        return DEFAULT_CLIENT_TOKEN_PARAM;
    }

}
