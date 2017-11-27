package cn.xyz.medusa.dto;

import java.io.Serializable;
import java.util.Date;

/**
 * 登出信息
 */
public class LogoutDTO implements Serializable {

    private static final long serialVersionUID = 6277610040030378979L;

    private Long userId;

    private String userIp;

    private String gsId;

    private Date logoutTime;

    private Integer logoutType;

    private Integer loginResult;

    private Integer fromApp;

    private String fromUrl;

    private String extend;

}
