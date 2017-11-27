package cn.xyz.io.admin.auth.api.exception;

import cn.xyz.chaos.orm.generator.StringUtils;
import cn.xyz.io.admin.auth.api.constant.AuthConstants;

/**
 * @author zhangpeng0913
 * @date 2017/5/23.
 */
public class AuthenticationException extends Exception {

    private AuthConstants.AuthErrorEnum type;

    public AuthenticationException() {
        super();
    }

    public AuthenticationException(AuthConstants.AuthErrorEnum type) {
        super(type.getDesc());
        this.type = type;
    }

    public AuthenticationException(AuthConstants.AuthErrorEnum type, String message) {
        super(message);
        this.type = type;
    }

    public AuthConstants.AuthErrorEnum getType() {
        return type;
    }

    @Override
    public String getMessage() {
        if (StringUtils.isNotBlank(super.getMessage())) {
            return super.getMessage();
        } else {
            return type.getDesc();
        }
    }
}
