# ============================================
# 多阶段构建 — 英语训练系统管理后台
# ============================================

# ---- 阶段 1: 构建 ----
FROM node:22-alpine AS builder

WORKDIR /app

# 复制依赖文件并安装
COPY package.json ./
RUN npm install --registry=https://registry.npmmirror.com

# 复制源代码并构建
COPY . .
RUN npm run build

# ---- 阶段 2: 服务 ----
FROM nginx:alpine AS production

# 复制 Nginx 配置
COPY nginx.conf /etc/nginx/conf.d/default.conf

# 从构建阶段复制产物
COPY --from=builder /app/dist /usr/share/nginx/html

# 暴露端口
EXPOSE 80

# 启动 Nginx
CMD ["nginx", "-g", "daemon off;"]
