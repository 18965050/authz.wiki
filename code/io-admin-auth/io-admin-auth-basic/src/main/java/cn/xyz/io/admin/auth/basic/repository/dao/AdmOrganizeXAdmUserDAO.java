package cn.xyz.io.admin.auth.basic.repository.dao;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import cn.xyz.chaos.orm.mybatis.MyBatisRepository;
import cn.xyz.io.admin.auth.basic.entity.AdmUser;
import cn.xyz.io.admin.auth.basic.repository.mapper.AdmOrganizeXAdmUserMapper;

@MyBatisRepository
public interface AdmOrganizeXAdmUserDAO extends AdmOrganizeXAdmUserMapper {

    List<AdmUser> queryUserDTOsByOrganId(@Param("organId") Long organId);
}