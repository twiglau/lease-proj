package org.twiglau.lease.web.admin.mapper;

import org.twiglau.lease.model.entity.FeeValue;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.twiglau.lease.web.admin.vo.fee.FeeValueVo;

import java.util.List;

/**
 * <p>
 * 杂项费用值表 Mapper 接口
 * </p>
 *
 * @author zjw
 * @since 2024-06-05
 */
public interface FeeValueMapper extends BaseMapper<FeeValue> {

    List<FeeValueVo> getListByApartmentId(Long apartmentId);
}
