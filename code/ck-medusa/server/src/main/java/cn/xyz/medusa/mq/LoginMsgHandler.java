package cn.xyz.medusa.mq;

import cn.xyz.medusa.authc.entity.UserInfo;
import cn.xyz.chaos.mq.fmq.wrapper.AbstractMessageHandler;

/**
 *
 */
public class LoginMsgHandler extends AbstractMessageHandler<UserInfo> {

    @Override
    public void doHandleMessage(UserInfo o) {
        System.out.println("LoginMsgHandler 接收到消息：" + o);
    }

}
