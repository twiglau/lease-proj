# @TableField 和 @JsonProperty,@JsonIgnore 区别？

三个注解作用在三个完全不同的层面，不能互相替代


| 注解 | 所属框架 | 管什么 | 影响方向 |
|-----|--------|-------|---------|
| @TableField(select = false) | MyBatis-Plus | 生成的SELECT列清单里面不包含password | 数据库 → Java(查询) |
| @JsonProperty(access = WRITE_ONLY) | Jackson | 反序列化允许，序列化忽略 | JSON请求 → Java(可以写)；Java  →  JSON响应（不输出） |
| @JsonIgnore | Jackson | 序列化和反序列化 都忽略 | 两个方向都禁用 |

## SystemUser 配置

```java
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("system_user")
@Schema(name = "SystemUser", description = "员工信息表")
public class SystemUser extends BaseEntity {

    @Schema(description = "用户名")
    private String username;

    @Schema(description = "密码")
    @TableField(value = "password", select = false)
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;
}
```

### 为什么不用 @JsonIgnore: 因为 SystemUser 需要接收密码；

- 新增用户，注册，登录接口的请求体里都有 password;
- 如果加 @JsonIgnore,Jackson反序列化时会直接跳过这个字段，`systemUser.getPassword()` 永远是 null,登录和新增都会失败。
- `WRITE_ONLY` 正好是「只写不读」：请求能传进来，响应不会带出去。这才是密码字段在实体上该有的语义。

```java
@TableField(value = "password", select = false)
@JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
private String password;

//- 查询时：MP的 selectById, selectList 等内置方法不会查password, 避免把哈希值无意义地加载进内存，打进日志；
//- 写入时：insert / update 仍然会写 password, 不受 select = false 影响；
//- 响应时: JSON序列化跳过，接口不会把哈希泄露给前端；
//- 请求时: 反序列化正常接收，新增/登录可用；
```