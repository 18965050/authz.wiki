package cn.xyz.io.admin.auth.api;

import java.util.List;

import cn.xyz.io.admin.auth.api.dto.Adm2ModuleDTO;
import cn.xyz.io.admin.auth.api.dto.Adm2ModuleQueryDTO;

/**
 * <pre>
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年8月21日 上午11:31:51
 * 
 */

public interface Adm2ModuleProvider {

    List<Adm2ModuleDTO> queryBySelective(Adm2ModuleQueryDTO queryDTO);

}
