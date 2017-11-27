package cn.xyz.io.admin.auth.basic.repository;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;

import cn.xyz.chaos.orm.mybatis.easylist.paginator.domain.PageBounds;
import cn.xyz.chaos.orm.mybatis.easylist.paginator.domain.PageList;
import cn.xyz.io.admin.auth.api.base.dto.PageListDTO;
import cn.xyz.io.admin.auth.api.constant.AuthConstants;
import cn.xyz.io.admin.auth.api.dto.Adm2RoleDTO;
import cn.xyz.io.admin.auth.api.dto.AdmOrganizeDTO;
import cn.xyz.io.admin.auth.api.dto.AdmUserDTO;
import cn.xyz.io.admin.auth.api.dto.SimpleAdm2UserRoleRelateDTO;
import cn.xyz.io.admin.auth.basic.entity.Adm2Role;
import cn.xyz.io.admin.auth.basic.entity.Adm2UserRoleRelate;
import cn.xyz.io.admin.auth.basic.entity.Adm2UserRoleRelateCriteria;
import cn.xyz.io.admin.auth.basic.entity.AdmOrganize;
import cn.xyz.io.admin.auth.basic.entity.AdmOrganizeXAdmUserCriteria;
import cn.xyz.io.admin.auth.basic.entity.AdmOrganizeXAdmUserKey;
import cn.xyz.io.admin.auth.basic.entity.AdmUser;
import cn.xyz.io.admin.auth.basic.entity.AdmUserCriteria;
import cn.xyz.io.admin.auth.basic.entity.AdmUserExt;
import cn.xyz.io.admin.auth.basic.repository.dao.Adm2RoleDAO;
import cn.xyz.io.admin.auth.basic.repository.dao.Adm2UserRoleRelateDAO;
import cn.xyz.io.admin.auth.basic.repository.dao.AdmOrganizeDAO;
import cn.xyz.io.admin.auth.basic.repository.dao.AdmOrganizeXAdmUserDAO;
import cn.xyz.io.admin.auth.basic.repository.dao.AdmUserDAO;
import cn.xyz.io.admin.auth.basic.utils.CommonUtils;

/**
 * 员工表数据仓库类
 * @author zhangpeng0913
 * @date 2017/5/23.
 */
@Repository
public class AdmUserRepository {

    @Autowired
    private AdmUserDAO admUserDAO;

    @Autowired
    private AdmOrganizeDAO admOrganizeDAO;

    @Autowired
    private AdmOrganizeXAdmUserDAO admOrganizeXAdmUserDAO;

    @Autowired
    private Adm2RoleDAO adm2RoleDAO;

    @Autowired
    private Adm2UserRoleRelateDAO adm2UserRoleRelateDAO;

    public Long saveAdmUser(AdmUserDTO admUserDTO) {
        if (admUserDTO == null) {
            return null;
        }

        AdmUser admUser = CommonUtils.beanConvert(admUserDTO, AdmUser.class);
        if (null == admUser.getPassword()) {
            admUser.setPassword(" ");
        }
        admUser.setUpdateTime(new Date());
        if (admUser.getUserId() == null) {
            admUserDAO.insertSelective(admUser);
        } else {
            admUserDAO.updateByPrimaryKeySelective(admUser);
        }

        return admUser.getUserId();
    }

    public AdmUserDTO selectByPK(Long userId) {
        return CommonUtils.beanConvert(admUserDAO.selectByPrimaryKey(userId), AdmUserDTO.class);
    }

    public void deleteUserRoleRelateByPK(Long relateId) {
        this.adm2UserRoleRelateDAO.deleteByPrimaryKey(relateId);
    }

    public PageListDTO<AdmUserDTO> pageListBySelective(PageBounds pageBounds) {
        PageListDTO<AdmUserDTO> records = new PageListDTO<>();
        List<AdmUser> admUserList = admUserDAO.selectByCriteriaWithRowbounds(new AdmUserCriteria(), pageBounds);
        if (pageBounds.isContainsTotalCount()) {
            CommonUtils.pageList2PageListDTO((PageList<AdmUser>) admUserList, records, AdmUserDTO.class);
        } else {
            records.setDataList(CommonUtils.beanListConvert(admUserList, AdmUserDTO.class));
        }
        return records;
    }

    public List<AdmUserDTO> selectByCriteria(AdmUserCriteria admUserCriteria) {
        List<AdmUser> admUserList = admUserDAO.selectByCriteria(admUserCriteria);
        return CommonUtils.beanListConvert(admUserList, AdmUserDTO.class);
    }

    public AdmOrganizeDTO getOrganizeByUserId(Long userId) {
        // 查 ADM_ORGANIZE_X_ADM_USER 表（组织-用户关联表）
        AdmOrganizeXAdmUserCriteria admOrganizeXAdmUserCriteria = new AdmOrganizeXAdmUserCriteria();
        AdmOrganizeXAdmUserCriteria.Criteria criteria = admOrganizeXAdmUserCriteria.createCriteria();
        criteria.andUserIdEqualTo(userId);
        List<AdmOrganizeXAdmUserKey> admOrganizeXAdmUserKeys = admOrganizeXAdmUserDAO
                .selectByCriteria(admOrganizeXAdmUserCriteria);
        if (CollectionUtils.isEmpty(admOrganizeXAdmUserKeys)) {
            return null;
        }

        // 查 ADM_ORGANIZE 表。一个用户应该只有一个组织
        AdmOrganize admOrganize = admOrganizeDAO.selectByPrimaryKey(admOrganizeXAdmUserKeys.get(0).getOrganizeId());
        if (admOrganize == null) {
            return null;
        }
        return CommonUtils.beanConvert(admOrganize, AdmOrganizeDTO.class);
    }

    public List<Adm2RoleDTO> getRolesByUserId(Long userId) {
        // 查 ADM2_USER_ROLE_RELATE 表（用户-角色 关联表）
        Adm2UserRoleRelateCriteria adm2UserRoleRelateCriteria = new Adm2UserRoleRelateCriteria();
        Adm2UserRoleRelateCriteria.Criteria criteria = adm2UserRoleRelateCriteria.createCriteria();
        criteria.andUserIdEqualTo(userId);
        List<Adm2UserRoleRelate> adm2UserRoleRelates = adm2UserRoleRelateDAO
                .selectByCriteria(adm2UserRoleRelateCriteria);
        if (CollectionUtils.isEmpty(adm2UserRoleRelates)) {
            return null;
        }

        // 查 ADM2_ROLE 表。一个用户有一个或多个 ROLE
        List<Adm2RoleDTO> adm2RoleDTOs = new ArrayList<>();
        for (Adm2UserRoleRelate relate : adm2UserRoleRelates) {
            // 过滤无效值 -1
            if (relate.getRoleId() == -1) {
                continue;
            }
            Adm2Role adm2Role = adm2RoleDAO.selectByPrimaryKey(relate.getRoleId());
            if (null != adm2Role) {
                Adm2RoleDTO adm2RoleDTO = CommonUtils.beanConvert(adm2Role, Adm2RoleDTO.class);
                adm2RoleDTOs.add(adm2RoleDTO);
            }
        }

        return adm2RoleDTOs;
    }

    @Transactional
    public void saveAdmUserRoleRelate(Long userId, Set<Long> roleIds, Long modifier) {
        Adm2UserRoleRelateCriteria userRoleCriteria = new Adm2UserRoleRelateCriteria();
        Adm2UserRoleRelateCriteria.Criteria criteria = userRoleCriteria.or();
        criteria.andUserIdEqualTo(userId);
        Date now = new Date();

        List<Adm2UserRoleRelate> dbUserRoleRelates = this.adm2UserRoleRelateDAO.selectByCriteria(userRoleCriteria);
        if (CollectionUtils.isNotEmpty(dbUserRoleRelates)) {
            // (1) 先解除和此user相关的role绑定关系
            dbUserRoleRelates.forEach((userRoleRelate) -> {
                deleteUserRoleRelateByPK(userRoleRelate.getRelateId());
            });
        }

        // (2)再建立权限和用户的关联关系
        if (CollectionUtils.isNotEmpty(roleIds)) {
            roleIds.forEach((roleId) -> {
                Adm2UserRoleRelate userRoleRelate = new Adm2UserRoleRelate();
                userRoleRelate.setUserId(userId);
                userRoleRelate.setRoleId(roleId);
                userRoleRelate.setCreateId(modifier);
                userRoleRelate.setModifyId(modifier);
                userRoleRelate.setCreateTime(now);
                userRoleRelate.setModifyTime(now);
                userRoleRelate.setStatus(AuthConstants.Status.VALID_STATUS2.getCode());
                this.adm2UserRoleRelateDAO.insertSelective(userRoleRelate);
            });
        } else {
            Adm2UserRoleRelate userRoleRelate = new Adm2UserRoleRelate();
            userRoleRelate.setUserId(userId);
            userRoleRelate.setRoleId(AuthConstants.PSEUDO_ID);
            userRoleRelate.setCreateId(modifier);
            userRoleRelate.setModifyId(modifier);
            userRoleRelate.setCreateTime(now);
            userRoleRelate.setModifyTime(now);
            userRoleRelate.setStatus(AuthConstants.Status.VALID_STATUS2.getCode());
            this.adm2UserRoleRelateDAO.insertSelective(userRoleRelate);
        }
    }

    @Transactional
    public void saveRoleUserRelate(Long roleId, Set<Long> userIds, Long modifier) {
        Adm2UserRoleRelateCriteria userRoleCriteria = new Adm2UserRoleRelateCriteria();
        Adm2UserRoleRelateCriteria.Criteria criteria = userRoleCriteria.or();
        criteria.andRoleIdEqualTo(roleId);
        Set<Long> oldUserIds = new HashSet<>();
        Date now = new Date();
        List<Adm2UserRoleRelate> dbUserRoleRelates = this.adm2UserRoleRelateDAO.selectByCriteria(userRoleCriteria);
        // (1) 先解除和此role相关的用户绑定关系
        if (CollectionUtils.isNotEmpty(dbUserRoleRelates)) {
			dbUserRoleRelates.forEach(relate -> oldUserIds.add(relate.getUserId()));
			this.adm2UserRoleRelateDAO.deleteByCriteria(userRoleCriteria);
        }

        // (2)再建立权限和用户的关联关系
        if (CollectionUtils.isNotEmpty(userIds)) {
            userRoleCriteria = new Adm2UserRoleRelateCriteria();
            criteria = userRoleCriteria.or();
            criteria.andUserIdIn(Lists.newArrayList(userIds));
            criteria.andRoleIdEqualTo(AuthConstants.PSEUDO_ID);
            this.adm2UserRoleRelateDAO.deleteByCriteria(userRoleCriteria);

            userIds.forEach((userId) -> {
                Adm2UserRoleRelate userRoleRelate = new Adm2UserRoleRelate();
                userRoleRelate.setUserId(userId);
                userRoleRelate.setRoleId(roleId);
                userRoleRelate.setCreateId(modifier);
                userRoleRelate.setModifyId(modifier);
                userRoleRelate.setCreateTime(now);
                userRoleRelate.setModifyTime(now);
                userRoleRelate.setStatus(AuthConstants.Status.VALID_STATUS2.getCode());
                this.adm2UserRoleRelateDAO.insertSelective(userRoleRelate);
            });
        }

        /**
         * <pre>
         * (3)更新原先绑定到此role的用户绑定数据:
         * 如果用户只有role这一个绑定关系,则删除绑定关系后需要插入PSEUDO_ID(-1)的数据
         * 如果用户不止role这一个绑定关系,则删除绑定关系后需要更新其他绑定关系的UPDATE_TIME
         * </pre>
         */
        oldUserIds.removeAll(userIds);
        if (CollectionUtils.isNotEmpty(oldUserIds)) {
            userRoleCriteria = new Adm2UserRoleRelateCriteria();
            criteria = userRoleCriteria.or();
            criteria.andUserIdIn(Lists.newArrayList(oldUserIds));
            Adm2UserRoleRelate userRoleRelate = new Adm2UserRoleRelate();
            userRoleRelate.setModifyId(modifier);
            userRoleRelate.setModifyTime(now);
            this.adm2UserRoleRelateDAO.updateByCriteriaSelective(userRoleRelate, userRoleCriteria);

            dbUserRoleRelates = this.adm2UserRoleRelateDAO.selectByCriteria(userRoleCriteria);
            dbUserRoleRelates.stream().forEach(relate -> oldUserIds.remove(relate.getUserId()));
            oldUserIds.stream().forEach(oldUserId -> {
                Adm2UserRoleRelate relate = new Adm2UserRoleRelate();
                relate.setUserId(oldUserId);
                relate.setRoleId(AuthConstants.PSEUDO_ID);
                relate.setCreateId(modifier);
                relate.setModifyId(modifier);
                relate.setCreateTime(now);
                relate.setModifyTime(now);
                relate.setStatus(AuthConstants.Status.VALID_STATUS2.getCode());
                this.adm2UserRoleRelateDAO.insertSelective(relate);
            });
        }
    }

    @Transactional
    public void saveAdmUserOrganizeRelate(Long userId, Long organizeId) {
        AdmOrganizeXAdmUserCriteria admOrganizeXAdmUserCriteria = new AdmOrganizeXAdmUserCriteria();
        AdmOrganizeXAdmUserCriteria.Criteria criteria = admOrganizeXAdmUserCriteria.createCriteria();
        criteria.andUserIdEqualTo(userId);
        List<AdmOrganizeXAdmUserKey> admOrganizeXAdmUserKeys = admOrganizeXAdmUserDAO
                .selectByCriteria(admOrganizeXAdmUserCriteria);

        AdmOrganizeXAdmUserKey admOrganizeXAdmUserKey = new AdmOrganizeXAdmUserKey();
        admOrganizeXAdmUserKey.setUserId(userId);
        admOrganizeXAdmUserKey.setOrganizeId(organizeId);
        if (CollectionUtils.isEmpty(admOrganizeXAdmUserKeys)) {
            admOrganizeXAdmUserDAO.insertSelective(admOrganizeXAdmUserKey);
        } else {
            admOrganizeXAdmUserDAO.updateByCriteriaSelective(admOrganizeXAdmUserKey, admOrganizeXAdmUserCriteria);
        }
    }

    public PageListDTO<AdmUserDTO> pageListExtBySelective(PageBounds pageBounds) {
        PageListDTO<AdmUserDTO> rs = new PageListDTO<>();
        PageList<AdmUserExt> userExtPageList = this.admUserDAO.queryExtBySelective(pageBounds);
        CommonUtils.pageList2PageListDTO(userExtPageList, rs, AdmUserDTO.class);
        return rs;
    }

    public List<SimpleAdm2UserRoleRelateDTO> queryUserRoleRelationBySelective(PageBounds pageBounds) {
        return this.adm2UserRoleRelateDAO.queryUserRoleRelationBySelective(pageBounds);
    }

    public Set<Long> queryUserIdBySelective(PageBounds pageBounds) {
        Set<Long> userIds = new HashSet<>();
        List<Adm2UserRoleRelate> userRoleRelates = this.adm2UserRoleRelateDAO
                .selectByCriteriaWithRowbounds(new Adm2UserRoleRelateCriteria(), pageBounds);
        if (CollectionUtils.isNotEmpty(userRoleRelates)) {
            userRoleRelates.forEach(userRoleRelate -> {
                userIds.add(userRoleRelate.getUserId());
            });

        }
        return userIds;
    }

    public Set<AdmUserDTO> queryUserDTOsByRoleId(Long roleId) {
        Set<AdmUserDTO> userDTOs = new HashSet<>();
        List<AdmUser> admUsers = this.adm2UserRoleRelateDAO.queryUserDTOsByRoleId(roleId);
        if (CollectionUtils.isNotEmpty(admUsers)) {
            admUsers.forEach((admUser) -> {
                userDTOs.add(CommonUtils.beanConvert(admUser, AdmUserDTO.class));
            });
        }
        return userDTOs;
    }

    public static void main(String[] args) {
		Set<Long> userIds = Sets.newHashSet(2l, 3l, 4l);
		Set<Long> oldUserIds = Sets.newHashSet(1l, 2l, 3l);
        Set<Long> newUserIds = userIds.stream().filter(id -> !oldUserIds.contains(id)).collect(Collectors.toSet());
        Set<Long> uptUserIds = oldUserIds.stream().filter(id -> userIds.contains(id)).collect(Collectors.toSet());
        Set<Long> delUserIds = oldUserIds.stream().filter(id -> !userIds.contains(id)).collect(Collectors.toSet());

        System.out.println(newUserIds.toString());
        System.out.println(uptUserIds.toString());
        System.out.println(delUserIds.toString());
    }
}
