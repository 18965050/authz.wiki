package cn.xyz.io.admin.auth.basic.orika;

import cn.xyz.chaos.common.orika.IoConfigurableMapper;
import cn.xyz.io.admin.auth.api.dto.Adm2MenuDTO;
import cn.xyz.io.admin.auth.api.dto.Adm2ModuleDTO;
import cn.xyz.io.admin.auth.api.dto.Adm2PermissionDTO;
import cn.xyz.io.admin.auth.api.dto.Adm2RoleDTO;
import cn.xyz.io.admin.auth.api.dto.Adm2UserLoginLogDTO;
import cn.xyz.io.admin.auth.api.dto.Adm2UserLogoutLogDTO;
import cn.xyz.io.admin.auth.api.dto.AdmOrganizeDTO;
import cn.xyz.io.admin.auth.api.dto.AdmUserDTO;
import cn.xyz.io.admin.auth.basic.entity.Adm2Menu;
import cn.xyz.io.admin.auth.basic.entity.Adm2Module;
import cn.xyz.io.admin.auth.basic.entity.Adm2Permission;
import cn.xyz.io.admin.auth.basic.entity.Adm2Role;
import cn.xyz.io.admin.auth.basic.entity.Adm2UserLoginLog;
import cn.xyz.io.admin.auth.basic.entity.Adm2UserLogoutLog;
import cn.xyz.io.admin.auth.basic.entity.AdmOrganize;
import cn.xyz.io.admin.auth.basic.entity.AdmUser;
import cn.xyz.io.admin.auth.basic.entity.AdmUserExt;
import cn.xyz.io.admin.auth.basic.orika.converter.Map2StringConverter;
import ma.glasnost.orika.MapperFactory;
import ma.glasnost.orika.converter.ConverterFactory;

public class OrikaConfigurableMapper extends IoConfigurableMapper {

    @Override
    protected void addFluidMapper(MapperFactory mapperFactory) {

        mapperFactory.classMap(AdmUser.class, AdmUserDTO.class).field("adderNo", "createId")
                .field("updaterNo", "modifyId").field("addTime", "createTime").field("updateTime", "modifyTime")
                .field("adderName", "createName").field("updaterName", "modifyName").byDefault().register();

        mapperFactory.classMap(AdmUserExt.class, AdmUserDTO.class).field("adderNo", "createId")
                .field("updaterNo", "modifyId").field("addTime", "createTime").field("updateTime", "modifyTime")
                .field("adderName", "createName").field("updaterName", "modifyName").byDefault().register();

        mapperFactory.classMap(AdmOrganize.class, AdmOrganizeDTO.class).field("adderNo", "createId")
                .field("updaterNo", "modifyId").field("addTime", "createTime").field("updateTime", "modifyTime")
                .field("adderName", "createName").field("updaterName", "modifyName").byDefault().register();

        mapperFactory.classMap(Adm2Role.class, Adm2RoleDTO.class).byDefault().register();
        mapperFactory.classMap(Adm2Permission.class, Adm2PermissionDTO.class).byDefault().register();
        mapperFactory.classMap(Adm2Module.class, Adm2ModuleDTO.class).byDefault().register();
        mapperFactory.classMap(Adm2Menu.class, Adm2MenuDTO.class).byDefault().register();

        mapperFactory.classMap(Adm2UserLoginLog.class, Adm2UserLoginLogDTO.class).byDefault().register();

        mapperFactory.classMap(Adm2UserLogoutLog.class, Adm2UserLogoutLogDTO.class).byDefault().register();
    }

    /**
     * 注意: 注册全局Converter时不能带ID; 注册字段Converter时需要带ID
     */
    @Override
    protected void addConverter(ConverterFactory converterFactory) {
        // 注册字段Converter
        converterFactory.registerConverter("map2StrConverter", new Map2StringConverter());
    }

}
