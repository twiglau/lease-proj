# Mybatis-Plus分页插件注意事项

使用Mybatis-Plus的分页插件进行分页查询时，如果结果需要使用<collection>进行映射，只能使用 `嵌套查询(Nested Select for Collection)`,
而不能使用 `嵌套结果映射(Nested Results for Collection)`.


## 嵌套结果映射


```xml
<select id="selectRoomPage" resultMap="RoomPageMap">
    SELECT 
       ri.id AS room_id,
       ri.number,
       ri.rent,
       gi.id AS graph_id,
       gi.url,
       gi.room_id
    FROM room_info ri
      LEFT JOIN graph_info gi ON ri.id=gi.room_id
</select>

<resultMap id="RoomPageMap" type="RoomInfoVo" autoMapping="true">
  <id column="room_id" property="id" />
  <collection property="graphInfoList" ofType="GraphInfo" autoMapping="true">
      <id column="graph_id" property="id" />
  </collection>
</resultMap>
```

## 嵌套查询

这种方法使用两个独立的查询语句来获取一对多关系的数据。
首先，Mybatis会执行**主查询**来获取room_info列表，
然后对于每个 room_info,Mybatis都会执行一次子查询来获取其对应的graph_info.

```xml
<select id="selectRoomPage" resultMap="RoomPageMap">
    SELECT
       id,
       number,
       rent
    FROM room_info
</select>

<select id="selectGraphByRoomId" resultType="GraphInfo">
     SELECT
         id,
         url,
         room_id
     FROM graph_info
     WHERE room_id=#{id}
</select>

<resultMap id="RoomPageMap" type="RoomInfoVo" autoMapping="true">
     <id column="id" property="id" />
     <collection 
             property="graphInfoList" 
             ofType="GraphInfo" 
             select="selectGraphByRoomId" 
             column="id"
     />
</resultMap>
```