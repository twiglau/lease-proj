# 使用 systemctl 部署项目

## 1. 上传 jar 包

将后端项目的两个 jar 包上传到 server01 服务器的 `/opt/lease` 目录下，若目录不存在，自行创建即可。

## 2. 集成 Systemd

为方便项目的启动、停止或者重启，我们同样使用 Systemd 来管理后端服务的进程。

### 移动端集成 Systemd

创建 `lease-app.service` 文件：

```shell
vim /etc/systemd/system/lease-app.service
```

内容如下：

```ini
[Unit]
Description=lease-app
After=syslog.target

[Service]
User=root
ExecStart=/opt/jdk-17.0.8/bin/java -jar /opt/lease/web-app-1.0-SNAPSHOT.jar 1>/opt/lease/app.log 2>&1
SuccessExitStatus=143

[Install]
WantedBy=multi-user.target
```

### 后台管理系统集成 Systemd

创建 `lease-admin.service` 文件：

```shell
vim /etc/systemd/system/lease-admin.service
```

内容如下：

```ini
[Unit]
Description=lease-admin
After=syslog.target

[Service]
User=root
ExecStart=/opt/jdk-17.0.8/bin/java -jar /opt/lease/web-admin-1.0-SNAPSHOT.jar 1>/opt/lease/admin.log 2>&1
SuccessExitStatus=143

[Install]
WantedBy=multi-user.target
```

## 3. 启动项目

执行以下命令启动两个后端项目：

```shell
systemctl start lease-app
systemctl start lease-admin
```
