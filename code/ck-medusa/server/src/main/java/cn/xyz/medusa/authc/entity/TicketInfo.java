package cn.xyz.medusa.authc.entity;

import java.io.Serializable;

/**
 * Ticket 信息
 */
public class TicketInfo implements Serializable {
    private static final long serialVersionUID = 1118881639162476923L;

    private String ticket;
    private String GsId;

    public String getTicket() {
        return ticket;
    }

    public void setTicket(String ticket) {
        this.ticket = ticket;
    }

    public String getGsId() {
        return GsId;
    }

    public void setGsId(String gsId) {
        GsId = gsId;
    }
}
