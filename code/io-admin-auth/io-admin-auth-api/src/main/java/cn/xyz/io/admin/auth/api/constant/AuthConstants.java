package cn.xyz.io.admin.auth.api.constant;

/**
 * @author zhangpeng0913
 * @date 2017/5/23.
 */
public interface AuthConstants {

    /**
     * 用于关联关系中的伪ID,表明实际关联并不存在
     */
    Long PSEUDO_ID = -1L;

    /**
     * 超级管理员权限的ID
     */
    Long SUPER_PERM_ID = 0L;

    enum RoleType implements INumberEnum {
        BUILDIN(0, "内置类型"),
        CUSTOMER(1, "自建类型");

        private Integer code;
        private String desc;

        RoleType(Integer code, String desc) {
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

    enum Status implements INumberEnum {
        INVALID_STATUS1(-1, "无效状态1. 用于老表(ADM_USER,ADM_ORGANIZE)等"),
        INVALID_STATUS2(0, "无效状态2. 用于新表(ADM2_ROLE,ADM2_PERMISSION)等"),
        VALID_STATUS1(0, "有效状态1. 用于老表(ADM_USER,ADM_ORGANIZE)等"),
        VALID_STATUS2(1, "有效状态2. 用于新表(ADM2_ROLE,ADM2_PERMISSION)等");

        private Integer code;
        private String desc;

        Status(Integer code, String desc) {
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
     * 认证类型枚举
     */
    enum AuthTypeEnum implements INumberEnum {

        AUTH_TYPE_JDBC(1, "JDBC认证"),
        AUTH_TYPE_LDAP(2, "LDAP认证"),
        AUTH_TYPE_LDAP_KEY(3, "LDAP+KEY认证");

        private Integer code;
        private String desc;

        AuthTypeEnum(Integer code, String desc) {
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
     * 认证类型错误
     */
    enum AuthErrorEnum implements INumberEnum {
        AUTH_TYPE_WRONG(1001, "认证类型不识别"),
        PARAM_IS_NULL(1002, "认证参数为空"),
        AUTH_TYPE_NOT_MATCH(1003, "认证方式或密码与账户不匹配"),

        ACCOUNT_IS_BLANK(2001, "请输入登录名、手机号、邮箱"),
        PASSWOR_IS_BLANK(2002, "密码为空"),
        ACCOUNT_NOT_EXIST(2003, "登录名、手机号或邮箱不存在"),
        LOGINNAME_NOT_EXIST(2004, "登录名不存在"),
        ACCOUNT_INVALID(2005, "用户名无效"),
        PASSWOR_NOT_MATCH(2006, "账户、密码不匹配"),

        LDAP_ERROR(3000, "LDAP认证失败"),

        MICKEY_ERROR(4000, "MICKEY错误");

        private Integer code;
        private String desc;

        AuthErrorEnum(Integer code, String desc) {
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
