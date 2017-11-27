package cn.xyz.medusa.client.token;

import org.apache.shiro.authc.AuthenticationToken;

import cn.xyz.medusa.dto.ServerTokenInfoDTO;

/**
 * <pre>
 * Shiro Token, 用于保存用于认证输入, 此处保存SSO Server传回的Server Token
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年5月22日 下午2:02:31
 * 
 */

@SuppressWarnings("serial")
public class MedusaToken implements AuthenticationToken {

    private ServerTokenInfoDTO stDTO;

    public MedusaToken(ServerTokenInfoDTO stDTO) {
        this.stDTO = stDTO;
    }

    @Override
    public Object getPrincipal() {
        return this.stDTO;
    }

    @Override
    public Object getCredentials() {
        return null;
    }

}
