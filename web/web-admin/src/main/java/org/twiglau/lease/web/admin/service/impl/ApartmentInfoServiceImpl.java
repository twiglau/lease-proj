package org.twiglau.lease.web.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.BeanUtils;
import org.twiglau.lease.exception.LeaseException;
import org.twiglau.lease.model.entity.*;
import org.twiglau.lease.model.enums.ItemType;
import org.twiglau.lease.model.enums.ReleaseStatus;
import org.twiglau.lease.result.ResultCodeEnum;
import org.twiglau.lease.web.admin.mapper.ApartmentInfoMapper;
import org.twiglau.lease.web.admin.service.*;
import org.twiglau.lease.web.admin.vo.apartment.ApartmentDetailVo;
import org.twiglau.lease.web.admin.vo.apartment.ApartmentItemVo;
import org.twiglau.lease.web.admin.vo.apartment.ApartmentQueryVo;
import org.twiglau.lease.web.admin.vo.apartment.ApartmentSubmitVo;
import org.twiglau.lease.web.admin.vo.fee.FeeValueVo;
import org.twiglau.lease.web.admin.vo.graph.GraphVo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <p>
 * 公寓信息表 服务实现类
 * </p>
 *
 * @author zjw
 * @since 2024-06-05
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class ApartmentInfoServiceImpl extends ServiceImpl<ApartmentInfoMapper, ApartmentInfo> implements IApartmentInfoService {

    private final ApartmentInfoMapper apartmentInfoMapper;
    private final IGraphInfoService graphInfoService;
    private final IApartmentFacilityService apartmentFacilityService;
    private final IApartmentLabelService apartmentLabelService;
    private final IApartmentFeeValueService apartmentFeeValueService;
    private final IApartmentRoomService apartmentRoomService;
    private final ILabelInfoService labelInfoService;
    private final IFacilityInfoService facilityInfoService;
    private final IFeeValueService feeValueService;
    private final IFeeKeyService feeKeyService;

    /**
     * 保存或更新公寓信息
     */
    @Override
    public void saveOrUpdateApartmentInfo(ApartmentSubmitVo apartmentSubmitVo) {
        // 0. 更新公寓，先删除历史关联信息
        if (apartmentSubmitVo.getId() != null) {
            clearApartmentHistory(apartmentSubmitVo.getId());
        }

        // 1. 保存更新公寓信息: 确保公寓ID主键存在
        super.saveOrUpdate(apartmentSubmitVo);

        // 2.然后根据公寓ID,再保存公寓关联信息
        saveApartmentGraphInfo(apartmentSubmitVo);
        saveApartmentFacility(apartmentSubmitVo);
        saveApartmentLabel(apartmentSubmitVo);
        saveApartmentFeeValue(apartmentSubmitVo);
    }

    /**
     * 清理公寓关联的历史信息
     */
    private void clearApartmentHistory(Long apartmentId) {
        // 删除图片信息
        Boolean removed = graphInfoService.removeByApartmentId(apartmentId);
        log.info("删除公寓图片信息: {}", removed);

        // 删除公寓配套关系信息
        removed = apartmentFacilityService.removeByApartmentId(apartmentId);
        log.info("删除公寓配套关系信息: {}", removed);

        // 删除公寓标签关系信息
        removed = apartmentLabelService.removeByApartmentId(apartmentId);
        log.info("删除公寓标签关系信息: {}", removed);

        // 删除公寓杂费值关系信息
        removed = apartmentFeeValueService.removeByApartmentId(apartmentId);
        log.info("删除公寓杂费值关系信息: {}", removed);
    }

    /**
     * 保存图片信息
     */
    private void saveApartmentGraphInfo(ApartmentSubmitVo apartmentSubmitVo) {
        List<GraphVo> graphVoList = apartmentSubmitVo.getGraphVoList();
        boolean isEmptyList = CollectionUtils.isEmpty(graphVoList);
        // graphVoList != null && !graphVoList.isEmpty()
        if (!isEmptyList) {
            List<GraphInfo> graphInfoList = graphVoList.stream().map(graphVo -> {
                GraphInfo graphInfo = new GraphInfo();
                graphInfo.setItemId(apartmentSubmitVo.getId());
                graphInfo.setItemType(ItemType.APARTMENT);
                graphInfo.setName(graphVo.getName());
                graphInfo.setUrl(graphVo.getUrl());
                return graphInfo;
            }).collect(Collectors.toList());
            graphInfoService.saveBatch(graphInfoList);
        }
    }

    /**
     * 保存公寓配套关系信息
     */
    private void saveApartmentFacility(ApartmentSubmitVo apartmentSubmitVo) {
        List<Long> facilityInfoIdList = apartmentSubmitVo.getFacilityInfoIds();
        boolean isEmptyList = CollectionUtils.isEmpty(facilityInfoIdList);
        // facilityInfoIdList != null && !facilityInfoIdList.isEmpty()
        if (!isEmptyList) {
            List<ApartmentFacility> apartmentFacilityList = facilityInfoIdList.stream().map(facilityInfoId -> {
                ApartmentFacility apartmentFacility = new ApartmentFacility();
                apartmentFacility.setApartmentId(apartmentSubmitVo.getId());
                apartmentFacility.setFacilityId(facilityInfoId);
                return apartmentFacility;
            }).collect(Collectors.toList());
            apartmentFacilityService.saveBatch(apartmentFacilityList);
        }
    }

    /**
     * 保存公寓标签关系信息
     */
    private void saveApartmentLabel(ApartmentSubmitVo apartmentSubmitVo) {
        List<Long> labelIdList = apartmentSubmitVo.getLabelIds();
        boolean isEmptyList = CollectionUtils.isEmpty(labelIdList);
        if (!isEmptyList) {
            List<ApartmentLabel> apartmentLabelList = labelIdList.stream().map(labelId -> {
                ApartmentLabel apartmentLabel = new ApartmentLabel();
                apartmentLabel.setApartmentId(apartmentSubmitVo.getId());
                apartmentLabel.setLabelId(labelId);
                return apartmentLabel;
            }).collect(Collectors.toList());
            apartmentLabelService.saveBatch(apartmentLabelList);
        }
    }

    /**
     * 保存公寓杂费值关系信息
     */
    private void saveApartmentFeeValue(ApartmentSubmitVo apartmentSubmitVo) {
        List<Long> feeValueIdList = apartmentSubmitVo.getFeeValueIds();
        boolean isEmptyList = CollectionUtils.isEmpty(feeValueIdList);
        if (!isEmptyList) {
            List<ApartmentFeeValue> apartmentFeeValueList = feeValueIdList.stream().map(feeValueId -> {
                ApartmentFeeValue apartmentFeeValue = new ApartmentFeeValue();
                apartmentFeeValue.setApartmentId(apartmentSubmitVo.getId());
                apartmentFeeValue.setFeeValueId(feeValueId);
                return apartmentFeeValue;
            }).toList();
            apartmentFeeValueService.saveBatch(apartmentFeeValueList);
        }
    }

    /**
     * 根据条件分页查询公寓列表
     */
    @Override
    public IPage<ApartmentItemVo> pageApartmentItemVo(IPage<ApartmentItemVo> page, ApartmentQueryVo queryVo) {
        return apartmentInfoMapper.pageApartmentItemByQuery(page, queryVo);
    }

    /**
     * 代码中，做多表关联操作
     * @param apartmentId 公寓id
     * @return
     */
    @Override
    public ApartmentDetailVo getApartmentDetailById(Long apartmentId) {
        //1.查询公寓信息 ApartmentInfo
        ApartmentInfo apartmentInfo = this.getById(apartmentId);
        if (apartmentInfo == null) {
            return null;
        }

        //2.查询图片信息 GraphInfo
        List<GraphVo> graphVoList = graphInfoService.selectListByItemTypeAndId(ItemType.APARTMENT, apartmentId);

        //3.查询标签关系LabelInfo
//        List<Long> labelInfoIdList = apartmentLabelService.selectLabelInfoIdListByApartmentId(apartmentId);
//        List<LabelInfo> labelInfoList = labelInfoService.listByIds(labelInfoIdList);
        List<LabelInfo> labelInfoList = labelInfoService.selectListByApartmentId(apartmentId);

        //4.查询FacilityInfo
        List<Long> facilityInfoIdList = apartmentFacilityService.selectFacilityInfoIdListByApartmentId(apartmentId);
        List<FacilityInfo> facilityInfoList = facilityInfoService.listByIds(facilityInfoIdList);

        //5.查询FeeValue
        List<FeeValueVo> feeValueVoList = feeValueService.getListByApartmentId(apartmentId);
//        List<Long> feeValueIdList = apartmentFeeValueService.selectFeeValueIdsByApartmentId(apartmentId);
//        List<FeeValue> feeValueList = feeValueService.listByIds(feeValueIdList);
//
//        List<Long> feeKeyIdList = feeValueList.stream().map(FeeValue::getFeeKeyId).toList();
//        Map<Long, FeeKey> feeKeyMap = feeKeyService.selectFeeKeyMapByFeeKeyIdList(feeKeyIdList);
//        List<FeeValueVo> feeValueVoList = BeanUtil.copyToList(feeValueList, FeeValueVo.class)
//                .stream()
//                .peek(feeValueVo -> feeValueVo.setFeeKeyName(feeKeyMap.get(feeValueVo.getFeeKeyId()).getName()))
//                .toList();

        // 封装数据
        ApartmentDetailVo adminApartmentDetailVo = new ApartmentDetailVo();
        // 只要属性名一致，就可以复制
        BeanUtils.copyProperties(apartmentInfo, adminApartmentDetailVo);
        adminApartmentDetailVo.setGraphVoList(graphVoList);
        adminApartmentDetailVo.setLabelInfoList(labelInfoList);
        adminApartmentDetailVo.setFacilityInfoList(facilityInfoList);
        adminApartmentDetailVo.setFeeValueVoList(feeValueVoList);

        return adminApartmentDetailVo;
    }

    @Override
    public void removeApartmentById(Long apartmentId) {
        // 公寓下存在房间不允许删除
        Long count = apartmentRoomService.countRoomByApartmentId(apartmentId);
        if (count > 0){
            throw new LeaseException(ResultCodeEnum.ADMIN_APARTMENT_DELETE_ERROR); // IllegalStateException("公寓下存在房间，不允许删除");
        }
        clearApartmentHistory(apartmentId);
        this.removeById(apartmentId);
    }

    /**
     * 修改公寓发布状态
     * @param apartmentId 公寓id
     * @param status 发布状态
     */
    @Override
    public void updateReleaseStatusById(Long apartmentId, ReleaseStatus status) {
        LambdaUpdateWrapper<ApartmentInfo> wrapper = Wrappers.lambdaUpdate(ApartmentInfo.class)
                .eq(ApartmentInfo::getId, apartmentId)
                .set(ApartmentInfo::getIsRelease, status.getCode());
        this.update(wrapper);
    }

    /**
     * 根据区县id查询公寓信息列表
     * @param districtId 区县id
     * @return 公寓信息列表
     */
    @Override
    public List<ApartmentInfo> listInfoByDistrictId(Long districtId) {
        LambdaQueryWrapper<ApartmentInfo> wrapper = Wrappers.lambdaQuery(ApartmentInfo.class)
                .eq(ApartmentInfo::getDistrictId, districtId);
        return this.list(wrapper);
    }
}
