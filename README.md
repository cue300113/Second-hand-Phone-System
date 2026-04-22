# 二手手机回收系统（Vue3 + Spring Boot，无数据库）

## 功能
- 手机型号列表（内存预置）
- 估价：根据成色、电池、屏幕、开机情况计算
- 回收下单：提交联系人信息并生成订单
- 订单管理：查看订单并更新状态

## 技术栈
- 前端：Vue3 + Vite
- 后端：Spring Boot 3
- 存储：Java 内存集合（无数据库）

## 启动方式

### 1) 启动后端
```bash
cd backend
mvn spring-boot:run
```
后端默认端口：`8080`

### 2) 启动前端
```bash
cd frontend
npm install
npm run dev
```
前端默认地址：`http://localhost:5173`

## 接口概览
- `GET /api/phones`：手机列表
- `POST /api/evaluations`：估价
- `GET /api/orders`：订单列表
- `POST /api/orders`：创建订单
- `PATCH /api/orders/{orderId}/status`：更新状态
