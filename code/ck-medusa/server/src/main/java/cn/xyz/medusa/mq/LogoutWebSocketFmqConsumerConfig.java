package cn.xyz.medusa.mq;

import java.net.UnknownHostException;
import java.util.Map;

import com.google.common.collect.ImmutableMap;

import cn.xyz.chaos.mq.fmq.FmqConsumerConfig;
import cn.xyz.chaos.mq.fmq.wrapper.AbstractMessageHandler;
import cn.xyz.medusa.constants.MQConst;
import cn.xyz.medusa.socket.WebSocketServer;
import cn.xyz.medusa.utils.FrontendAppHelper;
import cn.xyz.medusa.utils.MqUtils;

/**
 * <pre>
 * Medusa Server logout消息接收后 websocket消息发送处理器. 需要的原因在于:
 * medusa server会集群部署, 而LogoutMsgHandler对应的consumer group是唯一的, 导致只有一台机器上的medusa server会收到消息,并发送websocket消息
 * 而websocket消息只会发往与此server应用绑定的client,未和此server上的websocket绑定的client并不能接收logout消息
 * 因此需要consumer group在medusa server集群中每台集群都不同, 这样就可以集群中的每台集群都可以收到logout消息并进行websocket logout消息发送
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年9月30日 下午4:30:49
 * 
 */

public class LogoutWebSocketFmqConsumerConfig extends FmqConsumerConfig {

    public LogoutWebSocketFmqConsumerConfig() throws UnknownHostException {
        super(MQConst.TOPIC_SSO_LOGOUT, MqUtils.generateUniqueConsumerGroup(), new AbstractMessageHandler<LogoutMsg>() {

            @Override
            public void doHandleMessage(LogoutMsg logoutMsg) {
                if (null != logoutMsg.getUserId()) {
                    Map<String, String> wsMsg = ImmutableMap.of("type", "logout");
                    WebSocketServer.send(String.valueOf(logoutMsg.getUserId()), FrontendAppHelper.toJson(wsMsg));
                }
            }

        });
    }

}
