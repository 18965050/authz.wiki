package cn.xyz.io.admin.auth.basic.impl;

import java.util.Date;
import java.util.UUID;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import cn.xyz.io.admin.auth.api.LoginAndLogoutLogProvider;
import cn.xyz.io.admin.auth.api.dto.Adm2UserLoginLogDTO;
import cn.xyz.io.admin.auth.api.dto.Adm2UserLogoutLogDTO;

/**
 * @author zhangpeng0913
 * @date 2017/5/19.
 */
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = { "classpath:/spring/unit-test.xml" })
public class LoginAndLogoutLogProviderTest {
    @Autowired
    private LoginAndLogoutLogProvider loginAndLogoutLogProvider;

    @Test
    public void testSaveAdm2UserLoginLogFull() {
        Adm2UserLoginLogDTO adm2UserLoginLogDTO = new Adm2UserLoginLogDTO();
        adm2UserLoginLogDTO.setUserId(1001L);
        adm2UserLoginLogDTO.setGsId(UUID.randomUUID().toString());
        adm2UserLoginLogDTO.setLoginTime(new Date());
        adm2UserLoginLogDTO.setLoginType(0);
        adm2UserLoginLogDTO.setLoginResult(0);
        adm2UserLoginLogDTO.setFromApp(0);
        adm2UserLoginLogDTO.setFromUrl("www.xyz.cn");
        adm2UserLoginLogDTO.setFromIp("127.0.0.1");
        adm2UserLoginLogDTO.setExtend("xxxx");
        Long id = loginAndLogoutLogProvider.saveAdm2UserLoginLog(adm2UserLoginLogDTO);
        Assert.assertNotNull(id);
    }

    @Test
    public void testSaveAdm2UserLoginLogPart() {
        Adm2UserLoginLogDTO adm2UserLoginLogDTO = new Adm2UserLoginLogDTO();
        adm2UserLoginLogDTO.setUserId(1001L);
        adm2UserLoginLogDTO.setGsId(UUID.randomUUID().toString());
        adm2UserLoginLogDTO.setLoginTime(new Date());
        adm2UserLoginLogDTO.setLoginType(1);
        adm2UserLoginLogDTO.setFromApp(0);
        Long id = loginAndLogoutLogProvider.saveAdm2UserLoginLog(adm2UserLoginLogDTO);
        Assert.assertNotNull(id);
    }

    @Test
    public void testSaveAdm2UserLogoutLog() {
        Adm2UserLogoutLogDTO adm2UserLogoutLogDTO = new Adm2UserLogoutLogDTO();
        adm2UserLogoutLogDTO.setUserId(1001L);
        adm2UserLogoutLogDTO.setFromIp("127.0.0.1");
        adm2UserLogoutLogDTO.setGsId(UUID.randomUUID().toString());
        adm2UserLogoutLogDTO.setLogoutTime(new Date());
        adm2UserLogoutLogDTO.setLogoutType(2);
        adm2UserLogoutLogDTO.setLogoutResult(2);
        adm2UserLogoutLogDTO.setFromApp(0);
        adm2UserLogoutLogDTO.setFromUrl("www.xyz.cn");
        adm2UserLogoutLogDTO.setExtend("xxxx");
        Long id = loginAndLogoutLogProvider.saveAdm2UserLogoutLog(adm2UserLogoutLogDTO);
        Assert.assertNotNull(id);
    }
}
