# 时间格式化

ViewAppointment 实体类中的 appointmentTime 字段为 Date 类型，Date类型的字段在序列化成JSON字符串时，需要考虑两个
点，分别是 格式 和 时区。本项目使用JSON序列化框架为 Jackson,具体配置如下

## 格式

格式可按照字段单独配置，也可全局配置。

- 单独配置： 在指定字段增加 `@JsonFormat` 注解：

```java
@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
private Date appointmentTime;
```

- 全局配置： 在 `application.yml` 中增加如下内容:

```yml
spring:
  jackson:
    date-format: yyyy-MM-dd HH:mm:ss
```

## 时区

时区同样可按照字段单独配置，也可全局配置。

- 单独配置：在指定字段增加 `@JsonFormat` 注解：

```java
@JsonFormat(timezone = "GMT+8")
private Date appointmentTime;
```

- 全局配置

```yaml
spring:
  jackson:
    time-zone: GMT+8
```
