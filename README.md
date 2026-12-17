# GogleNet 电商商城

> Spring Boot + Vue 前后端分离电商项目

## 简介
SpringBoot + Vue 前后端分离的电商商城：用户登录注册（JWT 鉴权）、商品展示与下单、数据库初始化脚本。

## 功能与内容
- 登录 / 注册（JWT）
- 商品与订单模块
- 前后端分离结构
- 数据库初始化脚本

## 技术栈
Spring Boot、MyBatis、JWT、Vue、MySQL

## 目录结构
```text
goglenet-mall/
├── backend/
├── frontend/
├── .gitignore
```

## 运行说明
后端使用 Maven 启动，前端 npm install && npm run serve；先执行 setup-database 脚本

## 备注
application.yml 中的数据库口令与 JWT 密钥已脱敏。
本仓库由本地项目整理后上传：已剔除 node_modules、虚拟环境、构建产物、模型权重、数据库等大文件，敏感配置（.env、API Key、口令）已移除或脱敏。
