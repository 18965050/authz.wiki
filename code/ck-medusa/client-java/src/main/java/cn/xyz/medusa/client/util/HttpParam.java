package cn.xyz.medusa.client.util;

import java.util.Map;

/**
 * <pre>
 * HTTP请求参数
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年6月1日 下午1:28:21
 * 
 */

public class HttpParam {

    // 协议
    private String scheme;

    // 域名
    private String host;

    // 端口
    private Integer port;

    // 路径
    private String path;

    // 请求参数
    private Map<String, String> paramMap;

    public String getScheme() {
        return scheme;
    }

    public HttpParam setScheme(String scheme) {
        this.scheme = scheme;
        return this;
    }

    public String getHost() {
        return host;
    }

    public HttpParam setHost(String host) {
        this.host = host;
        return this;
    }

    public Integer getPort() {
        return port;
    }

    public HttpParam setPort(Integer port) {
        this.port = port;
        return this;
    }

    public String getPath() {
        return path;
    }

    public HttpParam setPath(String path) {
        this.path = path;
        return this;
    }

    public Map<String, String> getParamMap() {
        return paramMap;
    }

    public HttpParam setParamMap(Map<String, String> paramMap) {
        this.paramMap = paramMap;
        return this;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(this.scheme).append("://").append(this.host).append(":").append(this.port).append(this.path);
        if (null != this.paramMap && this.paramMap.size() > 0) {
            sb.append("?");
            for (Map.Entry<String, String> entry : this.paramMap.entrySet()) {
                sb.append(entry.getKey()).append("=").append(entry.getValue()).append("&");
            }
            // 去除最后一个"&"
            sb = sb.deleteCharAt(sb.length() - 1);
        }
        return sb.toString();
    }

}
