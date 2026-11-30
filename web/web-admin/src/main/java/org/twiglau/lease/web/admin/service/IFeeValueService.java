package org.twiglau.lease.web.admin.service;

import org.twiglau.lease.model.entity.FeeValue;
import com.baomidou.mybatisplus.extension.service.IService;
import org.twiglau.lease.web.admin.vo.fee.FeeValueVo;

import java.util.List;

/**
 * <p>
 * 杂项费用值表 服务类
 * </p>
 *
 * @author zjw
 * @since 2024-06-05
 */
public interface IFeeValueService extends IService<FeeValue> {

    List<FeeValueVo> getListByApartmentId(Long apartmentId);
}
