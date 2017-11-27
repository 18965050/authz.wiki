package cn.xyz.io.admin.auth.api.constant;

/**
 * 数字枚举接口
 * @author lvchenggang
 *
 */
interface INumberEnum {

	Integer getCode();

	String getDesc();
}

/**
 * 字符串枚举接口
 * @author lvchenggang
 *
 */
interface IStringEnum {

	String getValue();

	String getDesc();
}
