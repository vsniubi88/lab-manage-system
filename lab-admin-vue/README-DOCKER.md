# Docker 运行指南

## 方案1：使用 Docker Desktop 手动操作（推荐）

1. **打开 Docker Desktop**
   - 确保 Docker Desktop 正在运行

2. **拉取 Node.js 镜像**
   在 PowerShell 中运行：
   ```bash
   docker pull node:18-alpine
   ```
   如果失败，尝试配置 Docker 镜像加速器：
   - 打开 Docker Desktop → Settings → Docker Engine
   - 添加以下配置：
   ```json
   {
     "registry-mirrors": [
       "https://docker.mirrors.ustc.edu.cn",
       "https://hub-mirror.c.163.com"
     ]
   }
   ```
   - 点击 "Apply & Restart"

3. **运行项目**
   ```bash
   cd lab-admin-vue
   docker run -it --rm -v ${PWD}:/app -w /app -p 5173:5173 node:18-alpine sh
   ```
   进入容器后运行：
   ```bash
   npm install
   npm run dev -- --host 0.0.0.0
   ```

## 方案2：使用 WSL2 + Node.js

1. **启用 WSL2**
   ```powershell
   wsl --install
   ```

2. **在 WSL2 中安装 Node.js**
   ```bash
   curl -fsSL https://deb.nodesource.com/setup_18.x | sudo -E bash -
   sudo apt-get install -y nodejs
   ```

3. **运行项目**
   ```bash
   cd /mnt/f/project/lab-manage/lab-admin-vue
   npm install
   npm run dev
   ```

## 方案3：使用在线开发环境

访问以下任一平台，导入项目：
- StackBlitz: https://stackblitz.com/
- CodeSandbox: https://codesandbox.io/
- Replit: https://replit.com/

## 方案4：直接安装 Node.js（最简单）

1. 访问 https://nodejs.org/
2. 下载并安装 LTS 版本
3. 重启终端，运行：
   ```bash
   cd lab-admin-vue
   npm install
   npm run dev
   ```

## 访问应用

启动成功后，在浏览器访问：
- http://localhost:5173

## 常见问题

**Q: Docker 连接失败怎么办？**
A: 配置 Docker 镜像加速器，或使用方案4直接安装 Node.js

**Q: 端口 5173 被占用？**
A: 修改 vite.config.js 中的端口配置

**Q: 如何停止 Docker 容器？**
A: 按 Ctrl+C 或运行 `docker-compose down`