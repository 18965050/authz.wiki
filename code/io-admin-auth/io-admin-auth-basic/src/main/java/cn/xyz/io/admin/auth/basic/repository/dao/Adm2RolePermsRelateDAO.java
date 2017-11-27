package cn.xyz.io.admin.auth.basic.repository.dao;

import java.util.List;

import cn.xyz.chaos.orm.mybatis.MyBatisRepository;
import cn.xyz.chaos.orm.mybatis.easylist.paginator.domain.PageBounds;
import cn.xyz.io.admin.auth.api.dto.SimpleAdm2RolePermRelateDTO;
import cn.xyz.io.admin.auth.basic.repository.mapper.Adm2RolePermsRelateMapper;

@MyBatisRepository
public interface Adm2RolePermsRelateDAO extends Adm2RolePermsRelateMapper {

    List<SimpleAdm2RolePermRelateDTO> queryRolePermRelationBySelective(PageBounds pageBounds);
}