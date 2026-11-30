package org.twiglau.lease.web.admin.service.impl;

import lombok.RequiredArgsConstructor;
import org.twiglau.lease.model.entity.FeeValue;
import org.twiglau.lease.web.admin.mapper.FeeValueMapper;
import org.twiglau.lease.web.admin.service.IFeeValueService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.twiglau.lease.web.admin.vo.fee.FeeValueVo;

import java.util.List;

/**
 * <p>
 * 杂项费用值表 服务实现类
 * </p>
 *
 * @author zjw
 * @since 2024-06-05
 */
@Service
@RequiredArgsConstructor
public class FeeValueServiceImpl extends ServiceImpl<FeeValueMapper, FeeValue> implements IFeeValueService {

    private final FeeValueMapper feeValueMapper;

    @Override
    public List<FeeValueVo> getListByApartmentId(Long apartmentId) {
        return feeValueMapper.getListByApartmentId(apartmentId);
    }
}
