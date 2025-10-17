#!/bin/bash

# Redorient Backend Docker 启动脚本
# 由于网络问题无法拉取外部镜像，我们直接使用本地 Java 运行

set -e

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

print_message() {
    echo -e "${GREEN}[INFO]${NC} $1"
}

print_warning() {
    echo -e "${YELLOW}[WARN]${NC} $1"
}

print_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# 检查 Java 环境
check_java() {
    if ! command -v java &> /dev/null; then
        print_error "Java 未安装，请先安装 Java 17+"
        exit 1
    fi
    
    java_version=$(java -version 2>&1 | head -n1 | awk -F '"' '{print $2}')
    print_message "Java 版本: $java_version"
}

# 检查 JAR 文件
check_jar() {
    if [ ! -f "target/redorient-be-0.0.1-SNAPSHOT.jar" ]; then
        print_warning "JAR 文件不存在，正在构建..."
        mvn clean package -DskipTests
    fi
}

# 停止现有服务
stop_service() {
    print_message "停止现有服务..."
    pkill -f "redorient-be-0.0.1-SNAPSHOT.jar" 2>/dev/null || true
    sleep 2
}

# 启动服务
start_service() {
    print_message "启动 Redorient Backend 服务..."
    
    # 后台启动服务
    nohup java -jar target/redorient-be-0.0.1-SNAPSHOT.jar > logs/app.log 2>&1 &
    
    # 获取进程 ID
    APP_PID=$!
    echo $APP_PID > app.pid
    
    print_message "服务已启动，PID: $APP_PID"
    
    # 等待服务启动
    print_message "等待服务启动..."
    for i in {1..30}; do
        if curl -s http://localhost:3002/actuator/health > /dev/null 2>&1; then
            print_message "✅ 服务启动成功！"
            echo ""
            echo "🌐 服务地址: http://localhost:3002"
            echo "🤖 MCP Server: http://localhost:3002/mcp"
            echo "🔍 API 接口: http://localhost:3002/api/search?keyword=hello"
            echo "💚 健康检查: http://localhost:3002/actuator/health"
            echo "📄 日志文件: logs/app.log"
            echo ""
            return 0
        fi
        echo -n "."
        sleep 2
    done
    
    print_error "服务启动超时，请检查日志文件 logs/app.log"
    return 1
}

# 创建日志目录
mkdir -p logs

# 主逻辑
case "${1:-start}" in
    start)
        check_java
        check_jar
        stop_service
        start_service
        ;;
    stop)
        print_message "停止服务..."
        if [ -f app.pid ]; then
            PID=$(cat app.pid)
            kill $PID 2>/dev/null || true
            rm -f app.pid
            print_message "✅ 服务已停止"
        else
            print_warning "没有找到运行中的服务"
        fi
        ;;
    restart)
        $0 stop
        sleep 2
        $0 start
        ;;
    status)
        if [ -f app.pid ]; then
            PID=$(cat app.pid)
            if ps -p $PID > /dev/null 2>&1; then
                print_message "✅ 服务运行中，PID: $PID"
                echo "🌐 服务地址: http://localhost:3002"
                curl -s http://localhost:3002/actuator/health | head -1
            else
                print_warning "服务已停止（PID 文件存在但进程不存在）"
                rm -f app.pid
            fi
        else
            print_warning "服务未运行"
        fi
        ;;
    logs)
        print_message "显示服务日志..."
        if [ -f logs/app.log ]; then
            tail -f logs/app.log
        else
            print_error "日志文件不存在"
        fi
        ;;
    *)
        echo "用法: $0 {start|stop|restart|status|logs}"
        echo ""
        echo "命令说明:"
        echo "  start   - 启动服务"
        echo "  stop    - 停止服务"
        echo "  restart - 重启服务"
        echo "  status  - 查看服务状态"
        echo "  logs    - 查看服务日志"
        exit 1
        ;;
esac