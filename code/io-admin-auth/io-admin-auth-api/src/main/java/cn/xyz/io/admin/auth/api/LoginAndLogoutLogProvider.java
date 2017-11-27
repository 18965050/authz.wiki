package cn.xyz.io.admin.auth.api;

import cn.xyz.io.admin.auth.api.dto.Adm2UserLoginLogDTO;
import cn.xyz.io.admin.auth.api.dto.Adm2UserLogoutLogDTO;

/**
 * 登录、登出日志服务化接口
 * @author zhangpeng0913
 * @date 2017/5/19.
 */
public interface LoginAndLogoutLogProvider {

    /**
     * 保存登录日志记录
     * @param adm2UserLoginLogDTO
     * @return
     */
	Long saveAdm2UserLoginLog(Adm2UserLoginLogDTO adm2UserLoginLogDTO);

    /**
     * 保存登出日志记录
     * @param adm2UserLogoutLogDTO
     * @return
     */
	Long saveAdm2UserLogoutLog(Adm2UserLogoutLogDTO adm2UserLogoutLogDTO);
}
