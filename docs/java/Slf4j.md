# @Slf4j 作用

@Slf4j 是 Lombok 的注解，作用是在编译器为类生成一个日志对象，省去手写这一行:

```java
private static final Logger log = LoggerFactory.getLogger(AppWebController.class);
```

Lombok 内部生成的就是上面这句（等价于 org.slf4j.Logger）, 所以类里可以直接用:

```java
@Slf4j
@RestController
@RequestMapper("/app")
public  class AppWebController {
    @GetMapping("/hello")
    public String hello() {
        log.info("收到请求");
        return "ok";
    }
}
```

关键点
1. 编译器生成，不影响运行时性能；依赖Lombok和注解处理器
2. static final: 每个类一个logger, SLF4J 的 logger 本身线程安全，可以跨请求复用；
3. 不需要额外依赖： Spring Boot 默认带 slf4j-api + Logback, @Slf4j 拿到的就是Logback实现的logger.
4. 字段名固定为log.如果类里已经有 log 字段， Lombok 会跳过生成； 名字叫 logger 则不会冲突，但 @Slf4j 生成的是 log.
5. 日志级别通过配置控制，而不是该代码：
```yaml
logging:
   level:
     org.twiglau.lease.web.app: debug
```