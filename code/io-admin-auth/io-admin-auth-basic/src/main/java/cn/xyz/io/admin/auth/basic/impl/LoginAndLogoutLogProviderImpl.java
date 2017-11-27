package cn.xyz.io.admin.auth.basic.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import cn.xyz.io.admin.auth.api.LoginAndLogoutLogProvider;
import cn.xyz.io.admin.auth.api.dto.Adm2UserLoginLogDTO;
import cn.xyz.io.admin.auth.api.dto.Adm2UserLogoutLogDTO;
import cn.xyz.io.admin.auth.basic.repository.LoginAndLogoutLogRepository;

/**
 * 登录、登出日志服务化接口实现类
 * @author zhangpeng0913
 * @date 2017/5/19.
 */
@Service
public class LoginAndLogoutLogProviderImpl implements LoginAndLogoutLogProvider {
	@Autowired
	private LoginAndLogoutLogRepository adm2UserLoginLogRepository;

	@Override
	public Long saveAdm2UserLoginLog(Adm2UserLoginLogDTO adm2UserLoginLogDTO) {
		return adm2UserLoginLogRepository.saveAdm2UserLoginLog(adm2UserLoginLogDTO);
	}

	@Override
	public Long saveAdm2UserLogoutLog(Adm2UserLogoutLogDTO adm2UserLogoutLogDTO) {
		return adm2UserLoginLogRepository.saveAdm2UserLogoutLog(adm2UserLogoutLogDTO);
	}
}
