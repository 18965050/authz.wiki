package cn.xyz.io.admin.auth.api;

import java.util.List;

import cn.xyz.io.admin.auth.api.dto.Adm2PermissionDTO;
import cn.xyz.io.admin.auth.api.dto.Adm2PermissionQueryDTO;
import cn.xyz.io.admin.auth.api.dto.Adm2RoleDTO;

/**
 * <pre>
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年8月9日 上午11:31:27
 *
 */

public interface Adm2PermissionProvider {

    List<Adm2PermissionDTO> queryBySelective(Adm2PermissionQueryDTO queryDTO);

    List<Adm2RoleDTO> queryRolesByPermId(Long permID);

}
