package org.twiglau.lease.web.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.BeanUtils;
import org.twiglau.lease.model.entity.*;
import org.twiglau.lease.model.enums.ItemType;
import org.twiglau.lease.model.enums.ReleaseStatus;
import org.twiglau.lease.web.admin.mapper.RoomInfoMapper;
import org.twiglau.lease.web.admin.service.*;
import org.twiglau.lease.web.admin.vo.attr.AttrValueVo;
import org.twiglau.lease.web.admin.vo.graph.GraphVo;
import org.twiglau.lease.web.admin.vo.room.RoomDetailVo;
import org.twiglau.lease.web.admin.vo.room.RoomItemVo;
import org.twiglau.lease.web.admin.vo.room.RoomQueryVo;
import org.twiglau.lease.web.admin.vo.room.RoomSubmitVo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <p>
 * 房间信息表 服务实现类
 * </p>
 *
 * @author zjw
 * @since 2024-06-05
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class RoomInfoServiceImpl extends ServiceImpl<RoomInfoMapper, RoomInfo> implements IRoomInfoService {

    private final RoomInfoMapper roomInfoMapper;
    private final IApartmentRoomService apartmentRoomService;
    private final IGraphInfoService graphInfoService;
    private final IRoomFacilityService roomFacilityService;
    private final IFacilityInfoService facilityInfoService;
    private final IRoomLabelService roomLabelService;
    private final ILabelInfoService labelInfoService;
    private final IRoomAttrValueService roomAttrValueService;
    private final IAttrValueService attrValueService;
    private final IAttrKeyService attributeKeyService;
    private final IRoomPaymentTypeService roomPaymentTypeService;
    private final IRoomLeaseTermService roomLeaseTermService;
    private final ILeaseTermService leaseTermService;
    private final IPaymentTypeService paymentTypeService;


    /**
     * 保存或更新房间信息
     * 使用 this.saveOrUpdate() 引起警告：
     * - @Transactional 自调用(实际上是目标对象内的方法调用目标对象的另一个方法)在运行时不会导致实际的事务
     * ---------------------------------------------------------------------
     * 引起警告原因：
     * - this 拿到的是原始对象，不是代理对象
     * - @Transactional 的实现靠 AOP 代理。外部调用时，调用链是这样：
     * Controller
     *     |  注入的是代理对象(CGLIB/JDK Proxy)
     *     ▼
     *  [Proxy] 查方法上的 @Transcational - 开启事务
     *     |
     *     ▼
     *  RoomInfoServiceImpl (target 原始对象)
     *     └─ this.saveOrUpdate(...)  ←  这里的 this 是 target, 不走 Proxy
     *                                    → 没有任何拦截器 → @Transactional 不生效
     *  ------------------------------------------------------------------------
     *  关键在于 Spring 的代理是 包装 在对象外面的；调用外部Bean时拿到的是代理，而进入方法体后 this 永远指向被
     *  包装的原始实例。
     *  所以同一个类里 this.xxx() 的调用**完全不会经过代理**，注解，切面全部失效。
     *  -------------------------------------------------------------------------
     *  ServiceImpl.saveOrUpdate 在 MyBatis-Plus 里确实带了 @Transactional(rollbackFor = Exception.class),
     *  IDEA 正是检测到 “这是个被代理增强的方法，但你用 this 调用它”， 才给出自调用警告。
     * @param roomSubmitVo 房间信息
     */
    @Override
    public void saveOrUpdateRoomInfo(RoomSubmitVo roomSubmitVo) {

        // 更新公寓，先删除历史关联信息
        if (roomSubmitVo.getId() != null) {
            // 删除历史关联信息
            clearRoomInfoHistory(roomSubmitVo.getId());
        }

        // 保存更新房间信息
        super.saveOrUpdate(roomSubmitVo);

        // 保存房间关联信息
        saveRoomGraphInfo(roomSubmitVo);
        saveRoomFacility(roomSubmitVo);
        saveRoomLabel(roomSubmitVo);
        saveRoomAttrValue(roomSubmitVo);
        saveRoomPaymentType(roomSubmitVo);
        saveRoomLeaseTerm(roomSubmitVo);
    }

    private void saveRoomLeaseTerm(RoomSubmitVo roomSubmitVo) {
        List<Long> leaseTermIdList = roomSubmitVo.getLeaseTermIds();
        if (!CollectionUtils.isEmpty(leaseTermIdList)) {
            List<RoomLeaseTerm> roomLeaseTermList = leaseTermIdList.stream().map(leaseTermId -> {
                RoomLeaseTerm roomLeaseTerm = new RoomLeaseTerm();
                roomLeaseTerm.setLeaseTermId(leaseTermId);
                roomLeaseTerm.setRoomId(roomSubmitVo.getId());
                return roomLeaseTerm;
            }).toList();
            roomLeaseTermService.saveBatch(roomLeaseTermList);
        }
    }

    private void saveRoomPaymentType(RoomSubmitVo roomSubmitVo) {
        List<Long> paymentTypeIdList = roomSubmitVo.getPaymentTypeIds();
        if (!CollectionUtils.isEmpty(paymentTypeIdList)) {
            List<RoomPaymentType> roomPaymentTypeList = paymentTypeIdList.stream().map(paymentTypeId -> {
                RoomPaymentType roomPaymentType = new RoomPaymentType();
                roomPaymentType.setPaymentTypeId(paymentTypeId);
                roomPaymentType.setRoomId(roomSubmitVo.getId());
                return roomPaymentType;
            }).toList();
            roomPaymentTypeService.saveBatch(roomPaymentTypeList);
        }
    }

    private void saveRoomAttrValue(RoomSubmitVo roomSubmitVo) {
        List<Long> attrValueIdList = roomSubmitVo.getAttrValueIds();
        if (!CollectionUtils.isEmpty(attrValueIdList)) {
            List<RoomAttrValue> roomAttr = attrValueIdList.stream().map(attrValueId -> {
                RoomAttrValue roomAttrValue = new RoomAttrValue();
                roomAttrValue.setAttrValueId(attrValueId);
                roomAttrValue.setRoomId(roomSubmitVo.getId());
                return roomAttrValue;
            }).toList();
            roomAttrValueService.saveBatch(roomAttr);
        }
    }

    private void saveRoomLabel(RoomSubmitVo roomSubmitVo) {
        List<Long> labelIdList = roomSubmitVo.getLabelInfoIds();
        if (!CollectionUtils.isEmpty(labelIdList)) {
            List<RoomLabel> roomLabelList = labelIdList.stream().map(labelId -> {
                RoomLabel roleLabel = new RoomLabel();
                roleLabel.setLabelId(labelId);
                roleLabel.setRoomId(roomSubmitVo.getId());
                return roleLabel;
            }).toList();
            roomLabelService.saveBatch(roomLabelList);
        }
    }

    private void saveRoomFacility(RoomSubmitVo roomSubmitVo) {
        List<Long> facilityInfoIdList = roomSubmitVo.getFacilityInfoIds();
        if (!CollectionUtils.isEmpty(facilityInfoIdList)) {
            List<RoomFacility> roomFacilityList = facilityInfoIdList.stream().map(facilityInfoId -> {
                RoomFacility roomFacility = new RoomFacility();
                roomFacility.setFacilityId(facilityInfoId);
                roomFacility.setRoomId(roomSubmitVo.getId());
                return roomFacility;
            }).toList();
            roomFacilityService.saveBatch(roomFacilityList);
        }
    }

    private void saveRoomGraphInfo(RoomSubmitVo roomSubmitVo) {
        List<GraphVo> graphVoList = roomSubmitVo.getGraphVoList();
        if (!CollectionUtils.isEmpty(graphVoList)) {
            List<GraphInfo> graphInfoList = graphVoList.stream().map(graphVo -> {
                GraphInfo graphInfo = new GraphInfo();
                graphInfo.setItemId(roomSubmitVo.getId());
                graphInfo.setItemType(ItemType.ROOM);
                graphInfo.setName(graphVo.getName());
                graphInfo.setUrl(graphVo.getUrl());
                return graphInfo;
            }).collect(Collectors.toList());
            graphInfoService.saveBatch(graphInfoList);
        }
    }

    /**
     * 删除房间历史关联信息
     *
     * @param roomInfoId 房间id
     */
    private void clearRoomInfoHistory(Long roomInfoId) {
        // 删除图片信息
        Boolean removed = graphInfoService.removeByRoomInfoId(roomInfoId);
        log.info("删除房间图片信息: {}", removed);

        // 删除房间配套关系信息
        removed = roomFacilityService.removeByRoomInfoId(roomInfoId);
        log.info("删除房间配套关系信息: {}", removed);

        // 删除房间标签关系信息
        removed = roomLabelService.removeByRoomInfoId(roomInfoId);
        log.info("删除房间标签关系信息: {}", removed);

        // 删除房间属性值关系
        removed = roomAttrValueService.removeByRoomInfoId(roomInfoId);
        log.info("删除房间属性值关系: {}", removed);

        // 删除房间支付方式关系
        removed = roomPaymentTypeService.removeByRoomInfoId(roomInfoId);
        log.info("删除房间支付方式关系: {}", removed);

        // 删除房间租期关系
        removed = roomLeaseTermService.removeByRoomInfoId(roomInfoId);
        log.info("删除房间租期关系: {}", removed);
    }

    /**
     * 根据id删除房间信息
     *
     * @param roomId 房间id
     */
    @Override
    public void removeRoomById(Long roomId) {
        clearRoomInfoHistory(roomId);
        this.removeById(roomId);
    }

    /**
     * 根据id修改房间发布状态
     *
     * @param roomId 房间id
     * @param status 发布状态
     */
    @Override
    public void updateReleaseStatusById(Long roomId, ReleaseStatus status) {
        LambdaUpdateWrapper<RoomInfo> wrapper = Wrappers.lambdaUpdate(RoomInfo.class)
                .eq(RoomInfo::getId, roomId)
                .set(RoomInfo::getIsRelease, status);
        this.update(wrapper);
    }

    @Override
    public List<RoomInfo> listBasicByApartmentId(Long apartmentId) {
        LambdaQueryWrapper<RoomInfo> wrapper = Wrappers.lambdaQuery(RoomInfo.class)
                .eq(RoomInfo::getApartmentId, apartmentId);
        return this.list(wrapper);
    }

    /**
     * 根据条件分页查询房间列表
     *
     * @param page    分页对象
     * @param queryVo 查询条件
     * @return 房间列表
     */
    @Override
    public IPage<RoomItemVo> pageRoomItemVo(IPage<RoomItemVo> page, RoomQueryVo queryVo) {
        return roomInfoMapper.pageRoomItemByQuery(page, queryVo);
    }

    /**
     * 根据id获取房间详细信息
     *
     * @param roomId 房间id
     * @return 房间详细信息
     */
    @Override
    public RoomDetailVo getDetailById(Long roomId) {
        //1.查询RoomInfo
            RoomInfo roomInfo = roomInfoMapper.selectById(roomId);
            //2.查询所属公寓信息
            ApartmentInfo apartmentInfo = apartmentRoomService.getApartmentInfoById(roomInfo.getApartmentId());
            //3.查询graphInfoList
            List<GraphVo> graphVoList = graphInfoService.selectListByItemTypeAndId(ItemType.ROOM, roomId);

            //4.查询attrValueList
            List<AttrValueVo> attrvalueVoList = Collections.emptyList();
            List<Long> attrvalueIdList = roomAttrValueService.selectAttrValueIdListByRoomId(roomId);
            if (!CollectionUtils.isEmpty(attrvalueIdList)) {
                List<AttrValue> attrValueList = attrValueService.selectAttrValueListByIdList(attrvalueIdList);

                if (!CollectionUtils.isEmpty(attrValueList)) {
                    List<Long> attrKeyIdList = attrValueList.stream().map(AttrValue::getAttrKeyId).toList();
                    Map<Long, AttrKey> attrKeyMap = attributeKeyService.selectAttrKeyMapByAttrKeyIdList(attrKeyIdList);

                    attrvalueVoList = attrValueList
                            .stream()
                            .map(attrValue -> {
                                AttrValueVo attrValueVo = new AttrValueVo();
                                BeanUtils.copyProperties(attrValue, attrValueVo);
                                AttrKey attrKey = attrKeyMap.get(attrValue.getAttrKeyId());
                                attrValueVo.setAttrKeyName(attrKey == null ? null : attrKey.getName());
                                return attrValueVo;
                            })
                            .toList();
                }
            }

            //5.查询facilityInfoList
            List<FacilityInfo> facilityInfoList = facilityInfoService.selectListByRoomId(roomId);
            //6.查询labelInfoList
            List<LabelInfo> labelInfoList = labelInfoService.selectListByRoomId(roomId);
            //7.查询paymentTypeList
            List<PaymentType> paymentTypeList = paymentTypeService.selectListByRoomId(roomId);
            //8.查询leaseTermList
            List<LeaseTerm> leaseTermList = leaseTermService.selectListByRoomId(roomId);

            RoomDetailVo roomDetailVo = new RoomDetailVo();
            BeanUtils.copyProperties(roomInfo, roomDetailVo);
            roomDetailVo.setApartmentInfo(apartmentInfo);
            roomDetailVo.setGraphVoList(graphVoList);
            roomDetailVo.setAttrValueVoList(attrvalueVoList);
            roomDetailVo.setFacilityInfoList(facilityInfoList);
            roomDetailVo.setLabelInfoList(labelInfoList);
            roomDetailVo.setPaymentTypeList(paymentTypeList);
            roomDetailVo.setLeaseTermList(leaseTermList);
        return roomDetailVo;
    }
}
