# 校园二手交易平台 - Linux虚拟机Docker部署指南

## 技术栈版本

| 组件 | 版本 |
|------|------|
| Spring Boot | 3.3.5 |
| MyBatisPlus | 3.5.16 |
| MyBatis-Spring | 3.0.3 |
| Druid | 1.2.20 |
| jjwt | 0.12.3 |
| Hutool | 5.8.25 |
| JDK | 17 |
| MySQL | 8.0 |
| Redis | 7.0 |
| RabbitMQ | 3.12 |

## 环境架构
```
Windows宿主机 (192.168.x.x)
  └── Linux虚拟机 (如 VirtualBox, 网卡设为"桥接模式")
       ├── Docker 容器
       │   ├── MySQL 8.0      → 端口 3306
       │   ├── Redis 7.0      → 端口 6379
       │   └── RabbitMQ 3.12  → 端口 5672 (AMQP), 15672 (管理界面)
       ├── Spring Boot 后端   → 端口 8080
       └── Vue 前端 (Vite)    → 端口 5173
```

---

## 一、Linux虚拟机环境安装

### 1.1 虚拟机网络设置（重要！）
在VirtualBox/VMware中，将虚拟机网卡设置为 **"桥接模式"**，这样：
- 虚拟机有独立IP，Windows宿主机可以直接访问
- Docker容器端口映射到虚拟机IP

```bash
# 查看虚拟机IP（假设为 192.168.1.100）
ip addr show | grep inet
```

### 1.2 安装Docker（一键脚本）
```bash
# 官方一键安装
curl -fsSL https://get.docker.com | sudo bash

# 启动Docker并设置开机自启
sudo systemctl enable docker
sudo systemctl start docker

# 将当前用户加入docker组（免sudo）
sudo usermod -aG docker $USER
# 退出重新登录使其生效
exit
```

### 1.3 安装Docker Compose
```bash
sudo curl -L "https://github.com/docker/compose/releases/download/v2.24.0/docker-compose-$(uname -s)-$(uname -m)" -o /usr/local/bin/docker-compose
sudo chmod +x /usr/local/bin/docker-compose
docker-compose --version  # 验证
```

### 1.4 安装JDK 17 + Maven
```bash
# Ubuntu/Debian
sudo apt update
sudo apt install openjdk-17-jdk maven -y

# CentOS/RHEL
sudo yum install java-17-openjdk-devel maven -y

# 验证
java -version && mvn -version
```

### 1.5 安装Node.js 18
```bash
# Ubuntu/Debian
curl -fsSL https://deb.nodesource.com/setup_18.x | sudo bash -
sudo apt install nodejs -y

# CentOS/RHEL  
curl -fsSL https://rpm.nodesource.com/setup_18.x | sudo bash -
sudo yum install nodejs -y

# 验证
node -v && npm -v
```

---

## 二、传输项目到虚拟机

### 方式A：SCP传输（推荐，在Windows PowerShell中执行）
```powershell
# Windows上先打包（排除node_modules）
Set-Location "D:\课程\大三下\企业开发\大作业"
Compress-Archive -Path "campus-trade-platform" -DestinationPath "project.zip"

# 传输到虚拟机（替换为你的虚拟机IP和用户名）
scp project.zip user@192.168.1.100:~/
```

### 方式B：共享文件夹
VirtualBox设置 → 共享文件夹 → 添加 `D:\课程\大三下\企业开发\大作业`

### 在Linux虚拟机上解压
```bash
cd ~
unzip project.zip -d campus-trade
cd campus-trade/campus-trade-platform
```

---

## 三、配置调整（Linux环境适配）

### 3.1 后端配置已就绪
当前 `backend/src/main/resources/application.yml` 的配置**无需修改**：
- MySQL: `localhost:3306`（Docker端口映射到宿主机）
- Redis: `localhost:6379`
- RabbitMQ: `localhost:5672`

### 3.2 修复MySQL 8.0认证（Docker兼容性）
在 `sql/init-data.sql` 末尾添加：
```sql
ALTER USER 'root'@'%' IDENTIFIED WITH mysql_native_password BY '123456';
FLUSH PRIVILEGES;
```

---

## 四、启动基础设施（Docker Compose）

```bash
cd ~/campus-trade/campus-trade-platform

# 启动 MySQL + Redis + RabbitMQ
docker-compose up -d

# 查看启动状态
docker-compose ps

# 预期输出：
# NAME                    STATUS    PORTS
# campus-trade-mysql      running   0.0.0.0:3306->3306/tcp
# campus-trade-redis      running   0.0.0.0:6379->6379/tcp
# campus-trade-rabbitmq   running   0.0.0.0:5672->5672/tcp, 0.0.0.0:15672->15672/tcp
```

验证各服务：
```bash
# MySQL
docker exec campus-trade-mysql mysql -uroot -p123456 -e "SHOW DATABASES;"

# Redis
docker exec campus-trade-redis redis-cli PING
# 应返回: PONG

# RabbitMQ管理界面
# 浏览器访问: http://虚拟机IP:15672 （账号: guest/guest）
```

---

## 五、启动后端（Spring Boot）

```bash
cd ~/campus-trade/campus-trade-platform/backend

# 编译打包（首次较慢，需要下载Maven依赖）
mvn clean package -DskipTests

# 启动
java -jar target/trade-1.0.0.jar

# 或者直接用Maven运行（开发模式）
mvn spring-boot:run
```

验证后端：
```bash
# 测试API
curl http://localhost:8080/api/goods/list?page=1&size=5

# 测试登录
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"123456"}'
```

---

## 六、启动前端（Vue 3）

```bash
cd ~/campus-trade/campus-trade-platform/frontend

# 安装依赖（首次）
npm install

# 启动开发服务器
npm run dev
# 输出: Local: http://localhost:5173
```

### 前端访问后端配置
`vite.config.js` 中已配置代理，开发模式下 `/api` 请求会自动转发到 `localhost:8080`。

---

## 七、Windows宿主机访问

### 虚拟机网络为"桥接模式"
```
前端: http://虚拟机IP:5173
后端: http://虚拟机IP:8080
RabbitMQ管理: http://虚拟机IP:15672
```

### 虚拟机网络为"NAT模式"  
需要在VirtualBox中设置"端口转发"：
```
名称      协议    主机IP      主机端口    虚拟机端口
前端      TCP    127.0.0.1   5173        5173
后端      TCP    127.0.0.1   8080        8080
RabbitMQ  TCP    127.0.0.1   15672       15672
```
然后Windows上访问: `http://localhost:5173`

---

## 八、生产部署（可选）

```bash
# 后端生产运行（后台）
nohup java -jar backend/target/trade-1.0.0.jar > backend.log 2>&1 &

# 前端生产构建
cd frontend && npm run build
# 静态文件在 frontend/dist/，可用Nginx托管
```

---

## 九、一键启动脚本

创建 `start.sh`：
```bash
#!/bin/bash
echo "=== 启动基础设施 ==="
docker-compose up -d
sleep 10

echo "=== 启动后端 ==="
cd backend && nohup mvn spring-boot:run > ../backend.log 2>&1 &
cd ..

echo "=== 启动前端 ==="
cd frontend && npm run dev &
cd ..

echo "=== 全部启动完成 ==="
echo "前端: http://localhost:5173"
echo "后端: http://localhost:8080"
echo "RabbitMQ: http://localhost:15672 (guest/guest)"
```

```bash
chmod +x start.sh
./start.sh
```

---

## 十、常见问题

### MySQL启动失败（端口冲突）
```bash
# 查看端口占用
sudo netstat -tlnp | grep 3306
# 修改docker-compose.yml中的端口映射
```

### 前端npm install慢
```bash
npm config set registry https://registry.npmmirror.com
```

### 后端连接MySQL超时
```bash
# 检查MySQL是否就绪
docker logs campus-trade-mysql
# 等待MySQL完全启动后再启动后端
```

### 防火墙阻止
```bash
# CentOS
sudo firewall-cmd --add-port=8080/tcp --permanent
sudo firewall-cmd --add-port=5173/tcp --permanent
sudo firewall-cmd --reload

# Ubuntu
sudo ufw allow 8080
sudo ufw allow 5173
```
