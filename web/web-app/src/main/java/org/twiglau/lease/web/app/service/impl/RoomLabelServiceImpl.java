package org.twiglau.lease.web.app.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.twiglau.lease.model.entity.RoomLabel;
import org.twiglau.lease.web.app.mapper.RoomLabelMapper;
import org.twiglau.lease.web.app.service.IRoomLabelService;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 房间&标签关联表 服务实现类
 * </p>
 *
 * @author zjw
 * @since 2024-06-05
 */
@Service
public class RoomLabelServiceImpl extends ServiceImpl<RoomLabelMapper, RoomLabel> implements IRoomLabelService {

}
