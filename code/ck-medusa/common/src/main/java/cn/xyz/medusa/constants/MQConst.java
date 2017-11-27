package cn.xyz.medusa.constants;

/**
 * MQ Const
 */
public class MQConst {

    /**
     * 管理系统 sso login topic
     */
    public static final String TOPIC_SSO_LOGIN = "XYZ_MEDUSA_SSO_LOGIN";

    /**
     * 管理系统 sso logout topic
     */
    public static final String TOPIC_SSO_LOGOUT = "XYZ_MEDUSA_SSO_LOGOUT";

    /**
     * session keepAlive topic
     */
    public static final String TOPIC_SSO_KEEPALIVE = "XYZ_MEDUSA_SSO_KEEPALIVE";

    /**
     * 权限对象数据库=>redis同步
     */
    public static final String TOPIC_SSO_CACHESYNC = "XYZ_MEDUSA_SSO_CACHESYNC";

    /**
     * 权限对象redis=>本地 二级缓存同步
     */
    public static final String TOPIC_SSO_SECONDCACHESYNC = "XYZ_MEDUSA_SSO_SECONDCACHESYNC";

    /**
     * mq consumer groupId prefix
     */
    public static final String CONSUMER_GROUP_ID_PREFIX = "MEDUSA_SSO_CONSUMERGROUP_";

}
