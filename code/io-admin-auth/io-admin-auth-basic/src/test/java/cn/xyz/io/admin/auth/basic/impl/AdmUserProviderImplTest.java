package cn.xyz.io.admin.auth.basic.impl;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import cn.xyz.chaos.orm.generator.CollectionUtils;
import cn.xyz.io.admin.auth.api.AdmUserProvider;
import cn.xyz.io.admin.auth.api.base.dto.PageListDTO;
import cn.xyz.io.admin.auth.api.constant.AuthConstants;
import cn.xyz.io.admin.auth.api.dto.Adm2RoleDTO;
import cn.xyz.io.admin.auth.api.dto.AdmOrganizeDTO;
import cn.xyz.io.admin.auth.api.dto.AdmUserDTO;
import cn.xyz.io.admin.auth.api.dto.AdmUserQueryDTO;
import cn.xyz.io.admin.auth.api.exception.AuthenticationException;
import cn.xyz.io.admin.auth.api.util.PrintUtils;

/**
 * @author xxxxxx
 * @date 2017/5/23.
 */
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = { "classpath:/spring/unit-test.xml" })
public class AdmUserProviderImplTest {

    private static final Logger logger = LoggerFactory.getLogger(AdmUserProviderImplTest.class);

    @Autowired
    private AdmUserProvider admUserProvider;

    @Test
    public void testQueryByPK() {
        AdmUserDTO admUserDTO = admUserProvider.queryByUserId(1139L);
        System.out.println(admUserDTO.getName());
    }

    @Test
    public void testPageList() throws ParseException {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date[] dates = new Date[2];
        dates[0] = sdf.parse("2012-02-29 00:00:00");
        dates[1] = sdf.parse("2012-03-19 00:00:00");

        AdmUserQueryDTO queryDTO = new AdmUserQueryDTO();
        queryDTO.setNameLike("赵");
        queryDTO.setModifyTimeGt(dates[0]);
        queryDTO.setModifyTimeLt(dates[1]);
        queryDTO.setPageIndex(1);

        logger.debug("查询条件：{}", PrintUtils.toString(queryDTO));

        PageListDTO<AdmUserDTO> records = admUserProvider.pageList(queryDTO);
        Assert.assertNotNull(records);
        for (AdmUserDTO item : records.getDataList()) {
            logger.debug("查询结果：{}", PrintUtils.toString(item));
        }
    }

    @Test
    public void testSaveAdmUser() {
        /* 测试更新记录 */
        AdmUserDTO updateRecord = new AdmUserDTO();
        updateRecord.setUserId(1139L);
        updateRecord.setEmail("zhangpeng0913@xyz.cn");
        Long updateRecordId = admUserProvider.saveAdmUser(updateRecord);
        Assert.assertNotNull(updateRecordId);

        /* 测试插入记录 */
        AdmUserDTO insertRecord = new AdmUserDTO();
        insertRecord.setLoginname("just4test");
        insertRecord.setPassword("xxxxxx");
        insertRecord.setEmail("just4test@xyz.cn");
        insertRecord.setAuthLevel(1);
        insertRecord.setStatus(-1);
        Long insertRecordId = admUserProvider.saveAdmUser(insertRecord);
        Assert.assertNotNull(insertRecordId);
    }

    @Test
    public void testGetOrganizeByUserId() {
        AdmOrganizeDTO admOrganizeDTO = admUserProvider.getOrganizeByUserId(1139L);
        Assert.assertNotNull(admOrganizeDTO);
    }

    @Test
    public void testGetRolesByUserId() {
        List<Adm2RoleDTO> adm2RoleDTOs = admUserProvider.getRolesByUserId(1139L);
        Assert.assertTrue(CollectionUtils.isEmpty(adm2RoleDTOs));
    }

    @Test
    public void testDoAuthenticationInJdbc() {
        AdmUserDTO admUserDTO = new AdmUserDTO();
        admUserDTO.setLoginname("normal");
        admUserDTO.setPassword("ins1234");

        try {
            AdmUserDTO result = admUserProvider.doAuthentication(admUserDTO,
                    AuthConstants.AuthTypeEnum.AUTH_TYPE_JDBC.getCode());
            if (null == result) {
                System.out.println("认证失败");
            }

            System.out.println("认证成功");
        } catch (AuthenticationException e) {
            Assert.fail(e.getMessage());
        }
    }

    @Test
    public void testDoAuthenticationInLdap() {
        AdmUserDTO admUserDTO = new AdmUserDTO();
        admUserDTO.setLoginname("xxxxxx");
        admUserDTO.setPassword("xxxxxx");
        try {
            AdmUserDTO result = admUserProvider.doAuthentication(admUserDTO,
                    AuthConstants.AuthTypeEnum.AUTH_TYPE_LDAP.getCode());
            if (null == result) {
                System.out.println("认证失败");
            }

            System.out.println("认证成功");
        } catch (AuthenticationException e) {
            Assert.fail(e.getMessage());
        }
    }

    @Test
    public void testDoAuthenticationInMickey() {
        AdmUserDTO admUserDTO = new AdmUserDTO();
        admUserDTO.setLoginname("xxxxxx");
        admUserDTO.setPassword("xxxxxx");
        admUserDTO.setDynamickey("xxxxxx");

        try {
            AdmUserDTO result = admUserProvider.doAuthentication(admUserDTO,
                    AuthConstants.AuthTypeEnum.AUTH_TYPE_LDAP_KEY.getCode());
            if (null == result) {
                System.out.println("认证失败");
            }

            System.out.println("认证成功");
        } catch (AuthenticationException e) {
            Assert.fail(e.getMessage());
        }
    }
}
