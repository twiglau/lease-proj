# 登录管理

常见的认证方案，分别是基于 Session 的认证 和 基于 Token 的认证。

## 基于 Session

基于Session的认证流程

```text
         浏览器                                           SpringBoot
    1. 输入用户名，密码，并                         2. 校验用户名和密码。若合法，则创建一个Session对象，
       请求登录                                      并将登录用户的标识保存至Session对象中，最后响应
                                                    Session ID
    3. 将Session ID保存至浏览
       器的Cookie中                               5. 根据请求所携带的Cookie中的Session ID,获取Session
                                                    对象，若Session对象存在，则提取登录用户的信息，并提供
    4. 后续请求均携带上述Cookie                        响应。
```

- 特点
  >1. 登录状态信息保存在服务端内存中，若访问量增加，单台节点压力会较大
  >2. 随用户规模增大，若后天升级为集群，则需要解决集群中各服务器登录状态共享的问题


## 基于 Token

基于Token的认证流程


```text
         浏览器                                           SpringBoot
    1. 输入用户名，密码，并                         2. 校验用户名和密码。若合法，则生成Token,Token中通常会包含
                                                    登录用户的标识，然后Token会响应给客户端
    3. 将 Token 保存至浏览
       器的本地存储(LocalStorage)                  5. 验证Token,若Token有效，则从Token中提取用户信息，并提供
                                                    响应。
    4. 后续请求均携带上述Token                      
```


- 特点
  >1. 登录状态信息保存在客户端，服务器没有存储开销
  >2. 客户端发起的每个请求自身均携带登录状态，所以即使后台为集群，也不会面临登录状态共享的问题。


### Token详解

通常指JWT(JSON Web TOKEN). JWT是一种用于在网络应用之间传递信息的开放标准(RFC 7519). 它是一种经量级的，
自包含的安全传输方式，用于在两个实体之间传递信息，通常用于身份验证和信息传递。

JWT由三部分组成，通过 "." 进行分割，三部分分别是:
* header(头部)
* payload(负载)
* signature(签名)

```text
eyJhbGci0iJIUzI1NiIsInR5cCI6IkpXVCJ9.ey
JzdWI10iIxMjM0NTY30DkwIiwibmFtZSI6Ikpva
G4gRG91IiwiaWF0IjoxNTE2MjM5MDIyfQ.Sf1Kx
wRJSMeKKF2QT4fwpMeJf36P0k6yJV_adQssw5c
```

各部分的作用

**Header(头部)**

Header部分是由一个JSON对象经过 base64url编码得到的，这个JSON对象用于保存JWT的类型(typ),签名算法(alg) 等
元信息。

```json
{
  "alg": "HS256",
  "typ": "JWT"
}
```

**Payload(负载)**

也称为 Claims(声明)，也是由一个JSON对象经过 base64url 编码得到的，用于保存要传递的具体信息。JWT规范
定义了7个官方字段

- iss(issuer): 签发人
- exp(expiration time): 过期时间
- sub(subject): 主题
- aud(audience): 受众
- nbf(Not Before): 生效时间
- iat(Issued At): 签发时间
- jti(JWT ID): 编号

除此之外，还可以自定义任何字段，例如

```json
{
  "sub": "12332168987665578",
  "name": "lau",
  "iat": 1563456782
}
```

**Signature(签名)**

由头部，负载和密钥一起经过(header中指定的签名算法)计算得到的一个字符串，用于防止消息被篡改。









