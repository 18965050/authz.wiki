package cn.xyz.io.admin.auth.api.util;

import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * @author zhangpeng0913
 * @date 2017/8/10.
 */
public class PrintUtils {
    public static String toString(Object object) {
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            return objectMapper.writeValueAsString(object);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
