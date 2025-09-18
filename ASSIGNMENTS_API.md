# Assignments API 使用说明

## 概述
Assignments API 提供了员工和快递订单分配管理功能，用于跟踪哪些员工负责处理哪些快递订单。

## 数据库表结构
```sql
CREATE TABLE assignments (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    employee_id BIGINT NOT NULL,
    courier_id BIGINT NOT NULL,
    assigned_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (employee_id) REFERENCES users(id),
    FOREIGN KEY (courier_id) REFERENCES courier_info(id)
);
```

## API 端点

### 1. 创建分配记录 (仅管理员)
- **POST** `/api/assignments`
- **权限**: 需要 ADMIN 角色
- **请求体**:
```json
{
    "employeeId": 1,
    "courierId": 2
}
```

### 2. 获取所有分配记录
- **GET** `/api/assignments`
- **权限**: 需要 USER 或 ADMIN 角色
- **响应**: 返回所有分配记录列表

### 3. 根据ID获取分配记录
- **GET** `/api/assignments/{id}`
- **权限**: 需要 USER 或 ADMIN 角色

### 4. 根据员工ID获取分配记录
- **GET** `/api/assignments/employee/{employeeId}`
- **权限**: 需要 USER 或 ADMIN 角色

### 5. 根据快递订单ID获取分配记录
- **GET** `/api/assignments/courier/{courierId}`
- **权限**: 需要 USER 或 ADMIN 角色

### 6. 根据时间范围获取分配记录
- **GET** `/api/assignments/search/date-range?startDate=2024-01-01T00:00:00&endDate=2024-12-31T23:59:59`
- **权限**: 需要 USER 或 ADMIN 角色

### 7. 获取员工在指定时间范围内的分配记录
- **GET** `/api/assignments/employee/{employeeId}/date-range?startDate=2024-01-01T00:00:00&endDate=2024-12-31T23:59:59`
- **权限**: 需要 USER 或 ADMIN 角色

### 8. 获取员工分配统计
- **GET** `/api/assignments/stats/employee/{employeeId}`
- **权限**: 需要 USER 或 ADMIN 角色
- **响应**:
```json
{
    "employeeId": 1,
    "employeeUsername": "admin",
    "totalAssignments": 10,
    "activeAssignments": 5,
    "completedAssignments": 5
}
```

### 9. 删除分配记录 (仅管理员)
- **DELETE** `/api/assignments/{id}`
- **权限**: 需要 ADMIN 角色

## 权限说明
- **USER**: 可以查看所有分配记录和统计信息
- **ADMIN**: 拥有所有权限，包括创建和删除分配记录

## 使用示例

### 1. 创建分配记录 (管理员)
```bash
curl -X POST http://localhost:8080/api/assignments \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{
    "employeeId": 1,
    "courierId": 2
  }'
```

### 2. 获取所有分配记录
```bash
curl -X GET http://localhost:8080/api/assignments \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

### 3. 获取特定员工的分配记录
```bash
curl -X GET http://localhost:8080/api/assignments/employee/1 \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

### 4. 获取员工分配统计
```bash
curl -X GET http://localhost:8080/api/assignments/stats/employee/1 \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

### 5. 按时间范围查询分配记录
```bash
curl -X GET "http://localhost:8080/api/assignments/search/date-range?startDate=2024-01-01T00:00:00&endDate=2024-01-31T23:59:59" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

## 响应格式
所有API响应都使用统一的JSON格式：

```json
{
    "id": 1,
    "employeeId": 1,
    "courierId": 2,
    "assignedAt": "2024-01-01T10:00:00",
    "employeeUsername": "admin",
    "courierTrackingNumber": "ABC123456789",
    "courierStatus": "已揽收"
}
```

## 业务逻辑
1. **唯一性约束**: 同一员工不能重复分配到同一个快递订单
2. **外键约束**: 员工ID和快递订单ID必须存在于对应的表中
3. **自动时间戳**: 分配时间自动设置为当前时间
4. **统计功能**: 提供员工工作量统计，包括总分配数、活跃分配数和已完成分配数

## 错误处理
- 400 Bad Request: 请求参数无效
- 401 Unauthorized: 未认证或token无效
- 403 Forbidden: 权限不足
- 404 Not Found: 分配记录、员工或快递订单不存在
- 409 Conflict: 重复分配（同一员工已分配到同一快递订单）
- 500 Internal Server Error: 服务器内部错误
