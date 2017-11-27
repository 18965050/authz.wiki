package cn.xyz.medusa.constants;

/**
 * Created by mengfanjun on 2017/7/18.
 */
public class MedusaConstants {
    /******************************************
     * COMMON
     ******************************************/
    public static final String COMMON_VERSION = "common.version";
    public static final String COMMON_REDIS_DATABASE = "common.redis.database";

    public static final String COMMON_APP_ID = "common.appId";
    public static final String COMMON_APP_NAME = "common.appName";
    public static final String COMMON_APP_IP = "common.appIp";
    public static final String COMMON_APP_URL = "common.appUrl";
    public static final String COMMON_LOGOUT_TYPE = "common.logoutType";

    /******************************************
     * CLIENT
     ******************************************/
    public static final String CLIENT_ADDRESS = "client.address";

    public static final String CLIENT_REFERER_URL = "client.refererUrl";
    public static final String CLIENT_CALLBACK_URL = "client.callbackUrl";
    public static final String CLIENT_REQUEST_TIME = "client.reqTime";
    public static final String CLIENT_TOKEN = "_ct";

    /******************************************
     * SERVER
     ******************************************/
    public static final String SERVER_PROTOCOL = "server.protocol";
    public static final String SERVER_DOMAIN_NAME = "server.domain";
    public static final String SERVER_PORT = "server.port";
    public static final String SERVER_GETTICKET_URL = "server.getTicketUrl";
    public static final String SERVER_USERINFO_URL = "server.getUserInfoUrl";
    public static final String SERVER_LOGOUT_URL = "server.getLogoutUrl";
    public static final String SERVER_TOKEN = "_st";
    public static final String SERVER_TICKET = "ticket";
    public static final String SERVER_ALIVETOUCHTIMEINTERVAL = "server.aliveTouchTimeInterval";
    public static final String SERVER_TICKETLIFE = "server.ticketLife";
    public static final String SERVER_GSID = "gsId";
    public static final String SERVER_CONFIG_MENUURL_GROUPID = "conf_sso_menuurl";
    // cache
    public static final String SERVER_SINGLE_CACHED_URL = "server.getSingleCacheUrl";
    public static final String SERVER_WHOLE_CACHED_KEYS_URL = "server.getWholeCacheKeysUrl";

    /******************************************
     * SPA
     ******************************************/
    public static final String SPA_USERINFO_URL = "spa.getUserInfoUrl";
    public static final String SPA_LOGOUT_URL = "spa.logout";
    public static final String SPA_REFERER_URL = "referer";

}
