package cn.xyz.medusa.dto;

import java.util.Date;

/**
 * TODO: 实体中具体参数待定 ServerTokenInfoDTO 中含有登录信息和Ticket相关信息
 * @author zhangpeng0913
 * @date 2017/5/16.
 */
@SuppressWarnings("serial")
public class ServerTokenInfoDTO extends CommonTokenInfoDTO {
    // 用户登录方式
    private Integer loginType;

    // Ticket
    private String ticket;

    // Ticket有效期，单位毫秒
    private Long ticketLife;

    // 应答时间（Ticket有效期从此刻开始计算）
    private Date responseTime;

    // aliveTouch时间间隔
    private Long aliveTouchTimeInterval;

    /**
     * <pre>
     * global server sessionId.
     * 原本server在登录前和登录后会生成两个不同的session, 其sessinId和gsid存在对应关系.
     * 现简便起见, 登录前后为同一个session, sessinId即为gsid
     * </pre>
     */
    private String gsId;

    public Integer getLoginType() {
        return loginType;
    }

    public void setLoginType(Integer loginType) {
        this.loginType = loginType;
    }

    public String getTicket() {
        return ticket;
    }

    public void setTicket(String ticket) {
        this.ticket = ticket;
    }

    public Long getTicketLife() {
        return ticketLife;
    }

    public void setTicketLife(Long ticketLife) {
        this.ticketLife = ticketLife;
    }

    public Date getResponseTime() {
        return responseTime;
    }

    public void setResponseTime(Date responseTime) {
        this.responseTime = responseTime;
    }

    public String getGsId() {
        return gsId;
    }

    public void setGsId(String gsId) {
        this.gsId = gsId;
    }

    public Long getAliveTouchTimeInterval() {
        return aliveTouchTimeInterval;
    }

    public void setAliveTouchTimeInterval(Long aliveTouchTimeInterval) {
        this.aliveTouchTimeInterval = aliveTouchTimeInterval;
    }

    @Override
    public String toString() {
        return "ServerTokenInfoDTO{" + "loginType=" + loginType + ", version=" + version + ", ticket='" + ticket + '\''
                + ", appId='" + appId + '\'' + ", ticketLife=" + ticketLife + ", url='" + url + '\'' + ", responseTime="
                + responseTime + '}';
    }
}
