#!/bin/bash
# Redorient Backend 构建和部署脚本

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

print_message "🚀 Redorient Backend 部署脚本"

# 检查工具
check_requirements() {
    if ! command -v docker &> /dev/null; then
        print_error "Docker 未安装"
        exit 1
    fi
    
    if ! command -v mvn &> /dev/null; then
        print_warning "Maven 未安装，将使用 Docker 内置 Maven"
    fi
}

check_requirements

# 显示菜单
echo ""
echo "请选择操作:"
echo "1) 构建后端镜像"
echo "2) 启动后端服务"
echo "3) 停止后端服务"
echo "4) 查看服务状态"
echo "5) 查看日志"
echo "6) 清理镜像"
read -p "请输入选项 (1-6): " choice

case $choice in
    1)
        print_message "构建后端镜像..."
        docker build -t redorient-be:latest .
        print_message "✅ 后端镜像构建完成"
        echo "📦 镜像名称: redorient-be:latest"
        ;;
    2)
        print_message "启动后端服务..."
        
        # 检查镜像是否存在
        if ! docker image inspect redorient-be:latest &>/dev/null; then
            print_warning "镜像不存在，先构建镜像..."
            docker build -t redorient-be:latest .
        fi
        
        # 启动容器
        docker run -d --name redorient-backend \
            -p 3002:3002 \
            --network host \
            redorient-be:latest
            
        sleep 5
        
        # 检查健康状态
        print_message "检查服务健康状态..."
        max_attempts=12
        attempt=0
        
        while [ $attempt -lt $max_attempts ]; do
            if curl -f http://localhost:3002/actuator/health &>/dev/null; then
                print_message "✅ 后端服务启动成功"
                echo "🌐 服务地址: http://localhost:3002"
                echo "🤖 MCP Server: http://localhost:3002/mcp"
                echo "🔍 API 接口: http://localhost:3002/api/search?keyword=hello"
                echo "💚 健康检查: http://localhost:3002/actuator/health"
                exit 0
            fi
            
            attempt=$((attempt + 1))
            print_warning "等待服务启动... ($attempt/$max_attempts)"
            sleep 5
        done
        
        print_error "服务启动超时，请检查日志"
        docker logs redorient-backend
        ;;
    3)
        print_message "停止后端服务..."
        docker stop redorient-backend 2>/dev/null || true
        docker rm redorient-backend 2>/dev/null || true
        print_message "✅ 后端服务已停止"
        ;;
    4)
        print_message "服务状态:"
        docker ps --filter "name=redorient-backend"
        
        echo ""
        print_message "镜像列表:"
        docker images | grep redorient-be
        ;;
    5)
        print_message "查看后端日志:"
        docker logs -f redorient-backend
        ;;
    6)
        print_warning "这将删除后端镜像!"
        read -p "确定要继续吗? (y/N): " confirm
        if [[ $confirm =~ ^[Yy]$ ]]; then
            print_message "停止并删除容器..."
            docker stop redorient-backend 2>/dev/null || true
            docker rm redorient-backend 2>/dev/null || true
            print_message "删除镜像..."
            docker rmi redorient-be:latest 2>/dev/null || true
            print_message "✅ 清理完成"
        else
            print_message "取消清理"
        fi
        ;;
    *)
        print_error "无效选择"
        exit 1
        ;;
esac