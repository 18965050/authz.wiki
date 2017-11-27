package cn.xyz.medusa.utils;

import java.util.Date;

import org.junit.Assert;
import org.junit.Test;

import cn.xyz.medusa.dto.ClientTokenInfoDTO;
import cn.xyz.medusa.dto.ServerTokenInfoDTO;

/**
 * @author zhangpeng0913
 * @date 2017/5/22.
 */
public class TokenUtilsTest {

    /**
     * 测试生成、解析客户端令牌
     */
    @Test
    public void testClientToken() {
        ClientTokenInfoDTO clientTokenInfoDTO = new ClientTokenInfoDTO();
        clientTokenInfoDTO.setAppId(1);
        clientTokenInfoDTO.setUrl("www.xyz.cn");
        clientTokenInfoDTO.setCallbackUrl("www.xyz.cn/login");
        clientTokenInfoDTO.setVersion(12);
        clientTokenInfoDTO.setRequestTime(new Date());
        String token = TokenUtils.generateClientToken(clientTokenInfoDTO);
        System.out.println("client token: " + token);

        // 将实体数据转为json
        ClientTokenInfoDTO record = TokenUtils.resolveClientToken(token);
        if (null == record) {
            Assert.fail();
        }
        String json = null;

        json = FrontendAppHelper.toJson(record);

        System.out.println("client token info: " + json);
    }

    /**
     * 测试生成、解析服务端令牌
     */
    @Test
    public void testServerToken() {
        ServerTokenInfoDTO serverTokenInfoDTO = new ServerTokenInfoDTO();
        serverTokenInfoDTO.setAppId(1);
        serverTokenInfoDTO.setUrl("www.xyz.cn");
        serverTokenInfoDTO.setVersion(12);
        serverTokenInfoDTO.setLoginType(1);
        serverTokenInfoDTO.setTicket(TokenUtils.generateTicket()); // 生成Ticket
        serverTokenInfoDTO.setTicketLife(24 * 60 * 60 * 1000L); // Ticket有效期
        serverTokenInfoDTO.setResponseTime(new Date()); // 应答时间（Ticket有效期从此刻开始计算）
        String token = TokenUtils.generateServerToken(serverTokenInfoDTO);
        System.out.println("server token: " + token);

        // 将实体数据转为json
        ServerTokenInfoDTO record = TokenUtils.resolveServerToken(token);
        if (null == record) {
            Assert.fail();
        }

        String json = FrontendAppHelper.toJson(record);

        System.out.println("server token info: " + json);
    }
}
