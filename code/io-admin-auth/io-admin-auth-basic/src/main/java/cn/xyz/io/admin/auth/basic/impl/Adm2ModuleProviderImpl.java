package cn.xyz.io.admin.auth.basic.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;

import cn.xyz.chaos.orm.mybatis.easylist.list.EasyListHelper;
import cn.xyz.chaos.orm.mybatis.easylist.paginator.domain.PageBounds;
import cn.xyz.io.admin.auth.api.Adm2ModuleProvider;
import cn.xyz.io.admin.auth.api.base.dto.PageListDTO;
import cn.xyz.io.admin.auth.api.dto.Adm2ModuleDTO;
import cn.xyz.io.admin.auth.api.dto.Adm2ModuleQueryDTO;
import cn.xyz.io.admin.auth.basic.repository.Adm2ModuleRepository;

/**
 * <pre>
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年8月21日 上午11:32:58
 * 
 */

public class Adm2ModuleProviderImpl implements Adm2ModuleProvider {

    @Autowired
    private Adm2ModuleRepository moduleRepo;

    @Override
    public List<Adm2ModuleDTO> queryBySelective(Adm2ModuleQueryDTO queryDTO) {
        PageBounds pageBounds = EasyListHelper.getPageBounds(queryDTO);
        PageListDTO<Adm2ModuleDTO> adm2ModulePageListDTO = moduleRepo.pageListBySelective(pageBounds);
        return adm2ModulePageListDTO.getDataList();
    }

}
