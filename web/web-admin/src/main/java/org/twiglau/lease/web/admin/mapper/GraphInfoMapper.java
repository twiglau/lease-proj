package org.twiglau.lease.web.admin.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.twiglau.lease.model.entity.GraphInfo;
import org.twiglau.lease.model.enums.ItemType;
import org.twiglau.lease.web.admin.vo.graph.GraphVo;

import java.util.List;
import java.util.stream.Collectors;

/**
 * <p>
 * 图片信息表 Mapper 接口
 * </p>
 *
 * @author zjw
 * @since 2024-06-05
 */
public interface GraphInfoMapper extends BaseMapper<GraphInfo> {

    default List<GraphVo> selectListByItemTypeAndId(ItemType itemType, Long itemId)  {
        LambdaQueryWrapper<GraphInfo> queryWrapper = Wrappers.lambdaQuery(GraphInfo.class)
                .eq(GraphInfo::getItemType, itemType)
                .eq(GraphInfo::getItemId, itemId);
        List<GraphInfo> graphInfos = this.selectList(queryWrapper);
        return graphInfos.stream().map(g -> GraphVo.builder()
                .name(g.getName())
                .url(g.getUrl())
                .build()
        ).collect(Collectors.toList());


    }
}
