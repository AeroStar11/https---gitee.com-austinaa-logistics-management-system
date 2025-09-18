# Notifications API 使用说明

## 概述
Notifications API 提供了完整的通知管理功能，包括创建、查询、更新和删除通知。

## 数据库表结构
```sql
CREATE TABLE notifications (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title TEXT NULL,
    content LONGTEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
```

## API 端点

### 1. 创建通知 (仅管理员)
- **POST** `/api/notifications`
- **权限**: 需要 ADMIN 角色
- **请求体**:
```json
{
    "title": "系统维护通知",
    "content": "系统将于今晚22:00-24:00进行维护，期间可能影响服务使用。"
}
```

### 2. 获取所有通知
- **GET** `/api/notifications`
- **权限**: 需要 USER 或 ADMIN 角色
- **响应**: 返回所有通知列表

### 3. 根据ID获取通知
- **GET** `/api/notifications/{id}`
- **权限**: 需要 USER 或 ADMIN 角色

### 4. 更新通知 (仅管理员)
- **PUT** `/api/notifications/{id}`
- **权限**: 需要 ADMIN 角色
- **请求体**:
```json
{
    "title": "更新的标题",
    "content": "更新的内容"
}
```

### 5. 删除通知 (仅管理员)
- **DELETE** `/api/notifications/{id}`
- **权限**: 需要 ADMIN 角色

### 6. 搜索通知

#### 按标题搜索
- **GET** `/api/notifications/search/title?title=关键词`

#### 按内容搜索
- **GET** `/api/notifications/search/content?content=关键词`

#### 按关键词搜索 (标题或内容)
- **GET** `/api/notifications/search?keyword=关键词`

#### 按时间范围搜索
- **GET** `/api/notifications/search/date-range?startDate=2024-01-01T00:00:00&endDate=2024-12-31T23:59:59`

## 权限说明
- **USER**: 可以查看所有通知，但不能创建、更新或删除
- **ADMIN**: 拥有所有权限，包括创建、更新和删除通知

## 使用示例

### 1. 创建通知 (管理员)
```bash
curl -X POST http://localhost:8080/api/notifications \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{
    "title": "重要通知",
    "content": "请所有用户注意，系统将在明天进行升级。"
  }'
```

### 2. 获取所有通知
```bash
curl -X GET http://localhost:8080/api/notifications \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

### 3. 搜索通知
```bash
curl -X GET "http://localhost:8080/api/notifications/search?keyword=系统" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

## 响应格式
所有API响应都使用统一的JSON格式：

```json
{
    "id": 1,
    "title": "通知标题",
    "content": "通知内容",
    "createdAt": "2024-01-01T10:00:00",
    "updatedAt": "2024-01-01T10:00:00"
}
```

## 错误处理
- 400 Bad Request: 请求参数无效
- 401 Unauthorized: 未认证或token无效
- 403 Forbidden: 权限不足
- 404 Not Found: 通知不存在
- 500 Internal Server Error: 服务器内部错误
