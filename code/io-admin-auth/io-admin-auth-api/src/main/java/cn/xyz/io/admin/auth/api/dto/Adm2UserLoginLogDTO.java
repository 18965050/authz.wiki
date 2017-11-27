package cn.xyz.io.admin.auth.api.dto;

import java.util.Date;

import cn.xyz.io.admin.auth.api.base.dto.AuditDTO;

@SuppressWarnings("serial")
public class Adm2UserLoginLogDTO extends AuditDTO {

	private Long loginLogId;

	private Long userId;

	private String gsId;

	private Date loginTime;

	private Integer loginType;

	private Integer loginResult;

	private Integer fromApp;

	private String fromUrl;

	private String fromIp;

	private String extend;

	public Long getLoginLogId() {
		return loginLogId;
	}

	public void setLoginLogId(Long loginLogId) {
		this.loginLogId = loginLogId;
	}

	public Long getUserId() {
		return userId;
	}

	public void setUserId(Long userId) {
		this.userId = userId;
	}

	public String getGsId() {
		return gsId;
	}

	public void setGsId(String gsId) {
		this.gsId = gsId;
	}

	public Date getLoginTime() {
		return loginTime;
	}

	public void setLoginTime(Date loginTime) {
		this.loginTime = loginTime;
	}

	public Integer getLoginType() {
		return loginType;
	}

	public void setLoginType(Integer loginType) {
		this.loginType = loginType;
	}

	public Integer getLoginResult() {
		return loginResult;
	}

	public void setLoginResult(Integer loginResult) {
		this.loginResult = loginResult;
	}

	public Integer getFromApp() {
		return fromApp;
	}

	public void setFromApp(Integer fromApp) {
		this.fromApp = fromApp;
	}

	public String getFromUrl() {
		return fromUrl;
	}

	public void setFromUrl(String fromUrl) {
		this.fromUrl = fromUrl;
	}

	public String getFromIp() {
		return fromIp;
	}

	public void setFromIp(String fromIp) {
		this.fromIp = fromIp;
	}

	public String getExtend() {
		return extend;
	}

	public void setExtend(String extend) {
		this.extend = extend;
	}
}
