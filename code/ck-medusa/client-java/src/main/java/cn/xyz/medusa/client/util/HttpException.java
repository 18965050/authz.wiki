package cn.xyz.medusa.client.util;

/**
 * <pre>
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年6月1日 下午1:41:51
 * 
 */

public class HttpException extends Exception {

    public HttpException() {
        super();
    }

    public HttpException(String message) {
        super(message);
    }

    public HttpException(String message, Throwable cause) {
        super(message, cause);
    }

    public HttpException(Throwable cause) {
        super(cause);
    }

}
