package cn.xyz.medusa.utils;

import java.net.InetAddress;
import java.net.UnknownHostException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.focustech.fmq.producer.SendResult;
import com.focustech.fmq.producer.exception.FmqException;

import cn.xyz.chaos.common.utils.ConfigUtils;
import cn.xyz.chaos.common.utils.SpringContextUtils;
import cn.xyz.chaos.mq.fmq.wrapper.FmqMessage;
import cn.xyz.chaos.mq.fmq.wrapper.FmqProducerWrapper;
import cn.xyz.medusa.constants.MQConst;
import cn.xyz.medusa.constants.MedusaConstants;

/**
 * <pre>
 * Fmq消息收发工具类
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年8月10日 下午2:48:03
 * 
 */

public class MqUtils {

    private static Logger log = LoggerFactory.getLogger(MqUtils.class);

    public static void sendSyncMsg(String topic, Object msg, String logEntity) {
        FmqProducerWrapper producer = SpringContextUtils.getBean(FmqProducerWrapper.class);
        FmqMessage message = new FmqMessage(topic, msg);
        try {
            SendResult sendResult = producer.sendSync(message);
            if (sendResult.isSuccess()) {
                log.info("发送" + logEntity + "消息成功");
            } else {
                log.error("发送" + logEntity + "消息失败:", sendResult.getEx());
            }
        } catch (FmqException fe) {
            log.error("发送" + logEntity + "消息异常", fe);
        }
    }

    /**
     * <pre>
     * 生成进程唯一的consumerGroup
     * 不同于session的consumerGroup(session是应用共享的.一个应用, 不管部署多少个进程, 只需要一个consumerGroup即可)
     * </pre>
     * 
     * @return
     * @throws UnknownHostException
     */
    public static String generateUniqueConsumerGroup() throws UnknownHostException {
        String localIP = InetAddress.getLocalHost().getHostAddress();
        return MQConst.CONSUMER_GROUP_ID_PREFIX + ConfigUtils.getProperty(MedusaConstants.COMMON_APP_NAME) + "_"
                + localIP;
    }

}
