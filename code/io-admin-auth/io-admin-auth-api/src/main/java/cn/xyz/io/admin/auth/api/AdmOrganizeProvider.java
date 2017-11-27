package cn.xyz.io.admin.auth.api;

import java.util.List;
import java.util.Set;

import cn.xyz.io.admin.auth.api.dto.AdmOrganizeDTO;
import cn.xyz.io.admin.auth.api.dto.AdmOrganizeQueryDTO;
import cn.xyz.io.admin.auth.api.dto.AdmUserDTO;

/**
 * <pre>
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年8月9日 上午11:31:07
 *
 */

public interface AdmOrganizeProvider {

    List<AdmOrganizeDTO> queryBySelective(AdmOrganizeQueryDTO queryDTO);

    AdmOrganizeDTO selectByPrimaryKey(Long organId);

    Set<AdmUserDTO> queryUserDTOsByOrganId(Long organId);

    Set<AdmUserDTO> queryValidUserDTOsByOrganId(Long organId);
}
