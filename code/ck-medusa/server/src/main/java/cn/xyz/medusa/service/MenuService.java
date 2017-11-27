package cn.xyz.medusa.service;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import org.springframework.stereotype.Service;

import cn.xyz.io.admin.auth.api.dto.Adm2MenuDTO;
import cn.xyz.medusa.utils.AuthzCacheUtils;

/**
 * @author zhangpeng0913
 * @date 2017/9/8.
 */
@Service
public class MenuService {

    /**
     * Mock data
     * @return
     */
    public Set<Adm2MenuDTO> getValidSet() {
        Adm2MenuDTO item0 = new Adm2MenuDTO("0", "首页", "home", 0, "/pages/home");

        Adm2MenuDTO subMenu1 = new Adm2MenuDTO("1", "业务", "bars", 1, null);
        Adm2MenuDTO item11 = new Adm2MenuDTO("11", "Mailbox", "mail", 0, "/pages/mailbox");
        Adm2MenuDTO item12 = new Adm2MenuDTO("12", "用户列表", "user", 0, "/pages/user");
        Adm2MenuDTO item13 = new Adm2MenuDTO("13", "角色列表", "tags", 0, "/pages/role");
        Adm2MenuDTO item14 = new Adm2MenuDTO("14", "权限列表", "lock", 0, "/pages/perm");
        Adm2MenuDTO item15 = new Adm2MenuDTO("15", "菜单列表", "bars", 0, "/pages/menu");
        subMenu1.addChild(item11);
        subMenu1.addChild(item12);
        subMenu1.addChild(item13);
        subMenu1.addChild(item14);
        subMenu1.addChild(item15);

        Adm2MenuDTO subMenu2 = new Adm2MenuDTO("2", "Others", "coffee", 1, null);
        Adm2MenuDTO itemGroup1 = new Adm2MenuDTO("21", "Group1", "windows-o", 2, null);
        Adm2MenuDTO item22 = new Adm2MenuDTO("22", "Group1-1", null, 0, null);
        Adm2MenuDTO divider = new Adm2MenuDTO("23", "Divider1", null, 3, null);
        Adm2MenuDTO itemGroup2 = new Adm2MenuDTO("24", "Group2", "apple-o", 2, null);
        Adm2MenuDTO item25 = new Adm2MenuDTO("25", "Group2-1", null, 0, null);
        itemGroup1.addChild(item22);
        itemGroup2.addChild(item25);
        subMenu2.addChild(itemGroup1);
        subMenu2.addChild(divider);
        subMenu2.addChild(itemGroup2);

        Set<Adm2MenuDTO> menus = new TreeSet<Adm2MenuDTO>();
        menus.add(item0);
        menus.add(subMenu1);
        menus.add(subMenu2);

        return menus;
    }

    public Set<Adm2MenuDTO> getAll() {
        List<Adm2MenuDTO> menuDTOs = Arrays
                .asList(AuthzCacheUtils.getCachedMenus().values().toArray(new Adm2MenuDTO[0]));

        // 将菜单列表按照父子关系转为树形结构
        Set<Adm2MenuDTO> menuSet = new HashSet<>(menuDTOs);
        Set<Adm2MenuDTO> menuTreeSet = Adm2MenuDTO.tree(menuSet);
        return menuTreeSet;
    }
}
