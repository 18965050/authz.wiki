package cn.xyz.io.admin.auth.basic.repository.dao;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import cn.xyz.chaos.orm.mybatis.MyBatisRepository;
import cn.xyz.chaos.orm.mybatis.easylist.paginator.domain.PageBounds;
import cn.xyz.io.admin.auth.api.dto.SimpleAdm2UserRoleRelateDTO;
import cn.xyz.io.admin.auth.basic.entity.AdmUser;
import cn.xyz.io.admin.auth.basic.repository.mapper.Adm2UserRoleRelateMapper;

@MyBatisRepository
public interface Adm2UserRoleRelateDAO extends Adm2UserRoleRelateMapper {

    List<SimpleAdm2UserRoleRelateDTO> queryUserRoleRelationBySelective(PageBounds pageBounds);

    List<AdmUser> queryUserDTOsByRoleId(@Param("roleId") Long roleId);
}