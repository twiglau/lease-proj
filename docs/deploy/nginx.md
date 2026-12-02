# nginx 概述

```shell
# 启动nginx
systemctl start nginx
# 查看nginx运行状态
systemctl status nginx
# 设置开机自启动
systemctl enable nginx
```

## 目录和文件

几个重要的目录或文件。

### 配置文件相关

- `/etc/nginx/`: 主要的Nginx配置文件目录；
- `/etc/nginx/nginx.conf`: Nginx的主配置文件，包含全局配置信息；

### 日志相关

- `/var/log/nginx/`: Nginx的日志文件目录，包括访问日志和错误日志；
- `var/log/nginx/access.log`: 访问日志，记录所有进入服务器的请求;
- `/var/log/nginx/error.log`: 错误日志，记录服务器处理过程中的错误信息；


### nginx.conf 

通过 `include /etc/nginx/conf.d/*.conf` 引入了`/etc/nignx/conf.d`目录下所有的 .conf 文件，
该目录下的配置文件结构如下：

```text
server {
    listen 80;
    server_name: localhost;
    
    location / {
        root /usr/share/nginx/html;
        index index.html;
    }
}
```


## nginx.conf 中配置说明

几个重要的配置参数

### main block

main block 位于配置文件的最外层，其包含了影响Nginx服务器整体行为的全局参数，例如：

* user: 定义 Nginx 工作进程的用户和用户组；
* worker_processes: 指定Nginx使用的工作进程数；
* error_log: 配置全局错误日志文件路径；

### events block

events block 位于 main block 中， 用于配置 Nginx 服务器的事件处理机制，主要配置Nginx如何处理客户端连接；

### http block

http block 位于 main block 中， 用于配置HTTP服务器相关功能。例如：

* access_log: 指定访问日志的路径；
* log_format: 指定访问日志的格式；

### server block

server block 位于 http block, 用于配置虚拟主机，一个Nginx 服务可包含多个虚拟主机，每个虚拟主机都可以独立的提供服务，因此
借助Nginx, 可以在一台服务器部署多个独立的网站。

每个虚拟主机使用一个 server block 进行配置，配置的内容包括：

* listen: 虚拟主机监听的端口号；
* server_name: 指定虚拟主机的域名或者IP;


### location block

location block 位于 server block, 用于配置请求的处理逻辑，一个 server block 中可以包含多个 location block,例如：

```text
server {
    listen 80;
    server_name www.ai.com;
    location /index {
         root /var/www/html;
    }
    location /api {
         proxy_pass http://backend-api;
    }
}
```