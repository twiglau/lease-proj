package org.twiglau.lease.web.app.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.twiglau.lease.model.entity.FeeValue;
import org.twiglau.lease.web.app.mapper.FeeValueMapper;
import org.twiglau.lease.web.app.service.IFeeValueService;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 杂项费用值表 服务实现类
 * </p>
 *
 * @author zjw
 * @since 2024-06-05
 */
@Service
public class FeeValueServiceImpl extends ServiceImpl<FeeValueMapper, FeeValue> implements IFeeValueService {

}
