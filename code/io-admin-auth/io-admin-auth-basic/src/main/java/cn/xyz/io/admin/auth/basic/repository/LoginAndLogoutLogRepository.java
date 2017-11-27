package cn.xyz.io.admin.auth.basic.repository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import cn.xyz.io.admin.auth.api.dto.Adm2UserLoginLogDTO;
import cn.xyz.io.admin.auth.api.dto.Adm2UserLogoutLogDTO;
import cn.xyz.io.admin.auth.basic.entity.Adm2UserLoginLog;
import cn.xyz.io.admin.auth.basic.entity.Adm2UserLogoutLog;
import cn.xyz.io.admin.auth.basic.repository.dao.Adm2UserLoginLogDAO;
import cn.xyz.io.admin.auth.basic.repository.dao.Adm2UserLogoutLogDAO;
import cn.xyz.io.admin.auth.basic.utils.CommonUtils;

/**
 * 登录、登出日志数据仓库类
 * @author zhangpeng0913
 * @date 2017/5/19.
 */
@Repository
public class LoginAndLogoutLogRepository {

	@Autowired
	private Adm2UserLoginLogDAO adm2UserLoginLogDAO;

	@Autowired
	private Adm2UserLogoutLogDAO adm2UserLogoutLogDAO;

	public Long saveAdm2UserLoginLog(Adm2UserLoginLogDTO adm2UserLoginLogDTO) {
		Adm2UserLoginLog adm2UserLoginLog = CommonUtils.beanConvert(adm2UserLoginLogDTO, Adm2UserLoginLog.class);

		if (null != adm2UserLoginLogDTO.getLoginLogId()) {
			this.adm2UserLoginLogDAO.updateByPrimaryKeySelective(adm2UserLoginLog);
		} else {
			this.adm2UserLoginLogDAO.insertSelective(adm2UserLoginLog);
		}

		return adm2UserLoginLog.getLoginLogId();
	}

	public Long saveAdm2UserLogoutLog(Adm2UserLogoutLogDTO adm2UserLogoutLogDTO) {
		Adm2UserLogoutLog adm2UserLogoutLog = CommonUtils.beanConvert(adm2UserLogoutLogDTO, Adm2UserLogoutLog.class);

		if (null != adm2UserLogoutLogDTO.getLogoutLogId()) {
			this.adm2UserLogoutLogDAO.updateByPrimaryKeySelective(adm2UserLogoutLog);
		} else {
			this.adm2UserLogoutLogDAO.insertSelective(adm2UserLogoutLog);
		}

		return adm2UserLogoutLog.getLogoutLogId();
	}
}
