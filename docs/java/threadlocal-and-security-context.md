# ThreadLocal、LoginUserHolder 与 SecurityContextHolder

> 适用版本：JDK 17、Spring Boot 3.0.x、Spring Security 6.x
>
> 本文以项目中的 `LoginUserHolder` 为切入点，解释 ThreadLocal 的原理与使用场景，并对比 Spring Security 的 `SecurityContextHolder`。

## 一、ThreadLocal

### 1.1 是什么

`ThreadLocal` 给**每个线程**准备一份独立的变量副本。同一个 `ThreadLocal` 对象，在不同线程里 `get()` 到的值互不影响。

```java
private static final ThreadLocal<LoginUser> HOLDER = new ThreadLocal<>();

HOLDER.set(user1);          // 线程 A
HOLDER.get();               // 线程 A 拿到 user1

// 线程 B 里
HOLDER.get();               // null，看不到 A 的值
```

底层结构：

```text
Thread-1 ──► ThreadLocalMap
              └─ key: HOLDER(弱引用) ──► value: LoginUser(1)

Thread-2 ──► ThreadLocalMap
              └─ key: HOLDER(弱引用) ──► value: LoginUser(2)
```

每个 `Thread` 内部有一个 `ThreadLocalMap`，`ThreadLocal` 只是这张表的 key。数据实际挂在「线程」上，而不是挂在 `ThreadLocal` 对象上。

### 1.2 常用 API

```java
ThreadLocal<String> tl = new ThreadLocal<>();
tl.set("a");
tl.get();
tl.remove();                       // 必须清理

// 带默认值
ThreadLocal<String> withDefault = ThreadLocal.withInitial(() -> "default");

// 子线程继承父线程的值（仅创建线程那一刻复制一次）
InheritableThreadLocal<String> inherit = new InheritableThreadLocal<>();
```

### 1.3 典型使用场景

#### 场景一：非线程安全对象的线程私有化

`SimpleDateFormat` 是典型例子：

```java
private static final ThreadLocal<SimpleDateFormat> FORMATTER =
        ThreadLocal.withInitial(() -> new SimpleDateFormat("yyyy-MM-dd"));
```

比加锁性能好，比每次 `new` 省对象。

#### 场景二：隐式上下文传递（最常用）

请求级信息不需要一层层传参：

- 当前登录用户（项目中的 `LoginUserHolder`）
- 租户 ID（多租户系统）
- 链路追踪 traceId、日志 MDC 上下文
- 当前语言 `Locale`

#### 场景三：框架层面的资源绑定

- Spring 事务：`TransactionSynchronizationManager` 把数据库连接绑定到当前线程，保证同一事务使用同一个 Connection；
- MyBatis：`SqlSession` 与线程/事务绑定；
- Spring MVC：`RequestContextHolder` 保存当前 `HttpServletRequest`；
- Spring Security：`SecurityContextHolder` 保存当前认证信息。

### 1.4 为什么必须 remove

Tomcat 线程是复用的。如果只 `set` 不 `remove`：

```text
请求 1（用户 A）→ 线程 T 的 map 里留下 A
请求 2（用户 B）→ 复用线程 T，get() 可能读到 A   ← 越权风险
```

内存泄漏方面：`ThreadLocalMap` 的 key 是弱引用、value 是强引用。当 `ThreadLocal` 对象被回收后，key 变成 null，但 value 仍被线程持有，形成 `key=null` 的残留条目；线程池里的线程长期存活，这些 value 就一直无法回收。

规范写法：

```java
try {
    HOLDER.set(user);
    // 业务逻辑
} finally {
    HOLDER.remove();
}
```

在 Web 请求中，也可以像 `AuthenticationInterceptor` 一样，在 `afterCompletion` 统一清理。

### 1.5 ThreadLocal 解决不了的问题

- **异步/线程池**：`@Async`、`CompletableFuture`、手动 `new Thread` 都拿不到父线程的值。
  `InheritableThreadLocal` 只在**创建线程时**复制一次，线程池中的线程早已创建，因此无效。此类场景应使用阿里的 `TransmittableThreadLocal`（TTL），或在提交任务时显式传参。
- **不能替代同步**：ThreadLocal 是「以空间换安全」，每个线程持有各自副本；`synchronized` 是「以时间换安全」，让多个线程排队访问共享数据。两者解决的问题不同。

## 二、项目中的 LoginUserHolder

### 2.1 定义

```java
public class LoginUserHolder {

    private static final ThreadLocal<LoginUser> LOGIN_USER_HOLDER = new ThreadLocal<>();

    public static void setLoginUser(LoginUser loginUser) {
        LOGIN_USER_HOLDER.set(loginUser);
    }

    public static LoginUser getLoginUser() {
        return LOGIN_USER_HOLDER.get();
    }

    public static void clear() {
        LOGIN_USER_HOLDER.remove();
    }
}
```

### 2.2 完整调用链

#### 为什么用 ThreadLocal

Tomcat 的一个 HTTP 请求由**一个线程**从进入过滤器一直处理到返回响应，请求结束后线程才归还线程池。`LoginUserHolder` 正是利用这一点，把登录用户挂在这个线程的 `ThreadLocalMap` 上：

```text
请求 A（token → 用户 A）──► Tomcat 线程 T1 ──► ThreadLocalMap: { loginUser = A }
请求 B（token → 用户 B）──► Tomcat 线程 T2 ──► ThreadLocalMap: { loginUser = B }
```

这样做带来四个直接好处：

1. **不用改方法签名**。拦截器解析一次 token，Controller → Service → 更深层的代码都能通过 `LoginUserHolder.getLoginUser()` 直接拿到用户，不必在每个方法上增加 `Long userId` 或 `HttpServletRequest` 参数。
2. **请求之间天然隔离**。每个线程一份副本，A 的请求不可能读到 B 的用户信息（前提是及时 `remove`，见 2.3）。
3. **无需 Session、无需重复解析 token**。用户信息随请求生命周期存在，请求结束即释放，服务端保持无状态，方便水平扩展。
4. **与框架习惯一致**。Spring Security 的 `SecurityContextHolder`、Spring 事务的 `TransactionSynchronizationManager` 都是同一套思路，理解一个就能理解其余。

代价是它**依赖「一个请求一个线程」**：一旦切到异步线程或线程池，ThreadLocal 就取不到值；而且必须手动清理，否则线程复用会带来数据串用和内存泄漏。这两点正是 2.3 要强调的内容。

```java
// 1. 拦截器：解析 token，写入当前线程
public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
    String token = request.getHeader("access-token");
    LoginUser loginUser = JwtUtil.verify(token);
    LoginUserHolder.setLoginUser(loginUser);
    return true;
}

// 2. Controller / Service：直接获取，不用层层传参
LoginUser loginUser = LoginUserHolder.getLoginUser();
Long userId = loginUser.getUserId();

// 3. afterCompletion：请求结束清理
public void afterCompletion(...) {
    LoginUserHolder.clear();
}
```

对应代码：

- `web/web-admin/.../interceptor/AuthenticationInterceptor.java`：负责 set / clear；
- `web/web-admin/.../controller/login/LoginController.java` 的 `info()`：直接 `LoginUserHolder.getLoginUser().getUserId()`。

### 2.3 必须注意的点

1. **一定要 clear**。Tomcat 线程复用，只 set 不 remove 会导致请求间数据串用，属于越权风险。
2. **异步/子线程读不到**。需要在提交任务前取出 `LoginUser` 作为参数传递，或使用 TTL。
3. **被排除拦截的路径不能假设有值**。例如 `/admin/login/**` 被 exclude，方法里调用 `getLoginUser()` 会得到 `null`，直接解引用就是 NPE。
4. **不要先 set 再抛异常**。`preHandle` 中应「先校验、后 set」，否则 `afterCompletion` 可能不执行，线程上残留数据。
5. **它是普通静态工具类**，不受 Spring 管理；单元测试需手动 `set`，并在结束后 `clear`。

## 三、Spring Security 的 SecurityContextHolder

### 3.1 是什么

`SecurityContextHolder` 是 Spring Security 用 **ThreadLocal** 保存「当前请求安全上下文」的工具，思路与 `LoginUserHolder` 完全一致，只是保存的内容更完整：

```text
SecurityContextHolder
  └─ ThreadLocal<SecurityContext>
        └─ SecurityContext
              └─ Authentication          // 谁登录了、凭证、权限
                    ├─ principal          // UserDetails 或自定义用户对象
                    ├─ credentials        // 密码，通常认证后擦除
                    └─ authorities        // ROLE_ADMIN 等权限
```

### 3.2 作用

- **认证结果的请求内共享**：登录成功后把 `Authentication` 放入上下文，后续代码可直接获取当前用户；
- **授权判断的依据**：`@PreAuthorize("hasRole('ADMIN')")`、URL 级权限校验都从这里读取权限；
- **与过滤器链配合**：请求进入时由安全过滤器恢复/解析认证信息，请求结束时清理。

### 3.3 使用示例

```java
// 任意位置获取当前用户
Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
String username = authentication.getName();
Collection<? extends GrantedAuthority> roles = authentication.getAuthorities();

// Controller 中更简洁
@GetMapping("/me")
public UserInfo me(@AuthenticationPrincipal UserDetails user) {
    return userService.findByUsername(user.getUsername());
}

// 方法级权限
@PreAuthorize("hasRole('ADMIN')")
@DeleteMapping("/{id}")
public void delete(@PathVariable Long id) {
    // ...
}
```

### 3.4 三种策略

```java
SecurityContextHolder.setStrategyName(SecurityContextHolder.MODE_THREADLOCAL);            // 默认
SecurityContextHolder.setStrategyName(SecurityContextHolder.MODE_INHERITABLETHREADLOCAL); // 子线程继承
SecurityContextHolder.setStrategyName(SecurityContextHolder.MODE_GLOBAL);                 // 全局共享，几乎不用
```

绝大多数项目使用默认的 ThreadLocal 策略。异步场景使用 `DelegatingSecurityContextExecutor` 包装线程池，把上下文传递给子线程。

Spring Security 6（对应 Spring Boot 3）中，请求结束时的清理由 `SecurityContextHolderFilter` 负责，取代了旧版的 `SecurityContextPersistenceFilter`。

### 3.5 与 LoginUserHolder 的对比

| 维度 | LoginUserHolder（自研） | SecurityContextHolder |
|---|---|---|
| 存储 | `ThreadLocal<LoginUser>` | `ThreadLocal<SecurityContext>` |
| 写入 | 自定义拦截器解析 JWT | 安全过滤器链（表单登录、JWT 过滤器等） |
| 内容 | userId、username | principal、凭证、权限、认证状态 |
| 能力 | 仅标识「谁」 | 认证 + 授权 + 会话 + CSRF + 方法级安全 |
| 清理 | `afterCompletion` 手动 clear | 框架自动清理 |

结论：`LoginUserHolder` 是一个精简版 `SecurityContextHolder`。学习阶段自行实现有助于理解原理；真实项目需要角色权限、方法级鉴权、CSRF、OAuth2 等能力时，应直接使用 Spring Security。

## 四、两者的共同坑

1. **异步丢失上下文**：两者都基于 ThreadLocal，切换线程即丢失。
   解决方案：显式传参、`TransmittableThreadLocal`、Spring Security 的 `DelegatingSecurityContextExecutor`。
2. **忘记清理**：自研实现必须自行 `remove`；Spring Security 由框架在请求结束时清理，不要手动干预其生命周期。

## 五、一句话总结

ThreadLocal 是「线程私有变量」的机制；`LoginUserHolder` 和 `SecurityContextHolder` 都是它在「当前登录用户」场景下的应用。前者轻量、适合学习与简单鉴权，后者完整、适合生产级安全需求。
