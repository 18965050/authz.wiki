package cn.xyz.io.admin.auth.basic.impl;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;

import cn.xyz.chaos.orm.mybatis.easylist.list.EasyListHelper;
import cn.xyz.chaos.orm.mybatis.easylist.paginator.domain.PageBounds;
import cn.xyz.io.admin.auth.api.AdmOrganizeProvider;
import cn.xyz.io.admin.auth.api.base.dto.PageListDTO;
import cn.xyz.io.admin.auth.api.constant.AuthConstants;
import cn.xyz.io.admin.auth.api.dto.AdmOrganizeDTO;
import cn.xyz.io.admin.auth.api.dto.AdmOrganizeQueryDTO;
import cn.xyz.io.admin.auth.api.dto.AdmUserDTO;
import cn.xyz.io.admin.auth.basic.repository.AdmOrganizeRepository;

/**
 * <pre>
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年8月9日 上午11:33:40
 *
 */

public class AdmOrganizeProviderImpl implements AdmOrganizeProvider {

    @Autowired
    private AdmOrganizeRepository organRepo;

    @Override
    public List<AdmOrganizeDTO> queryBySelective(AdmOrganizeQueryDTO queryDTO) {
        PageBounds pageBounds = EasyListHelper.getPageBounds(queryDTO);
        PageListDTO<AdmOrganizeDTO> admOrganPageListDTO = organRepo.pageListBySelective(pageBounds);
        return admOrganPageListDTO.getDataList();
    }

    @Override
    public AdmOrganizeDTO selectByPrimaryKey(Long organId) {
        return organRepo.selectByPrimaryKey(organId);
    }

    @Override
    public Set<AdmUserDTO> queryUserDTOsByOrganId(Long organId) {
        return this.organRepo.queryUserDTOsByOrganId(organId);
    }

    @Override
    public Set<AdmUserDTO> queryValidUserDTOsByOrganId(Long organId) {
        return this.queryUserDTOsByOrganId(organId).stream().filter((userDTO) -> {
            return AuthConstants.Status.VALID_STATUS1.getCode().equals(userDTO.getStatus());
        }).collect(Collectors.toSet());
    }

}
