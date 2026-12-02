# 静态资源服务器案例

前端项目hello-nginx, 其中只包含html,css,等静态资源，将其部署到服务器上；

## 解压到 /usr/share/nginx/html 中

```shell
unzip hello-nginx.zip -d /usr/share/nginx/html
```

最终路径结构

```text
/usr
└── share
    └── nginx
        └── html
            └── hello-nginx
                ├── css
                │   └── style.css
                ├── images
                │   └── img.png
                └── index.html
```


## 配置Nginx虚拟主机

虚拟主机的配置应位于 /etc/nginx/nginx.conf 的 `server block` 中， 由于 /etc/nginx/nginx.conf
的 http block 中引入了 /etc/nginx/conf.d/*.conf. 所以虚拟主机在 /etc/nginx/conf.d 目录下的任意 .conf
文件配置即可

- 创建 `/etc/nginx/conf.d/hello-nginx.conf` 文件

```text
server {
     listen 8080;
     server_name 192.168.10.102;
     location /hello-nginx {
          root  /usr/share/nginx/html;
          index index.html;
     }
}
```

- 重新加载Nginx的配置文件

```shell
systemctl reload nginx 
```


## 解析Nginx处理请求的逻辑

### 匹配 server

由于 Nginx 中可存在多个虚拟主机的配置，故接收到一个请求后，Nginx 首先要确定请求交给哪个虚拟主机进行处理。这很显然是
根据 `server_name` 和 `listen` 进行判断的。例如上述的请求路径 `http://192.168.10.102:8080/hello-nginx`，就会匹配到以下的虚拟主机

```nginx
server {
     listen         8080;
     server_name    192.168.10.102;
     ......
}
```

### 匹配 location

由于一个 server block 中可能包含多个 location block，故 Nginx 在完成 server 匹配后，还要匹配 location，location 的匹配是
根据请求路径进行判断的。例如以下写法 location 关键字后边的 `/hello-nginx` 就是匹配规则，它表达的含义是匹配
以 `/hello-nginx` 为前缀的请求，例如上述的 `http://192.168.10.102:8080/hello-nginx` 请求就会匹配到该 location，而
`http://192.168.10.102:8080/nginx` 则不会。

```nginx
location /hello-nginx {
     ......
}
```

### 定位文件

完成 location 的匹配后，Nginx 会以 location block 中的 `root` 作为根目录，然后查找请求路径对应的资源，例如以下配置

```nginx
location /hello-nginx {
     root   /usr/share/nginx/html;
     index index.html;
}
```

当请求 http://192.168.10.102:8080/hello-nginx时， Nginx会在 /usr/share/nginx/html/hello-nginx 路径中
查找资源，由于该路径为目录（而非文件），故Nginx会在该目录下寻找 index, 也就是上述配置的 index.html. 然后将 index.html
响应给客户端。

## 部署前端项目

### 1. 上传 dist 文件

将 rentHouseH5 项目编译得到 dist 文件上传至 server02 服务器的 `/usr/share/nginx/html/app` 目录下。

最终的目录结构为：

```text
/usr
└── share
    └── nginx
        └── html
            └── app
                ├── static
                ├── index.html
                └── ...
```

### 2. 编辑 Nginx 配置文件

创建 `/etc/nginx/conf.d/app.conf` 文件：

```shell
vim /etc/nginx/conf.d/app.conf
```

内容如下：

```nginx
server {
    listen       80;
    server_name  lease.atguigu.com;

    location / {
        root   /usr/share/nginx/html/app;
        index  index.html;
    }

    location /app {
        proxy_pass http://192.168.10.101:8081;
    }
}
```

### 3. 重新加载 Nginx 配置文件

执行以下命令重新加载配置文件：

```shell
systemctl reload nginx
```

