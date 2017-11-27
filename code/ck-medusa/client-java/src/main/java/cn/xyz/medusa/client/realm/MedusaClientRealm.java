package cn.xyz.medusa.client.realm;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.shiro.authc.AuthenticationException;
import org.apache.shiro.authc.AuthenticationInfo;
import org.apache.shiro.authc.AuthenticationToken;
import org.apache.shiro.authc.SimpleAuthenticationInfo;
import org.apache.shiro.authz.AuthorizationInfo;
import org.apache.shiro.authz.SimpleAuthorizationInfo;
import org.apache.shiro.session.Session;
import org.apache.shiro.subject.PrincipalCollection;

import cn.xyz.chaos.common.utils.ConfigUtils;
import cn.xyz.chaos.mvc.web.api.BaseResponseDTO;
import cn.xyz.io.admin.auth.api.dto.Adm2RoleDTO;
import cn.xyz.io.admin.auth.api.dto.AdmUserDTO;
import cn.xyz.medusa.client.MedusaPrincipal;
import cn.xyz.medusa.client.token.MedusaToken;
import cn.xyz.medusa.client.util.HttpException;
import cn.xyz.medusa.client.util.HttpParam;
import cn.xyz.medusa.client.util.HttpUtils;
import cn.xyz.medusa.constants.MedusaConstants;
import cn.xyz.medusa.dto.ServerTokenInfoDTO;
import cn.xyz.medusa.mgr.SessionRelationManager;
import cn.xyz.medusa.shiro.AbstractMedusaRealm;
import cn.xyz.medusa.utils.AuthzCacheUtils;
import cn.xyz.medusa.utils.CollectionUtils;
import cn.xyz.medusa.utils.MedusaUtils;
import cn.xyz.medusa.utils.TokenUtils;

/**
 * <pre>
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年8月3日 上午9:20:30
 * 
 */
public class MedusaClientRealm extends AbstractMedusaRealm {

    private SessionRelationManager sessionRelationManager;

    public static String LASTALIVETOUCHTIME_SESSION_KEY = MedusaClientRealm.class.getSimpleName()
            + "_LASTALIVETOUCHTIME_SESSION_KEY";

    public static String TOKEN_SESSION_KEY = MedusaClientRealm.class.getSimpleName() + "_TOKEN_SESSION_KEY";

    public MedusaClientRealm() {
        super();
    }

    @Override
    protected void onInit() {
        super.onInit();
        this.setName("medusa-client");
        this.setAuthenticationTokenClass(MedusaToken.class);
    }

    @Override
    protected AuthorizationInfo doGetAuthorizationInfo(PrincipalCollection principals) {
        MedusaPrincipal medusaPrincipal = (MedusaPrincipal) principals.getPrimaryPrincipal();
        SimpleAuthorizationInfo authorizationInfo = new SimpleAuthorizationInfo();
        AdmUserDTO admUserDTO = AuthzCacheUtils.getCachedUser(medusaPrincipal.getUserId());
        Map<Long, Adm2RoleDTO> roleDTOMap = AuthzCacheUtils.getCachedRoles();
        if (null != admUserDTO && CollectionUtils.isNotEmpty(admUserDTO.getRoleIds())) {
            for (Long roleId : admUserDTO.getRoleIds()) {
                if (roleDTOMap.containsKey(roleId)) {
                    authorizationInfo.addRole(roleDTOMap.get(roleId).getKey());
                }
            }
        }
        return authorizationInfo;
    }

    /**
     * client端对ServerToken认证
     * @param stDTO
     * @return
     */
    private List<String> /* ErrMsgList */ validateServerTokenClient(ServerTokenInfoDTO stDTO) {
        List<String> errMsgList = new ArrayList<String>();
        if (!TokenUtils.validate(stDTO, Integer.valueOf(ConfigUtils.getProperty(MedusaConstants.COMMON_APP_ID)))) {
            errMsgList.add("server token 客户端校验失败");
        }
        return errMsgList;
    }

    /**
     * HTTP方式请求Server端对ServerToken认证
     * @param ticket
     * @return
     */
    private SimpleAuthenticationInfo getUserInfoFromServer(ServerTokenInfoDTO stDTO,
            List<String> /* ErrMsgList */ errMsgList) {
        SimpleAuthenticationInfo authenticationInfo = null;

        Map<String, String> paramMap = new HashMap<String, String>();
        paramMap.put(MedusaConstants.SERVER_TICKET, stDTO.getTicket());
        HttpParam httpParam = new HttpParam().setScheme(ConfigUtils.getProperty(MedusaConstants.SERVER_PROTOCOL))
                .setHost(ConfigUtils.getProperty(MedusaConstants.SERVER_DOMAIN_NAME))
                .setPort(Integer.valueOf(ConfigUtils.getProperty(MedusaConstants.SERVER_PORT)))
                .setPath(ConfigUtils.getProperty(MedusaConstants.SERVER_USERINFO_URL)).setParamMap(paramMap);

        try {
            BaseResponseDTO<AdmUserDTO> resDTO = HttpUtils.doGet(httpParam, AdmUserDTO.class);
            if (0 != resDTO.getRet() || null == resDTO.getData()) {
                errMsgList.add("server ticket服务端校验失败");
            } else {
                AdmUserDTO userDTO = resDTO.getData();
                MedusaPrincipal principal = new MedusaPrincipal();
                principal.setGsId(stDTO.getGsId());
                principal.setUserId(userDTO.getUserId());
                principal.setLoginName(userDTO.getLoginname());
                principal.setPassword(userDTO.getPassword());
                principal.setName(userDTO.getName());
                principal.setWno(userDTO.getWno());
                principal.setEmail(userDTO.getEmail());
                principal.setTel(userDTO.getTel());
                principal.setMobile(userDTO.getMobile());
                principal.setApplicationId(userDTO.getApplicationId());
                String password = userDTO.getPassword();

                authenticationInfo = new SimpleAuthenticationInfo(principal, password, "medusa");
            }

        } catch (HttpException e) {
            errMsgList.add("server ticket服务端通讯" + e.getMessage());
        }
        return authenticationInfo;
    }

    @Override
    protected AuthenticationInfo doRealGetAuthenticationInfo(AuthenticationToken token) throws AuthenticationException {
        ServerTokenInfoDTO stDTO = (ServerTokenInfoDTO) token.getPrincipal();
        List<String> errMsgList = new ArrayList<String>();
        errMsgList.addAll(this.validateServerTokenClient(stDTO));
        SimpleAuthenticationInfo authenticationInfo = this.getUserInfoFromServer(stDTO, errMsgList);
        if (CollectionUtils.isEmpty(errMsgList)) {
            /**
             * 存在SPA在server登录后回调的情况. 此种情况下, session并未生成,因此不能使用 MedusaUtils.getSession(false)
             */
            Session session = MedusaUtils.getSession(true);
            /* 除非client会话过期时间很短或上面getUserInfoFromServer执行时间超过会话超时时间, 否则下面方法不会抛出异常 */
            session.setAttribute(LASTALIVETOUCHTIME_SESSION_KEY, System.currentTimeMillis());
            session.setAttribute(TOKEN_SESSION_KEY, token);
            // 建立GSID和sessionId之间的关联关系
            sessionRelationManager.bind(stDTO.getGsId(), String.valueOf(session.getId()));
            // principal在shiro框架中会被存储到session中, 这里不需要了
            return authenticationInfo;
        } else {
            StringBuilder sb = new StringBuilder();
            for (String errMsg : errMsgList) {
                sb.append(errMsg).append("\n");
            }
            throw new AuthenticationException("server token校验失败:\n" + sb.toString());
        }
    }

    @Override
    protected void doLoadUserCache(Object principal) {
        MedusaPrincipal medusaPrincipal = (MedusaPrincipal) principal;
        this.getMedusaCacheLoader().loadAndGetSingleUserCache(medusaPrincipal.getUserId());
    }

    public void setSessionRelationManager(SessionRelationManager sessionRelationManager) {
        this.sessionRelationManager = sessionRelationManager;
    }

}
