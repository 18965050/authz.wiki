package cn.xyz.io.admin.auth.basic.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;

import cn.xyz.chaos.orm.mybatis.easylist.list.EasyListHelper;
import cn.xyz.chaos.orm.mybatis.easylist.paginator.domain.PageBounds;
import cn.xyz.io.admin.auth.api.Adm2MenuProvider;
import cn.xyz.io.admin.auth.api.base.dto.PageListDTO;
import cn.xyz.io.admin.auth.api.dto.Adm2MenuDTO;
import cn.xyz.io.admin.auth.api.dto.Adm2MenuQueryDTO;
import cn.xyz.io.admin.auth.basic.repository.Adm2MenuRepository;

/**
 * <pre>
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年8月9日 上午11:34:42
 * 
 */

public class Adm2MenuProviderImpl implements Adm2MenuProvider {

    @Autowired
    private Adm2MenuRepository menuRepo;

    @Override
    public List<Adm2MenuDTO> queryBySelective(Adm2MenuQueryDTO queryDTO) {
        PageBounds pageBounds = EasyListHelper.getPageBounds(queryDTO);
        PageListDTO<Adm2MenuDTO> admMenuPageListDTO = menuRepo.pageListBySelective(pageBounds);
        return admMenuPageListDTO.getDataList();
    }

}
