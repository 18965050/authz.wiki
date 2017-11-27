package cn.xyz.medusa.shiro;

import org.apache.shiro.authc.AuthenticationException;
import org.apache.shiro.authc.AuthenticationInfo;
import org.apache.shiro.authc.AuthenticationToken;
import org.apache.shiro.authc.credential.AllowAllCredentialsMatcher;
import org.apache.shiro.authc.credential.CredentialsMatcher;
import org.apache.shiro.authz.permission.RolePermissionResolver;
import org.apache.shiro.realm.AuthorizingRealm;
import org.apache.shiro.util.Assert;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import cn.xyz.medusa.cache.AbstractMedusaCacheLoader;

/**
 * <pre>
 * Authentication, Authorization Realm基类
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年8月3日 上午9:15:02
 *
 */
public abstract class AbstractMedusaRealm extends AuthorizingRealm {

    protected Logger log = LoggerFactory.getLogger(this.getClass());

    private AbstractMedusaCacheLoader medusaCacheLoader;

    protected AbstractMedusaRealm() {
        this.setRolePermissionResolver(new MedusaRolePermissionResolver());
    }

    @Override
    final protected AuthenticationInfo doGetAuthenticationInfo(AuthenticationToken token)
            throws AuthenticationException {
        Assert.notNull(this.medusaCacheLoader.getUserCache(), "userCache未被初始化");
        AuthenticationInfo authzInfo = this.doRealGetAuthenticationInfo(token);
        this.doLoadUserCache(authzInfo.getPrincipals().getPrimaryPrincipal());
        return authzInfo;
    }

    protected abstract AuthenticationInfo doRealGetAuthenticationInfo(AuthenticationToken token)
            throws AuthenticationException;

    /**
     * 加载用户缓存
     * @param principal
     */
    protected abstract void doLoadUserCache(Object principal);

    public AbstractMedusaCacheLoader getMedusaCacheLoader() {
        return medusaCacheLoader;
    }

    public void setMedusaCacheLoader(AbstractMedusaCacheLoader medusaCacheLoader) {
        this.medusaCacheLoader = medusaCacheLoader;
    }

    @Override
    public void setRolePermissionResolver(RolePermissionResolver permissionRoleResolver) {
        Assert.isInstanceOf(MedusaRolePermissionResolver.class, permissionRoleResolver,
                "只能设置MedusaRolePermissionResolver及其子类的角色权限解析器");
        super.setRolePermissionResolver(permissionRoleResolver);
    }

    @Override
    public void setCredentialsMatcher(CredentialsMatcher credentialsMatcher) {
        super.setCredentialsMatcher(new AllowAllCredentialsMatcher());
    }

}
