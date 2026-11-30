package org.twiglau.lease.web.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.twiglau.lease.model.entity.UserInfo;
import org.twiglau.lease.model.enums.BaseStatus;
import org.twiglau.lease.web.admin.mapper.UserInfoMapper;
import org.twiglau.lease.web.admin.service.IUserInfoService;
import org.twiglau.lease.web.admin.vo.user.UserInfoQueryVo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 用户信息表 服务实现类
 * </p>
 *
 * @author zjw
 * @since 2024-06-05
 */
@Service
@RequiredArgsConstructor
public class UserInfoServiceImpl extends ServiceImpl<UserInfoMapper, UserInfo> implements IUserInfoService {

    private final UserInfoMapper userInfoMapper;

    /**
     * 分页查询用户信息
     *
     * @param page    分页对象
     * @param queryVo 查询信息
     * @return 分页信息
     */
    @Override
    public IPage<UserInfo> pageUserInfo(IPage<UserInfo> page, UserInfoQueryVo queryVo) {
        LambdaQueryWrapper<UserInfo> wrapper = Wrappers.lambdaQuery(UserInfo.class);
        wrapper.like(queryVo.getPhone() != null, UserInfo::getPhone, queryVo.getPhone());
        wrapper.eq(queryVo.getStatus() != null, UserInfo::getStatus, queryVo.getStatus());

        return this.page(page, wrapper);
    }

    /**
     * 根据id更新账号状态
     * @param id 用户id
     * @param status 更新后的用户状态
     */
    @Override
    public void updateStatusById(Long id, BaseStatus status) {
        LambdaUpdateWrapper<UserInfo> wrapper = Wrappers.lambdaUpdate(UserInfo.class);
        wrapper.eq(UserInfo::getId, id);
        wrapper.set(UserInfo::getStatus, status);

        this.update(wrapper);
    }
}
