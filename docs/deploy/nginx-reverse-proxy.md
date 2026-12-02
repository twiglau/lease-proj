# 反向代理案例

下面完成一个简单案例，使用 Nginx 作为反向代理。

使用 Nginx 反向代理其他网站，比如 `http://www.atguigu.com`。

## 1. 配置虚拟主机

创建 `/etc/nginx/conf.d/hello-proxy.conf` 文件：

```shell
vim /etc/nginx/conf.d/hello-proxy.conf
```

内容如下：

```nginx
server {
    listen          9090;
    server_name     192.168.10.102;

    location / {
        proxy_pass http://www.atguigu.com;
    }
}
```

## 2. 重新加载 Nginx 配置文件

```shell
systemctl reload nginx
```

## 3. 观察代理效果

使用浏览器访问 `http://192.168.10.102:9090`，观察响应结果。

> 注意：借助反向代理功能，Nginx 可以实现负载均衡等高级功能，此处不再展开。
