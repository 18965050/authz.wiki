package cn.xyz.io.admin.auth.api;

import java.util.List;
import java.util.Set;

import cn.xyz.io.admin.auth.api.base.dto.PageListDTO;
import cn.xyz.io.admin.auth.api.dto.Adm2RoleDTO;
import cn.xyz.io.admin.auth.api.dto.Adm2UserRoleRelateQueryDTO;
import cn.xyz.io.admin.auth.api.dto.AdmOrganizeDTO;
import cn.xyz.io.admin.auth.api.dto.AdmUserDTO;
import cn.xyz.io.admin.auth.api.dto.AdmUserQueryDTO;
import cn.xyz.io.admin.auth.api.dto.SimpleAdm2UserRoleRelateDTO;
import cn.xyz.io.admin.auth.api.exception.AuthenticationException;

/**
 * 员工信息服务化接口
 * @author zhangpeng0913
 * @date 2017/5/22.
 */
public interface AdmUserProvider {

    /**
     * 返回员工表中指定 userId 对应的记录
     * @param userId
     * @return
     */
    AdmUserDTO queryByUserId(Long userId);

    /**
     * 返回员工表中满足查询条件的分页列表记录
     * @param queryDTO
     * @return
     */
    PageListDTO<AdmUserDTO> pageList(AdmUserQueryDTO queryDTO);

    List<AdmUserDTO> queryExtBySelective(AdmUserQueryDTO queryDTO);

    List<SimpleAdm2UserRoleRelateDTO> queryUserRoleRelationBySelective(Adm2UserRoleRelateQueryDTO queryDTO);

    /**
     * <pre>
     * 和queryUserRoleRelationBySelective的区别在于:
     * queryUserRoleRelationBySelective: 只在ADM2_USER_ROLE_RELATE查询满足条件的记录,并按用户分组(用户绑定角色)
     * queryUserRoleRelationBySelective2: 先在ADM2_USER_ROLE_RELATE表中查询满足条件的用户记录, 再根据每个用户查询用户绑定的角色
     * </pre>
     *
     * @param queryDTO
     * @return
     */
    List<SimpleAdm2UserRoleRelateDTO> queryUserRoleRelationBySelective2(Adm2UserRoleRelateQueryDTO queryDTO);

    /**
     * 在员工表中插入或更新一条记录
     * <p>
     * 返回为 null 表示失败
     * </p>
     * <p>
     * 如果 userId 不为空，视为更新操作；反之视为插入操作
     * </p>
     * @param admUserDTO
     * @return
     */
    Long saveAdmUser(AdmUserDTO admUserDTO);

    /**
     * 根据用户ID查询其组织信息
     * @param userId
     * @return
     */
    AdmOrganizeDTO getOrganizeByUserId(Long userId);

    /**
     * 根据用户ID查询其角色信息
     * @param userId
     * @return
     */
    List<Adm2RoleDTO> getRolesByUserId(Long userId);

    /**
     * 建立员工表记录和角色表记录的关联关系
     * @param userId
     * @param roleIds
     * @return
     */
    void saveAdmUserRoleRelate(Long userId, Set<Long> roleIds, Long modifier);

    /**
     * 建立员工表记录和组织表记录的关联关系
     * @param userId
     * @param roleId
     * @return
     */
    void saveAdmUserOrganizeRelate(Long userId, Long organizeId);

    /**
     * 如果认证成功，并且 Adm3User 表中有指定记录，则返回用户信息；否则返回null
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
    AdmUserDTO doAuthentication(AdmUserDTO admUserDTO, Integer authType) throws AuthenticationException;

    /**
     * 根据 admUserDTO 中的参数（可以是登录名、邮箱、手机号三者任意）查询是否有有效记录：有返回完整记录，没有返回 null
     * @param admUserDTO
     * @return
     * @throws AuthenticationException
     */
    AdmUserDTO getValidAdmRecord(AdmUserDTO admUserDTO) throws AuthenticationException;
}
