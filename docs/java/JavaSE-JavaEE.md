# JavaSE和JavaEE

Jave SE 和 Java EE 是 Java 平台的两个不同版本（技术体系），主要区别在于应用场景和提供的功能。

## Java SE(Java Platform, Standard Edition)

它是Java的基础平台，提供Java核心语言和基础API.

主要包含：
* Java基础语法；
* 面向对象编程；
* 集合框架(Collection)
* 多线程(Thread)
* IO/NIO
* JDBC
* JVM
* 网络编程
* Lambda,Stream API

主要用途：
* 桌面应用程序；
* 命令行程序
* Java基础开发；
* 作为Java EE 和其他 Java 技术体系的基础；

## Java EE(Java Platform, Enterprise Edition)

它是在Java SE 基础上扩展的企业级应用开发平台，提供构建大型企业应用所需的规范和API.

主要包含：
* Servlet: 处理HTTP请求；
* JSP: 动态网页技术；
* JPA: Java持久化API;
* EJB: 企业级 Java Bean;
* JMS: 消息服务；
* JTA: 事务管理；
* JAX-RS: RESTful Web 服务；

主要用途：
* 企业级Web应用；
* 分布式应用；
* 企业后台管理系统；
* 大型业务系统；


## Java SE 和 Java EE 区别

| 对比项 | Java SE | Java EE |
|-------|---------|---------|
|全称 | Standard Edition | Enterprise Edition |
|中文 | 标准版 | 企业版 |
|定位 | Java基础平台 | 企业级开发平台 |
|主要用途 | 基础应用开发 | 企业级开发平台 |
|技术内容 | 集合，IO, JDBC等 | Servlet,JPA,JMS等 |
|运行环境 | JDK/JVM | Java SE + 企业级运行环境 |

## Java 体系结构

```text
                         Java EE
                 企业级开发：Servlet, JPA, JMS, JAX-RS等
                            |
                         Jave SE
                 核心基础：集合，IO,多线程， JDBC, JVM 等
                            |
                           JVM
                  Java虚拟机，负责执行 Java 字节码
```

## 补充： Java EE 后来改名了

| 名称 | 说明 |
|------|-----|
| Java SE | Java 标准版 |
| Java EE | Java 企业版，旧名称 |
| Jakarta EE | Java EE 后续发展而来的新名称 |

2017， Java EE 移交给 Eclipse 基金会，之后更名为 Jakarta EE.

例如：
* javax.persistence -> jakarta.persistence
* javax.servlet -> jakarta.servlet