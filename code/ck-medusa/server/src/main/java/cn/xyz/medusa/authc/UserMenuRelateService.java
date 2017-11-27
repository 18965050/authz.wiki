package cn.xyz.medusa.authc;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.apache.shiro.authz.permission.WildcardPermission;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.expression.EvaluationContext;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.stereotype.Service;
import org.springside.modules.nosql.redis.JedisTemplate;
import org.springside.modules.nosql.redis.JedisTemplate.JedisAction;

import cn.xyz.chaos.common.utils.ConfigUtils;
import cn.xyz.io.admin.auth.api.constant.AuthConstants;
import cn.xyz.io.admin.auth.api.dto.Adm2MenuDTO;
import cn.xyz.io.admin.auth.api.dto.Adm2PermissionDTO;
import cn.xyz.io.admin.auth.api.dto.Adm2RoleDTO;
import cn.xyz.io.admin.auth.api.dto.AdmUserDTO;
import cn.xyz.io.admin.auth.api.dto.UserMenuCheckDTO;
import cn.xyz.medusa.constants.MedusaAuthConstants;
import cn.xyz.medusa.constants.MedusaConstants;
import cn.xyz.medusa.utils.CollectionUtils;
import cn.xyz.medusa.utils.FrontendAppHelper;
import cn.xyz.medusa.utils.StringUtils;
import redis.clients.jedis.Jedis;

/**
 * <pre>
 * 用户菜单关联服务
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年8月23日 下午2:31:34
 * 
 */
@Service
public class UserMenuRelateService {

    @Autowired
    private JedisTemplate jedisTemplate;

    public Map<Long/* userId */, Set<Long/* menuId */>> userMenuRelate(Set<Long> userIds) {
        Map<Long, Set<Long>> userMenus = new HashMap<>();
        Set<UserMenuCheckDTO> userCheckSet = this.getCachedUserCheckDTOs(userIds);
        Set<Adm2MenuDTO> cascadeMenuDTOs = this.getCachedMenuWithCascade();
        if (CollectionUtils.isNotEmpty(cascadeMenuDTOs) && CollectionUtils.isNotEmpty(userCheckSet)) {
            for (UserMenuCheckDTO userCheckDTO : userCheckSet) {
                userMenus.put(userCheckDTO.getUserId(), getOneUserMenuRecursive(userCheckDTO, cascadeMenuDTOs));
            }
        }

        return userMenus;
    }

    /**
     * 递归获取某个用户的所有菜单
     * @param userCheckDTO
     * @param menuDTOs
     * @return
     */
    private Set<Long /* menuId */> getOneUserMenuRecursive(UserMenuCheckDTO userCheckDTO, Set<Adm2MenuDTO> menuDTOs) {
        Set<Long> menuIds = new HashSet<>();
        if (null != userCheckDTO && CollectionUtils.isNotEmpty(menuDTOs)) {
            for (Adm2MenuDTO menuDTO : menuDTOs) {
                boolean ownMenu = false;
                String menuExpr = menuDTO.getPermsExps();
                // 如果菜单未配置权限校验表达式, 则视为校验通过
                if (StringUtils.isBlank(menuExpr)) {
                    ownMenu = true;
                } else {
                    EvaluationContext ctx = new StandardEvaluationContext();
                    ctx.setVariable("userMenuRelateService", this);
                    ctx.setVariable("permExprSet", userCheckDTO.getPermExprs());
                    ctx.setVariable("roleKeySet", userCheckDTO.getRoleKeys());
                    ctx.setVariable("loginName", userCheckDTO.getLoginname());
                    // 将菜单校验权限转换为SpringEL表达式
                    String menuEL = menuExpr
                            .replaceAll("[pP]\\(", "#userMenuRelateService.menuPermCheck(#permExprSet,'")
                            .replaceAll("[rR]\\(", "#userMenuRelateService.menuRoleCheck(#roleKeySet,'")
                            .replaceAll("[uU]\\(", "#userMenuRelateService.menuUserCheck(#loginName,'")
                            .replaceAll("\\)", "')");
                    ExpressionParser parser = new SpelExpressionParser();
                    ownMenu = (boolean) parser.parseExpression(menuEL).getValue(ctx);
                }
                if (ownMenu) {
                    menuIds.add(menuDTO.getMenuId());
                    // 只有父菜单校验通过, 才继续校验子菜单
                    Set<Long> childMenuIds = getOneUserMenuRecursive(userCheckDTO, menuDTO.getChildren());
                    if (CollectionUtils.isNotEmpty(childMenuIds)) {
                        menuIds.addAll(childMenuIds);
                    }
                }
            }
        }
        return menuIds;
    }

    /**
     * <pre>
     * 菜单鉴权表达式和权限表达式匹配
     * 匹配规则为 {@link org.apache.shiro.authz.permission.WildcardPermission}匹配规则
     * </pre>
     * 
     * @param permExprSet
     * @param menuPermExpr
     * @return
     */
    public/* 非public在springEL表达式中反射不到 */ boolean menuPermCheck(Set<String> permExprSet, String menuPermExpr) {
        boolean matched = false;
        if (StringUtils.isBlank(menuPermExpr)) {
            matched = true;
        } else if (CollectionUtils.isEmpty(permExprSet)) {
            matched = false;
        } else {
            WildcardPermission menuP = new WildcardPermission(menuPermExpr, Boolean.FALSE);
            for (String permExpr : permExprSet) {
                WildcardPermission permP = new WildcardPermission(permExpr, Boolean.FALSE);
                if (permP.implies(menuP)) {
                    matched = true;
                    break;
                }
            }
        }
        return matched;
    }

    /**
     * <pre>
     * 菜单鉴权表达式和角色key匹配
     * 匹配规则为完全匹配
     * </pre>
     * 
     * @param roleKeySet
     * @param menuRole
     * @return
     */
    public boolean menuRoleCheck(Set<String> roleKeySet, String menuRole) {
        boolean matched = false;
        if (StringUtils.isBlank(menuRole)) {
            matched = true;
        } else if (CollectionUtils.isEmpty(roleKeySet)) {
            matched = false;
        } else {
            for (String roleKey : roleKeySet) {
                if (roleKey.equalsIgnoreCase(menuRole)) {
                    matched = true;
                    break;
                }
            }
        }
        return matched;

    }

    /**
     * <pre>
     * 菜单鉴权表达式和用户登录名匹配
     * 匹配规则为完全匹配
     * </pre>
     * 
     * @param loginName
     * @param menuRole
     * @return
     */
    public boolean menuUserCheck(String loginName, String menuUser) {
        boolean matched = false;
        if (StringUtils.isBlank(menuUser)) {
            matched = true;
        } else if (StringUtils.isBlank(loginName)) {
            matched = false;
        } else {
            if (loginName.equalsIgnoreCase(menuUser)) {
                matched = true;
            }
        }
        return matched;

    }

    /**
     * 从一级缓存(redis)中获取层叠菜单集合
     * @return
     */
    private Set<Adm2MenuDTO> getCachedMenuWithCascade() {
        return jedisTemplate.execute(new JedisAction<Set<Adm2MenuDTO>>() {
            @Override
            public Set<Adm2MenuDTO> action(Jedis jedis) {
                Set<Adm2MenuDTO> menus = new HashSet<>();
                Optional<Map<String, String>> menuStrMapOptional = Optional
                        .ofNullable(jedis.hgetAll(MedusaAuthConstants.CACHE_MENU_KEY));
                menuStrMapOptional.ifPresent((menuStrMap) -> {
                    for (String menuKey : menuStrMap.keySet()) {
                        Optional<Adm2MenuDTO> menuDTOOptional = Optional
                                .ofNullable(FrontendAppHelper.fromJson(menuStrMap.get(menuKey), Adm2MenuDTO.class));
                        menuDTOOptional.ifPresent((menuDTO) -> {
                            menus.add(menuDTO);
                        });
                    }

                });
                return Adm2MenuDTO.tree(menus);
            }
        });
    }

    /**
     * 缓存中查询用户拥有的权限表达式集合. 如果输入参数为空,表示查询所有用户的
     * @param userIds
     * @return
     */
    private Set<UserMenuCheckDTO> getCachedUserCheckDTOs(Set<Long> userIds) {
        return this.jedisTemplate.execute(new JedisAction<Set<UserMenuCheckDTO>>() {
            @Override
            public Set<UserMenuCheckDTO> action(Jedis jedis) {
                Set<UserMenuCheckDTO> resSet = new HashSet<>();
                Map<Long, AdmUserDTO> userDTOMap = new HashMap<>();
                jedis.select(Integer.valueOf(ConfigUtils.getProperty(MedusaConstants.COMMON_REDIS_DATABASE)));
                if (CollectionUtils.isNotEmpty(userIds)) {
                    userIds.forEach((userId) -> {
                        String userStr = jedis.hget(MedusaAuthConstants.CACHE_USER_KEY,
                                MedusaAuthConstants.CACHE_USER_FIELD_PREFIX + userId);
                        Optional<AdmUserDTO> userDTOOptional = Optional
                                .ofNullable(FrontendAppHelper.fromJson(userStr, AdmUserDTO.class));
                        userDTOOptional.ifPresent((userDTO) -> {
                            userDTOMap.put(userId, userDTO);
                        });
                    });
                } else {
                    Optional<Map<String, String>> userMapOptional = Optional
                            .ofNullable(jedis.hgetAll(MedusaAuthConstants.CACHE_USER_KEY));
                    userMapOptional.ifPresent((userMap) -> {
                        for (String userKey : userMap.keySet()) {
                            Optional<AdmUserDTO> userDTOOptional = Optional
                                    .ofNullable(FrontendAppHelper.fromJson(userMap.get(userKey), AdmUserDTO.class));
                            userDTOOptional.ifPresent((userDTO) -> {
                                userDTOMap.put(userDTO.getUserId(), userDTO);
                            });
                        }
                    });
                }

                if (CollectionUtils.isNotMapEmpty(userDTOMap)) {
                    for (AdmUserDTO userDTO : userDTOMap.values()) {
                        UserMenuCheckDTO userMenuCheckDTO = new UserMenuCheckDTO();
                        userMenuCheckDTO.setUserId(userDTO.getUserId());
                        userMenuCheckDTO.setLoginname(userDTO.getLoginname());
                        resSet.add(userMenuCheckDTO);
                        Set<Long> roleIds = userDTO.getRoleIds();
                        if (CollectionUtils.isNotEmpty(roleIds)) {
                            roleIds.forEach((roleId) -> {
                                String roleStr = jedis.hget(MedusaAuthConstants.CACHE_ROLE_KEY,
                                        MedusaAuthConstants.CACHE_ROLE_FIELD_PREFIX + roleId);
                                Optional<Adm2RoleDTO> roleDTOOptional = Optional
                                        .ofNullable(FrontendAppHelper.fromJson(roleStr, Adm2RoleDTO.class));
                                roleDTOOptional.ifPresent((roleDTO) -> {
                                    if (AuthConstants.Status.VALID_STATUS2.getCode().equals(roleDTO.getStatus())) {
                                        if (StringUtils.isNotBlank(roleDTO.getKey())) {
                                            userMenuCheckDTO.addRoleKey(roleDTO.getKey());
                                        }
                                        Set<Long> permIds = roleDTO.getPermissionIds();
                                        if (CollectionUtils.isNotEmpty(permIds)) {
                                            permIds.forEach((permId) -> {
                                                String permStr = jedis.hget(MedusaAuthConstants.CACHE_PERMISSION_KEY,
                                                        MedusaAuthConstants.CACHE_PERMISSION_FIELD_PREFIX + permId);
                                                Optional<Adm2PermissionDTO> permDTOOptional = Optional.ofNullable(
                                                        FrontendAppHelper.fromJson(permStr, Adm2PermissionDTO.class));
                                                permDTOOptional.ifPresent((permDTO) -> {
                                                    if (AuthConstants.Status.VALID_STATUS2.getCode()
                                                            .equals(permDTO.getStatus())
                                                            && StringUtils.isNotBlank(permDTO.getExpression())) {
                                                        userMenuCheckDTO.addPermExpr(permDTO.getExpression());
                                                    }
                                                });
                                            });
                                        }
                                    }

                                });
                            });
                        }
                    }
                }
                return resSet;
            }

        });
    }

}
