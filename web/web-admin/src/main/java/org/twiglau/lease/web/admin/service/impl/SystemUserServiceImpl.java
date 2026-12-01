package org.twiglau.lease.web.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.springframework.beans.BeanUtils;
import org.twiglau.lease.model.entity.SystemPost;
import org.twiglau.lease.model.entity.SystemUser;
import org.twiglau.lease.model.enums.BaseStatus;
import org.twiglau.lease.web.admin.mapper.SystemPostMapper;
import org.twiglau.lease.web.admin.mapper.SystemUserMapper;
import org.twiglau.lease.web.admin.service.ISystemUserService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.twiglau.lease.web.admin.vo.system.user.SystemUserItemVo;
import org.twiglau.lease.web.admin.vo.system.user.SystemUserQueryVo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 员工信息表 服务实现类
 * </p>
 *
 * @author zjw
 * @since 2024-06-05
 */
@Service
@RequiredArgsConstructor
public class SystemUserServiceImpl extends ServiceImpl<SystemUserMapper, SystemUser> implements ISystemUserService {

    private final SystemUserMapper systemUserMapper;
    private final SystemPostMapper systemPostMapper;

    /**
     * 分页查询员工信息
     * @param page 分页对象
     * @param queryVo 查询条件
     */
    @Override
    public IPage<SystemUserItemVo> selectSystemUserItemVoByPage(IPage<SystemUserItemVo> page, SystemUserQueryVo queryVo) {
        return systemUserMapper.selectSystemUserItemVoByPage(page, queryVo);
    }

    /**
     * 根据id查询员工信息
     * @param id 员工id
     */
    @Override
    public SystemUserItemVo selectSystemUserItemVoById(Long id) {
        SystemUser systemUser = systemUserMapper.selectById(id);
        SystemPost systemPost = systemPostMapper.selectById(systemUser.getPostId());
        SystemUserItemVo systemUserItemVo = new SystemUserItemVo();
        BeanUtils.copyProperties(systemUser, systemUserItemVo);
        systemUserItemVo.setPostName(systemPost.getName());
        systemUserItemVo.setPostCode(systemPost.getCode());

        return systemUserItemVo;
    }

    /**
     * 根据id修改员工状态
     * @param id 员工id
     * @param status 员工状态
     */
    @Override
    public void updateStatusByUserId(Long id, BaseStatus status) {
        LambdaUpdateWrapper<SystemUser> wrapper = Wrappers.lambdaUpdate(SystemUser.class);
        wrapper.eq(SystemUser::getId, id);
        wrapper.set(SystemUser::getStatus, status);

        this.update(wrapper);
    }

    /**
     * 判断用户名是否可用
     * @param username 用户名
     * @return 是否可用
     */
    @Override
    public Boolean isUsernameExists(String username) {
        LambdaQueryWrapper<SystemUser> wrapper = Wrappers.lambdaQuery(SystemUser.class);
        wrapper.eq(SystemUser::getUsername, username);

        long count = this.count(wrapper);
        return count == 0L;
    }
}
