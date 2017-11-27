package cn.xyz.medusa.orika;

import cn.xyz.chaos.common.orika.IoConfigurableMapper;
import cn.xyz.io.admin.auth.api.dto.Adm2ModuleDTO;
import cn.xyz.io.admin.auth.api.dto.AdmOrganizeDTO;
import cn.xyz.io.admin.auth.api.dto.FrontAdm2ModuleDTO;
import cn.xyz.io.admin.auth.api.dto.FrontAdmOrganizeDTO;
import ma.glasnost.orika.MapperFactory;
import ma.glasnost.orika.converter.ConverterFactory;

public class MedusaConfigurableMapper extends IoConfigurableMapper {

    @Override
    protected void addFluidMapper(MapperFactory mapperFactory) {
        mapperFactory.classMap(Adm2ModuleDTO.class, FrontAdm2ModuleDTO.class).byDefault().register();
        mapperFactory.classMap(AdmOrganizeDTO.class, FrontAdmOrganizeDTO.class).byDefault().register();
    }

    @Override
    protected void addConverter(ConverterFactory converterFactory) {

    }

}
