package org.twiglau.lease.web.app.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.twiglau.lease.model.entity.LabelInfo;
import org.twiglau.lease.web.app.mapper.LabelInfoMapper;
import org.twiglau.lease.web.app.service.ILabelInfoService;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 标签信息表 服务实现类
 * </p>
 *
 * @author zjw
 * @since 2024-06-05
 */
@Service
public class LabelInfoServiceImpl extends ServiceImpl<LabelInfoMapper, LabelInfo> implements ILabelInfoService {

}
