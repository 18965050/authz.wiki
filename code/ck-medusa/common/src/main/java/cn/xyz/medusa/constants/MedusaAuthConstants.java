package cn.xyz.medusa.constants;

/**
 * @author zhangpeng0913
 * @date 2017/5/23.
 */
public interface MedusaAuthConstants {

    /**
     * <pre>
     * 用在两个地方:
     * (1) REDIS HASH中用于Field的连接符
     * (2) Guava LoadingCache用于key的连接符
     * </pre>
     */
    String CACHE_FIELD_CONNNECTOR = "##";

    /*********************************
     * 同步鉴权实体数据到Redis缓存, 采用HASH结构
     *********************************/
    String CACHE_ORGAN_KEY = "SSO_GLOBAL_ORGAN";
    String CACHE_ORGAN_FIELD_PREFIX = "ORGAN" + CACHE_FIELD_CONNNECTOR;
    String CACHE_USER_KEY = "SSO_GLOBAL_USER";
    String CACHE_USER_FIELD_PREFIX = "USER" + CACHE_FIELD_CONNNECTOR;
    String CACHE_ROLE_KEY = "SSO_GLOBAL_ROLE";
    String CACHE_ROLE_FIELD_PREFIX = "ROLE" + CACHE_FIELD_CONNNECTOR;
    String CACHE_MODULE_KEY = "SSO_GLOBAL_MODULE";
    String CACHE_MODULE_FIELD_PREFIX = "MODULE" + CACHE_FIELD_CONNNECTOR;
    String CACHE_PERMISSION_KEY = "SSO_GLOBAL_PERMISSION";
    String CACHE_PERMISSION_FIELD_PREFIX = "PERMISSION" + CACHE_FIELD_CONNNECTOR;
    String CACHE_MENU_KEY = "SSO_GLOBAL_MENU";
    String CACHE_MENU_FIELD_PREFIX = "MENU" + CACHE_FIELD_CONNNECTOR;

    /**
     * 全量更新时的一个标志. 不存在或0表示当前没有全量更新执行, 非0表示当前有全量更新执行
     */
    String TOTAL_SYNCCACHE_FLAG = "SSO_TOTALSYNC_FLAG";
    Integer TOTAL_SYNCCACHE_FLAG_EXPIRE = 60;
    // 表示正在全量同步缓存
    String TOTAL_SYNCCACHE_FLAG_PROCESS = "1";
    // 表示全量同步缓存结束
    String TOTAL_SYNCCACHE_FLAG_COMMIT = "0";

    /*********************************
     * 同步更新时间(UPDATE_TIME)到Redis缓存, 采用HASH结构
     *********************************/
    String SYNCCACHE_KEY = "SSO_CACHE_SYNC";
    String SYNCCACHE_USER_FIELD = "USER";
    String SYNCCACHE_ORGAN_FIELD = "ORGAN";
    String SYNCCACHE_ROLE_FIELD = "ROLE";
    String SYNCCACHE_MODULE_FIELD = "MODULE";
    String SYNCCACHE_PERMISSION_FIELD = "PERMISSION";
    String SYNCCACHE_MENU_FIELD = "MENU";
    String SYNCCACHE_USERROLE_FIELD = "USER_ROLE";
    String SYNCCACHE_ROLEPERM_FIELD = "ROLE_PERM";

    /*********************************
     * serverTicket<==>admUserDTO信息,String结构存储.用于登录成功直接从serverTicket获取用户信息
     *********************************/
    String SERVER_TICKET_PREFIX = "SSO_TICKET_";

    /**
     * 登录类型枚举
     */
    enum LoginTypeEnum implements INumberEnum {
        LOGIN_TYPE_UNAUTHERIZED(1, "未认证"),
        LOGIN_TYPE_AUTO(2, "自动登录");

        private Integer code;
        private String desc;

        LoginTypeEnum(Integer code, String desc) {
            this.code = code;
            this.desc = desc;
        }

        @Override
        public Integer getCode() {
            return code;
        }

        @Override
        public String getDesc() {
            return desc;
        }
    }

    /**
     * 登出类型枚举
     */
    enum LogoutTypeEnum implements INumberEnum {
        LOGOUT_TYPE_SERVER(1, "服务端主动退出"),
        LOGOUT_TYPE_CLIENT(2, "客户端主动退出"),
        LOGOUT_TYPE_TIMEOUT(3, "超时自动退出");

        private Integer code;
        private String desc;

        LogoutTypeEnum(Integer code, String desc) {
            this.code = code;
            this.desc = desc;
        }

        @Override
        public Integer getCode() {
            return code;
        }

        @Override
        public String getDesc() {
            return desc;
        }
    }

    enum LoginResultEnum implements INumberEnum {
        LOGIN_SUCCESS(0, "登录成功"),
        LOGIN_FAILED(1, "登录失败");

        private Integer code;
        private String desc;

        LoginResultEnum(Integer code, String desc) {
            this.code = code;
            this.desc = desc;
        }

        @Override
        public Integer getCode() {
            return code;
        }

        @Override
        public String getDesc() {
            return desc;
        }
    }

    enum LogoutResultEnum implements INumberEnum {
        LOGOUT_SUCCESS(0, "登出成功"),
        LOGOUT_FAILED(1, "登出失败");

        private Integer code;
        private String desc;

        LogoutResultEnum(Integer code, String desc) {
            this.code = code;
            this.desc = desc;
        }

        @Override
        public Integer getCode() {
            return code;
        }

        @Override
        public String getDesc() {
            return desc;
        }
    }
}
