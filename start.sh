#!/bin/bash
# 校园二手交易平台 - 一键启动脚本
# 用法: chmod +x start.sh && ./start.sh

set -e

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
cd "$SCRIPT_DIR"

echo "======================================"
echo "  校园二手交易平台 - 一键启动"
echo "======================================"

# 1. 启动Docker基础设施
echo ""
echo "[1/4] 启动Docker基础设施 (MySQL + Redis + RabbitMQ)..."
if command -v docker-compose &> /dev/null; then
    docker-compose up -d
else
    docker compose up -d
fi

echo "等待服务就绪..."
sleep 8

# 检查服务状态
echo ""
echo "服务状态:"
docker-compose ps 2>/dev/null || docker compose ps

# 2. 等待MySQL完全就绪
echo ""
echo "[2/4] 等待MySQL就绪..."
for i in {1..30}; do
    if docker exec campus-trade-mysql mysqladmin ping -uroot -p123456 --silent 2>/dev/null; then
        echo "MySQL已就绪！"
        break
    fi
    echo "等待MySQL启动... ($i/30)"
    sleep 2
done

# 3. 启动后端
echo ""
echo "[3/4] 启动后端 (Spring Boot)..."
cd backend
if [ ! -f target/trade-1.0.0.jar ]; then
    echo "首次运行，正在编译（可能需要几分钟）..."
    mvn clean package -DskipTests -q
fi
nohup java -jar target/trade-1.0.0.jar > ../backend.log 2>&1 &
BACKEND_PID=$!
echo "后端已启动 (PID: $BACKEND_PID), 日志: backend.log"
cd ..

# 等待后端就绪
echo "等待后端启动..."
for i in {1..30}; do
    if curl -s http://localhost:8080/api/goods/list?page=1\&size=1 > /dev/null 2>&1; then
        echo "后端已就绪！"
        break
    fi
    sleep 2
done

# 4. 启动前端
echo ""
echo "[4/4] 启动前端 (Vue 3)..."
cd frontend
if [ ! -d node_modules ]; then
    echo "首次运行，安装依赖..."
    npm install
fi
nohup npm run dev -- --host 0.0.0.0 > ../frontend.log 2>&1 &
FRONTEND_PID=$!
echo "前端已启动 (PID: $FRONTEND_PID), 日志: frontend.log"
cd ..

echo ""
echo "======================================"
echo "  ✅ 全部启动完成！"
echo "======================================"
echo "  前端:     http://localhost:5173"
echo "  后端API:  http://localhost:8080"
echo "  RabbitMQ: http://localhost:15672 (guest/guest)"
echo ""
echo "  默认账号: admin / 123456"
echo "  测试用户: user1~user5 / 123456"
echo ""
echo "  查看日志:"
echo "    docker-compose logs -f     # 基础设施"
echo "    tail -f backend.log        # 后端"
echo "    tail -f frontend.log       # 前端"
echo ""
echo "  停止服务:"
echo "    kill $BACKEND_PID $FRONTEND_PID"
echo "    docker-compose down"
echo "======================================"
