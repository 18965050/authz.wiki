package cn.xyz.io.admin.auth.basic.impl;

import cn.xyz.chaos.orm.mybatis.easylist.list.EasyListHelper;
import cn.xyz.chaos.orm.mybatis.easylist.paginator.domain.PageBounds;
import cn.xyz.io.admin.auth.api.AdmUserProvider;
import cn.xyz.io.admin.auth.api.base.dto.PageListDTO;
import cn.xyz.io.admin.auth.api.constant.AuthConstants;
import cn.xyz.io.admin.auth.api.dto.*;
import cn.xyz.io.admin.auth.api.exception.AuthenticationException;
import cn.xyz.io.admin.auth.basic.entity.AdmUserCriteria;
import cn.xyz.io.admin.auth.basic.repository.AdmUserRepository;
import cn.xyz.io.admin.auth.basic.utils.MD5Digester;
import com.focustech.ins.metis.mount.authc.AuthcProvider;
import com.focustech.ins.metis.mount.authc.AuthcResultDTO;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 员工信息服务化接口实现类
 *
 * @author zhangpeng0913
 * @date 2017/5/23.
 */
@Service
public class AdmUserProviderImpl implements AdmUserProvider {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public static final int VALIDATE_STATUS = 0;

    @Autowired
    private AdmUserRepository admUserRepository;

    @Autowired
    private AuthcProvider authcProvider;

    @Override
    public AdmUserDTO queryByUserId(Long userId) {
        AdmUserDTO admUserDTO = admUserRepository.selectByPK(userId);
        fillOrganizeAndRolesInUser(admUserDTO);
        return admUserDTO;
    }

    @Override
    public PageListDTO<AdmUserDTO> pageList(AdmUserQueryDTO queryDTO) {
        if (null == queryDTO) {
            return null;
        }

        if (logger.isDebugEnabled()) {
            logger.debug("查询员工表条件：{}", queryDTO);
        }

        PageBounds pageBounds = EasyListHelper.getPageBounds(queryDTO, queryDTO.getLimit(), queryDTO.getPageIndex());
        PageListDTO<AdmUserDTO> admUserDTOPageListDTO = admUserRepository.pageListExtBySelective(pageBounds);
        if (!admUserDTOPageListDTO.isEmpty()) {
            for (AdmUserDTO item : admUserDTOPageListDTO.getDataList()) {
                fillOrganizeAndRolesInUser(item);
            }
        }

        return admUserDTOPageListDTO;
    }

    private void fillOrganizeAndRolesInUser(AdmUserDTO admUserDTO) {
        AdmOrganizeDTO admOrganizeDTO = admUserRepository.getOrganizeByUserId(admUserDTO.getUserId());
        if (null != admOrganizeDTO) {
            admUserDTO.setOrganizeId(admOrganizeDTO.getOrganizeId());
        }
        List<Adm2RoleDTO> adm2RoleDTOs = admUserRepository.getRolesByUserId(admUserDTO.getUserId());
        if (CollectionUtils.isNotEmpty(adm2RoleDTOs)) {
            Set<Long> roleIds = new HashSet<>();
            for (Adm2RoleDTO adm2RoleDTO : adm2RoleDTOs) {
                roleIds.add(adm2RoleDTO.getRoleId());
            }
            admUserDTO.setRoleIds(roleIds);
        }
    }

    @Transactional
    @Override
    public Long saveAdmUser(AdmUserDTO admUserDTO) {
        return admUserRepository.saveAdmUser(admUserDTO);
    }

    @Override
    public AdmOrganizeDTO getOrganizeByUserId(Long userId) {
        if (userId == null) {
            return null;
        }

        return admUserRepository.getOrganizeByUserId(userId);
    }

    @Override
    public List<Adm2RoleDTO> getRolesByUserId(Long userId) {
        if (userId == null) {
            return null;
        }

        return admUserRepository.getRolesByUserId(userId);
    }

    @Override
    public void saveAdmUserRoleRelate(Long userId, Set<Long> roleIds, Long modifier) {
        if (userId == null) {
            return;
        }
        admUserRepository.saveAdmUserRoleRelate(userId, roleIds, modifier);
    }

    @Override
    public void saveAdmUserOrganizeRelate(Long userId, Long organizeId) {
        if (userId == null || organizeId == null) {
            return;
        }
        admUserRepository.saveAdmUserOrganizeRelate(userId, organizeId);
    }

    /**
     * 如果认证成功，并且 Adm3User 表中有指定记录，则返回用户信息；否则返回null
     *
     * @param admUserDTO 用户信息。
     *            <p>
     *            authType为1时，需要指定 loginname（对应 JDBC 中的登录名、手机号、邮箱三者任意一个） 、password（JDBC 中的密码）;
     *            </p>
     *            <p>
     *            authType为2时，需要指定 loginname（登录名）、password（域账号的密码）;
     *            </p>
     *            <p>
     *            authType为3时，需要指定 loginname（登录名）、password（域账号的密码）、dynamickey（mickey）;
     *            </p>
     * @param authType 认证类型：1-JDBC认证、2-LDAP认证、3-LDAP+KEY认证
     * @return
     */
    @Override
    public AdmUserDTO doAuthentication(AdmUserDTO admUserDTO, Integer authType) throws AuthenticationException {
        if (null == authType) {
            logger.error(AuthConstants.AuthErrorEnum.AUTH_TYPE_WRONG.getDesc());
            throw new AuthenticationException(AuthConstants.AuthErrorEnum.AUTH_TYPE_WRONG);
        }

        if (null == admUserDTO) {
            logger.error(AuthConstants.AuthErrorEnum.PARAM_IS_NULL.getDesc());
            throw new AuthenticationException(AuthConstants.AuthErrorEnum.PARAM_IS_NULL);
        }

        try {
            if (AuthConstants.AuthTypeEnum.AUTH_TYPE_JDBC.getCode().intValue() == authType.intValue()) {
                AdmUserDTO record = authWithJdbc(admUserDTO);
                if (record.getAuthLevel() != AuthConstants.AuthTypeEnum.AUTH_TYPE_JDBC.getCode().intValue()) {
                    throw new AuthenticationException(AuthConstants.AuthErrorEnum.AUTH_TYPE_NOT_MATCH);
                }
                return record;
            } else if (AuthConstants.AuthTypeEnum.AUTH_TYPE_LDAP.getCode().intValue() == authType.intValue()) {
                AdmUserDTO record = authWithJdbcAndLdap(admUserDTO);
                if (record.getAuthLevel() != AuthConstants.AuthTypeEnum.AUTH_TYPE_LDAP.getCode().intValue()) {
                    throw new AuthenticationException(AuthConstants.AuthErrorEnum.AUTH_TYPE_NOT_MATCH);
                }
                return record;
            } else if (AuthConstants.AuthTypeEnum.AUTH_TYPE_LDAP_KEY.getCode().intValue() == authType.intValue()) {
                AdmUserDTO record = authWithJdbcAndLdapAndKey(admUserDTO);
                if (record.getAuthLevel() != AuthConstants.AuthTypeEnum.AUTH_TYPE_LDAP_KEY.getCode().intValue()) {
                    throw new AuthenticationException(AuthConstants.AuthErrorEnum.AUTH_TYPE_NOT_MATCH);
                }
                return record;
            } else {
                logger.error(AuthConstants.AuthErrorEnum.AUTH_TYPE_WRONG.getDesc());
                throw new AuthenticationException(AuthConstants.AuthErrorEnum.AUTH_TYPE_WRONG);
            }
        } catch (AuthenticationException e) {
            logger.error(e.getMessage());
            throw e;
        }
    }

    /**
     * JDBC 认证
     *
     * @param admUserDTO
     * @return
     * @throws AuthenticationException
     */
    private AdmUserDTO authWithJdbc(AdmUserDTO admUserDTO) throws AuthenticationException {
        AdmUserDTO record = getValidAdmRecord(admUserDTO);

        if (StringUtils.isBlank(admUserDTO.getPassword())) {
            throw new AuthenticationException(AuthConstants.AuthErrorEnum.PASSWOR_IS_BLANK);
        }

        // 数据库中的密码使用了 MD5 数字签名
        MD5Digester md5Digester = new MD5Digester();
        try {
            if (!md5Digester.matches(admUserDTO.getPassword(), record.getPassword())) {
                throw new AuthenticationException(AuthConstants.AuthErrorEnum.PASSWOR_NOT_MATCH);
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new AuthenticationException(AuthConstants.AuthErrorEnum.PASSWOR_NOT_MATCH);
        }
        return record;
    }

    /**
     * JDBC + LDAP 认证
     *
     * @param admUserDTO
     * @return
     * @throws AuthenticationException
     */
    private AdmUserDTO authWithJdbcAndLdap(AdmUserDTO admUserDTO) throws AuthenticationException {
        AdmUserDTO record = getValidAdmRecord(admUserDTO);

        // 此时的loginname、password即是域账户名、域密码
        AuthcResultDTO authcResultDTO = authcProvider.domainAccountAuthc(admUserDTO.getLoginname(),
                admUserDTO.getPassword());
        if (authcResultDTO.isSuccess()) {
            return record;
        } else {
            throw new AuthenticationException(AuthConstants.AuthErrorEnum.LDAP_ERROR, authcResultDTO.getMessage());
        }
    }

    /**
     * JDBC + LDAP + MICKEY 认证
     *
     * @param admUserDTO
     * @return
     * @throws AuthenticationException
     */
    private AdmUserDTO authWithJdbcAndLdapAndKey(AdmUserDTO admUserDTO) throws AuthenticationException {
        AdmUserDTO record = authWithJdbcAndLdap(admUserDTO);

        AuthcResultDTO authcResultDTO = authcProvider.micKeyAuthc20(admUserDTO.getLoginname(),
                admUserDTO.getDynamickey());
        if (authcResultDTO.isSuccess()) {
            return record;
        } else {
            throw new AuthenticationException(AuthConstants.AuthErrorEnum.MICKEY_ERROR, authcResultDTO.getMessage());
        }
    }

    /**
     * 根据 AdmUserDTO 中的 loginname 查找有效记录。loginname可以是登录名、邮箱、手机号三者任意一个值即可。
     *
     * @param admUserDTO
     * @return
     * @throws AuthenticationException
     */
    @Override
    public AdmUserDTO getValidAdmRecord(AdmUserDTO admUserDTO) throws AuthenticationException {
        // Loginname可以是登录名、邮箱、手机号三者任意一个值即可
        if (StringUtils.isBlank(admUserDTO.getLoginname())) {
            throw new AuthenticationException(AuthConstants.AuthErrorEnum.ACCOUNT_IS_BLANK);
        }

        // 尝试查看JDBC中有没有记录中的登录名、邮箱、手机号任意一项匹配loginname
        AdmUserDTO record = selectByKey(admUserDTO.getLoginname());
        if (record == null) {
            throw new AuthenticationException(AuthConstants.AuthErrorEnum.ACCOUNT_NOT_EXIST);
        }

        return record;
    }

    /**
     * 登录名、邮箱、手机号任意一项作为 key 去查询员工表
     *
     * @param key
     * @return
     */
    private AdmUserDTO selectByKey(String key) {
        AdmUserCriteria admUserCriteria = new AdmUserCriteria();
        AdmUserCriteria.Criteria criteriaEmail = admUserCriteria.or();
        criteriaEmail.andEmailEqualTo(key);
        criteriaEmail.andStatusEqualTo(VALIDATE_STATUS);
        AdmUserCriteria.Criteria criteriaMobile = admUserCriteria.or();
        criteriaMobile.andMobileEqualTo(key);
        criteriaMobile.andStatusEqualTo(VALIDATE_STATUS);
        AdmUserCriteria.Criteria criteriaLoginname = admUserCriteria.or();
        criteriaLoginname.andLoginnameEqualTo(key);
        criteriaLoginname.andStatusEqualTo(VALIDATE_STATUS);

        List<AdmUserDTO> admUserDTOs = admUserRepository.selectByCriteria(admUserCriteria);
        if (CollectionUtils.isEmpty(admUserDTOs)) {
            return null;
        }
        return admUserDTOs.get(0);
    }

    @Override
    public List<AdmUserDTO> queryExtBySelective(AdmUserQueryDTO queryDTO) {
        PageBounds pageBounds = EasyListHelper.getPageBounds(queryDTO);
        PageListDTO<AdmUserDTO> admUserPageListDTO = admUserRepository.pageListExtBySelective(pageBounds);
        return admUserPageListDTO.getDataList();
    }

    @Override
    public List<SimpleAdm2UserRoleRelateDTO> queryUserRoleRelationBySelective(Adm2UserRoleRelateQueryDTO queryDTO) {
        PageBounds pageBounds = EasyListHelper.getPageBounds(queryDTO);
        return this.admUserRepository.queryUserRoleRelationBySelective(pageBounds);
    }

    @Override
    public List<SimpleAdm2UserRoleRelateDTO> queryUserRoleRelationBySelective2(Adm2UserRoleRelateQueryDTO queryDTO) {
        List<SimpleAdm2UserRoleRelateDTO> userRoleRelateDTOs = new ArrayList<>();
        PageBounds pageBounds = EasyListHelper.getPageBounds(queryDTO);
        Set<Long> userIds = this.admUserRepository.queryUserIdBySelective(pageBounds);
        if (CollectionUtils.isNotEmpty(userIds)) {
            userIds.forEach((userId) -> {
                Adm2UserRoleRelateQueryDTO queryDTO2 = new Adm2UserRoleRelateQueryDTO();
                queryDTO2.setUserIdEq(userId);
                PageBounds pageBounds2 = EasyListHelper.getPageBounds(queryDTO2);
                List<SimpleAdm2UserRoleRelateDTO> userRoleRelateDTOList = admUserRepository
                        .queryUserRoleRelationBySelective(pageBounds2);
                if (CollectionUtils.isNotEmpty(userRoleRelateDTOList)) {
                    userRoleRelateDTOs.add(userRoleRelateDTOList.get(0));
                }
            });
        }
        return userRoleRelateDTOs;
    }
}
