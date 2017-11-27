package cn.xyz.medusa.utils;

/**
 * <pre>
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年5月19日 上午11:55:05
 * 
 */

public class StringUtils {

    public static boolean isBlank(CharSequence cs) {
        int strLen;
        if (cs == null || (strLen = cs.length()) == 0) {
            return true;
        }
        for (int i = 0; i < strLen; i++) {
            if (Character.isWhitespace(cs.charAt(i)) == false) {
                return false;
            }
        }
        return true;
    }

    public static boolean isNotBlank(CharSequence cs) {
        return !StringUtils.isBlank(cs);
    }

}
