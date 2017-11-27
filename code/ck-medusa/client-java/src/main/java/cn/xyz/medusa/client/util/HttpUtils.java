package cn.xyz.medusa.client.util;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Map;

import org.apache.http.HttpEntity;
import org.apache.http.client.ClientProtocolException;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.methods.HttpUriRequest;
import org.apache.http.client.utils.URIBuilder;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.protocol.HTTP;
import org.apache.http.util.EntityUtils;

import cn.xyz.chaos.mvc.web.api.BaseResponseDTO;
import cn.xyz.medusa.utils.FrontendAppHelper;

/**
 * <pre>
 * HTTP请求工具类
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年6月1日 下午1:26:39
 * 
 */
@SuppressWarnings("serial")
public class HttpUtils {

    enum ReqMethod {
        GET,
        POST
    };

    /**
     * <pre>
     * Http Get请求
     * 这个地方使用有缺陷, 如果BaseResponseDTO中的data有泛型类型, 则不可使用
     * </pre>
     * 
     * @param param
     * @return
     * @throws HttpException
     */
    public static <T> BaseResponseDTO<T> doGet(HttpParam param, Class<T> clz/* BaseResponseDTO中的data对应的class */)
            throws HttpException {
        return doExec(param, clz, ReqMethod.GET);
    }

    public static <T> BaseResponseDTO<T> doPost(HttpParam param, Class<T> clz/* BaseResponseDTO中的data对应的class */)
            throws HttpException {
        return doExec(param, clz, ReqMethod.POST);
    }

    private static <T> BaseResponseDTO<T> doExec(HttpParam param, Class<T> clz/* BaseResponseDTO中的data对应的class */,
            ReqMethod reqMethod) throws HttpException {
        BaseResponseDTO<T> resDTO = new BaseResponseDTO<T>();
        Map<String, Object> map = null;
        CloseableHttpClient httpclient = HttpClients.createDefault();
        try {
            URIBuilder uriBuilder = new URIBuilder().setScheme(param.getScheme()).setHost(param.getHost())
                    .setPort(param.getPort()).setPath(param.getPath());
            Map<String, String> paramMap = param.getParamMap();
            if (reqMethod.equals(ReqMethod.GET) && null != paramMap && paramMap.size() > 0) {
                for (Map.Entry<String, String> entry : paramMap.entrySet()) {
                    uriBuilder.setParameter(entry.getKey(), entry.getValue());
                }
            }
            URI uri = uriBuilder.build();
            HttpUriRequest request = null;
            if (reqMethod.equals(ReqMethod.GET)) {
                request = new HttpGet(uri);
            } else if (reqMethod.equals(ReqMethod.POST)) {
                request = new HttpPost(uri);
                ((HttpPost) request).setHeader("Content-Type", "application/json");
                if (null != paramMap && paramMap.size() > 0) {
                    StringEntity strEntity = new StringEntity(paramMap.values().toArray(new String[0])[0], "UTF-8");
                    ((HttpPost) request).setEntity(strEntity);
                }
            }

            CloseableHttpResponse httpResponse = httpclient.execute(request);
            HttpEntity entity = httpResponse.getEntity();
            String resJson = EntityUtils.toString(entity, HTTP.UTF_8);
            map = FrontendAppHelper.fromJson(resJson, Map.class);
            resDTO = FrontendAppHelper.fromJson(resJson, BaseResponseDTO.class);
            Object mapData = map.get("data");
            if (null != mapData && !clz.isAssignableFrom(Map.class)) {
                String jsonData = FrontendAppHelper.toJson(mapData);
                T data = FrontendAppHelper.fromJson(jsonData, clz);
                resDTO.setData(data);
            }
        } catch (URISyntaxException e) {
            throw new HttpException("url语法错误", e);
        } catch (ClientProtocolException e) {
            throw new HttpException("client协议错误", e);
        } catch (IOException e) {
            throw new HttpException("网络错误", e);
        } finally {
            try {
                httpclient.close();
            } catch (Exception e) {
                // ignore
            }
        }
        return resDTO;
    }
}
