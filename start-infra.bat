chcp 65001
@echo off
echo === 1. 配置国内镜像加速器 ===
echo {"registry-mirrors":["https://dockerproxy.com","https://docker.mirrors.ustc.edu.cn","https://hub-mirror.c.163.com"]} > "%USERPROFILE%\.docker\daemon.json"
echo 已写入加速器配置，正在重启 Docker...
taskkill /f /im "Docker Desktop.exe" >nul 2>&1
start "" "C:\Program Files\Docker\Docker\Docker Desktop.exe"
timeout /t 15 /nobreak >nul

echo === 2. 拉取镜像 ===
docker pull rabbitmq:3-management
docker pull mongo:latest

echo === 3. 启动容器 ===
docker run -d --name rabbitmq -p 5672:5672 -p 15672:15672 rabbitmq:3-management
docker run -d --name mongo   -p 27017:27017 mongo:latest

echo === 完成 ===
echo RabbitMQ UI: http://localhost:15672  (guest/guest)
echo MongoDB   : mongodb://localhost:27017
pause