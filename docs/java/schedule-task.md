# 定时检查租约状态

通过定时任务，定时检查租约是否到期，SpringBoot内置了定时任务。

## 启用Spring Boot 定时任务

在SpringBoot启动类上增加 `@EnableScheduling` 注解。

```java
@SpringBootApplication
@EnableScheduling
public class AdminWebApplication {
    public static void main(String[] args) {
        SpringApplication.run(AdminWebApplication.class, args);
    }
}
```

## 编写定时逻辑

在web-admin模块下创建 org.twiglau.lease.web.admin.schedule.ScheduledTasks 类

```text
Spring Boot 中的 cron 表达式语法：


├────────────────────────────── second (0-59)
│
│  ├─────────────────────────── minute (0 - 59)
│  │
│  │  ├──────────────────────── hour (0 - 23)
│  │  │
│  │  │  ├───────────────────── day of the month (1 - 31)
│  │  │  │
│  │  │  │  ├────────────────── month (1 - 12) (or JAN-DEC)
│  │  │  │  │
│  │  │  │  │  ├─────────────── day of the week (0 - 7)
│  │  │  │  │  │                 (0 or 7 is Sunday, or MON-SUN)
│  │  │  │  │  │
│  │  │  │  │  │
*  *  *  *  *  *

```

```java
@Component
@RequiredArgsConstructor
public class ScheduledTasks {
    private LeaseAgreementService leaseAgreementService;
    
    @Scheduled(cron = "0 0 0 * * ?")
    public void checkLeaseStatus() {
        Date now = new Date();
        LambdaUpdateWrapper<LeaseAgreement> wrapper =  Wrappers.lambdaUpdate(LeaseAgreement.class)
                .le(LeaseAgreement::getLeaseEndDate, now)
                .set(LeaseAgreement::getStatus, LeaseStatus.SIGNED)
                .in(LeaseAgreement::getStatus, LeaseStatus.SIGNED, LeaseStatus.WITHDRAWING);
                
                
        
        leaseAgreementService.update(wrapper);
    }
}
```