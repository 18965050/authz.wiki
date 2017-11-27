package cn.xyz.io.admin.auth.api;

import java.util.List;

import cn.xyz.io.admin.auth.api.dto.Adm2MenuDTO;
import cn.xyz.io.admin.auth.api.dto.Adm2MenuQueryDTO;

/**
 * <pre>
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年8月9日 上午11:32:44
 * 
 */

public interface Adm2MenuProvider {

    List<Adm2MenuDTO> queryBySelective(Adm2MenuQueryDTO queryDTO);

}
