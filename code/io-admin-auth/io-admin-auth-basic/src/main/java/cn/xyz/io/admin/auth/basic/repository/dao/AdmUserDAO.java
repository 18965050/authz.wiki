package cn.xyz.io.admin.auth.basic.repository.dao;

import cn.xyz.chaos.orm.mybatis.MyBatisRepository;
import cn.xyz.chaos.orm.mybatis.easylist.paginator.domain.PageBounds;
import cn.xyz.chaos.orm.mybatis.easylist.paginator.domain.PageList;
import cn.xyz.io.admin.auth.basic.entity.AdmUserExt;
import cn.xyz.io.admin.auth.basic.repository.mapper.AdmUserMapper;

@MyBatisRepository
public interface AdmUserDAO extends AdmUserMapper {

    PageList<AdmUserExt> queryExtBySelective(PageBounds pageBounds);
}