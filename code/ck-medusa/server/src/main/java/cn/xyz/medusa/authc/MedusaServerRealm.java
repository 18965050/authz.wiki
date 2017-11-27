package cn.xyz.medusa.authc;

import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.apache.shiro.authc.AuthenticationException;
import org.apache.shiro.authc.AuthenticationInfo;
import org.apache.shiro.authc.AuthenticationToken;
import org.apache.shiro.authz.AuthorizationInfo;
import org.apache.shiro.authz.SimpleAuthorizationInfo;
import org.apache.shiro.subject.PrincipalCollection;
import org.springframework.beans.factory.annotation.Autowired;

import cn.xyz.io.admin.auth.api.dto.Adm2RoleDTO;
import cn.xyz.io.admin.auth.api.dto.AdmUserDTO;
import cn.xyz.medusa.authc.entity.UserInfo;
import cn.xyz.medusa.authc.entity.WithPasswordToken;
import cn.xyz.medusa.service.AuthService;
import cn.xyz.medusa.shiro.AbstractMedusaRealm;
import cn.xyz.medusa.utils.AuthzCacheUtils;

/**
 * <pre>
 * Server AuthorizingRealm
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年8月3日 上午9:24:43
 * 
 */
public class MedusaServerRealm extends AbstractMedusaRealm {

    @Autowired
    private AuthService authService;

    public MedusaServerRealm() {
        super();
    }

    @Override
    protected void onInit() {
        super.onInit();
        this.setName("medusa-server");
        this.setAuthenticationTokenClass(WithPasswordToken.class);
    }

    @Override
    protected AuthorizationInfo doGetAuthorizationInfo(PrincipalCollection principals) {
        UserInfo userInfo = (UserInfo) principals.getPrimaryPrincipal();
        SimpleAuthorizationInfo authorizationInfo = new SimpleAuthorizationInfo();
        Optional<AdmUserDTO> optionalAdmUser = Optional.ofNullable(AuthzCacheUtils.getCachedUser(userInfo.getId()));
        Map<Long, Adm2RoleDTO> roleDTOMap = AuthzCacheUtils.getCachedRoles();
        Optional<Set<Long>> optionalRoleIds = Optional
                .ofNullable(optionalAdmUser.orElse(new AdmUserDTO()).getRoleIds());
        optionalRoleIds.ifPresent(roleIds -> {
            for (Long roleId : roleIds) {
                if (roleDTOMap.containsKey(roleId)) {
                    authorizationInfo.addRole(roleDTOMap.get(roleId).getKey());
                }
            }
        });
        return authorizationInfo;
    }

    @Override
    protected AuthenticationInfo doRealGetAuthenticationInfo(AuthenticationToken token) throws AuthenticationException {
        return authService.getAuthInfo(token, getName());
    }

    @Override
    protected void doLoadUserCache(Object principal) {
        UserInfo userInfo = (UserInfo) principal;
        this.getMedusaCacheLoader().loadAndGetSingleUserCache(userInfo.getId());
    }

}
