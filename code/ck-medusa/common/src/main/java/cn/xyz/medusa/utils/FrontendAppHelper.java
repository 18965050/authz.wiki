package cn.xyz.medusa.utils;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.Map;

import javax.servlet.ServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.databind.ObjectMapper;

import cn.xyz.chaos.common.json.IOObjectMapper;
import cn.xyz.chaos.common.utils.SpringContextUtils;

/**
 * @author chaochenghan
 */
public class FrontendAppHelper {

    private static final Logger LOGGER = LoggerFactory.getLogger(FrontendAppHelper.class);
    private static final Object MAPPER_SETTER_LOCK = new Object();

    private static ObjectMapper objectMapper;

    /**
     * 序列化为 Json
     *
     * @param value 需要被序列化的值
     * @return Json String
     */
    public static String toJson(Object value) {
        ObjectMapper mapper = getJsonMapper();
        try {
            return mapper.writeValueAsString(value);
        } catch (IOException e) {
            LOGGER.warn("write to json string error:" + value, e);
            return null;
        }
    }

    /**
     * 反序列化Json 为 POJO 或简单Collection如List<String>.
     *
     * 如果JSON字符串为Null或"null"字符串, 返回Null. 如果JSON字符串为"[]", 返回空集合.
     *
     * @param jsonString
     * @param clazz
     * @return
     */
    public static <T> T fromJson(String jsonString, Class<T> clazz) {
        if (StringUtils.isBlank(jsonString)) {
            return null;
        }
        ObjectMapper mapper = getJsonMapper();
        try {
            return mapper.readValue(jsonString, clazz);
        } catch (IOException e) {
            LOGGER.warn("parse json string error:" + jsonString, e);
            return null;
        }
    }

    public static <T> T fromJson(byte[] jsonBytes, Class<T> clazz) {
        if (jsonBytes == null || !(jsonBytes.length > 0)) {
            return null;
        }
        ObjectMapper mapper = getJsonMapper();
        try {
            return mapper.readValue(jsonBytes, clazz);
        } catch (IOException e) {
            LOGGER.warn("parse json bytes error:" + jsonBytes, e);
            return null;
        }
    }

    /**
     * 取应用内唯一的 用于 Json 序列化的 ObjectMapper<br/>
     * 第一次，会用spring 上下文配置的或（spring 中未配置的情况）会返回一个新的 new ObjectMapper()； <br/>
     * 之后永远与第一次相同
     *
     * @return not null ObjectMapper
     */
    public static ObjectMapper getJsonMapper() {
        if (null != objectMapper) {
            return objectMapper;
        }
        Map<String, ObjectMapper> mappers = SpringContextUtils.getApplicationContext()
                .getBeansOfType(ObjectMapper.class);
        synchronized (MAPPER_SETTER_LOCK) {
            if (objectMapper == null) {
                if (mappers.isEmpty()) {
                    objectMapper = new IOObjectMapper();
                } else {
                    objectMapper = mappers.values().iterator().next();
                }
            }
        }

        return objectMapper;
    }

    /**
     * 将对象以Json方式写回 response
     * @param response response
     * @param body 将以 json 形式作为 response body 的对象
     * @return 是否成功写回
     */
    public static boolean writeJsonResponse(ServletResponse response, Object body) {
        try {
            response.setContentType("application/json; charset=utf-8");
            PrintWriter writer = response.getWriter();
            getJsonMapper().writeValue(writer, body);
        } catch (IOException e) {
            //
            LOGGER.error("response 写回错误", e);
            LOGGER.info("写回内容: {}", body);
            return false;
        }
        return true;
    }

}
