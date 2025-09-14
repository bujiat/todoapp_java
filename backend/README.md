# Todo Application Backend

基于 Spring Boot 3.0 的 RESTful 待办事项管理 API，支持完整的 CRUD、状态切换、批量删除、分页、过滤、健康检查、Swagger 文档等功能。

## 技术栈

- **Java 17+**
- **Spring Boot 3.0**
- **Spring Data JPA**
- **MySQL 5.7+**
- **Lombok**
- **Swagger (springdoc-openapi)**
- **JUnit 5** (测试)
- **Mockito** (测试)
- **H2 Database** (测试)

## 功能特性

- ✅ 完整的 CRUD 操作
- ✅ 待办事项状态切换
- ✅ 批量删除已完成项
- ✅ 分页和过滤查询
- ✅ 跨域支持 (CORS)
- ✅ 统一异常处理
- ✅ API 文档 (Swagger)
- ✅ 单元测试和集成测试
- ✅ 参数验证
- ✅ 健康检查

## 快速开始

### 1. 环境要求

- Java 17+
- Maven 3.6+
- MySQL 5.7+

### 2. 数据库配置

确保 MySQL 服务正在运行，并创建数据库：

```sql
CREATE DATABASE todoapp CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 3. 配置数据库连接

编辑 `src/main/resources/application.yml` 文件，确保数据库连接信息正确：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/todoapp?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
    username: root
    password: root
```

### 4. 运行应用

```bash
# 编译项目
mvn clean compile

# 运行应用
mvn spring-boot:run
```

应用将在 `http://localhost:8000` 启动。

### 5. 访问 API 文档

启动应用后，访问以下地址查看 API 文档：

- Swagger UI: http://localhost:8000/swagger-ui.html
- API Docs: http://localhost:8000/api-docs

## API 接口

### 基础信息

- **基础URL**: `http://localhost:8000`
- **API前缀**: `/api/v1`
- **数据格式**: JSON
- **HTTP状态码**: 遵循RESTful规范

### 主要接口

| 方法 | 路径 | 描述 |
|------|------|------|
| GET | `/api/v1/todos` | 获取所有待办事项 |
| GET | `/api/v1/todos/{id}` | 根据ID获取待办事项 |
| POST | `/api/v1/todos` | 创建待办事项 |
| PUT | `/api/v1/todos/{id}` | 更新待办事项 |
| DELETE | `/api/v1/todos/{id}` | 删除待办事项 |
| PATCH | `/api/v1/todos/{id}/toggle` | 切换完成状态 |
| DELETE | `/api/v1/todos/completed` | 批量删除已完成项 |
| DELETE | `/api/v1/todos/all` | 清空所有待办事项 |
| GET | `/api/v1/todos/overdue` | 获取过期待办事项 |

### 请求示例

#### 创建待办事项

```bash
curl -X POST http://localhost:8000/api/v1/todos \
  -H "Content-Type: application/json" \
  -d '{
    "title": "学习Spring Boot",
    "description": "完成Spring Boot基础教程",
    "priority": 1,
    "dueDate": "2024-12-31T23:59:59"
  }'
```

#### 获取所有待办事项

```bash
curl -X GET "http://localhost:8000/api/v1/todos?completed=false&limit=10&offset=0"
```

#### 切换完成状态

```bash
curl -X PATCH http://localhost:8000/api/v1/todos/1/toggle
```

## 响应格式

所有 API 响应都遵循统一的格式：

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "title": "学习Spring Boot",
    "description": "完成Spring Boot基础教程",
    "completed": false,
    "priority": 1,
    "dueDate": "2024-12-31T23:59:59",
    "createdAt": "2024-01-01T10:00:00",
    "updatedAt": "2024-01-01T10:00:00"
  },
  "total": 1
}
```

## 测试

### 运行单元测试

```bash
mvn test
```

### 运行集成测试

```bash
mvn verify
```

### 测试覆盖率

```bash
mvn jacoco:report
```

## 项目结构

```
src/
├── main/
│   ├── java/com/todoapp/
│   │   ├── config/          # 配置类
│   │   ├── controller/      # REST控制器
│   │   ├── dto/            # 数据传输对象
│   │   ├── entity/         # 实体类
│   │   ├── exception/      # 异常处理
│   │   ├── repository/     # 数据访问层
│   │   ├── service/        # 业务逻辑层
│   │   └── TodoApplication.java
│   └── resources/
│       ├── db/             # 数据库脚本
│       └── application.yml # 配置文件
└── test/
    ├── java/com/todoapp/
    │   ├── controller/     # 控制器测试
    │   ├── service/        # 服务层测试
    │   └── TodoApplicationIntegrationTest.java
    └── resources/
        └── application-test.yml
```

## 部署

### 打包应用

```bash
mvn clean package
```

### 运行 JAR 文件

```bash
java -jar target/todoapp-backend-1.0.0.jar
```

### Docker 部署

```dockerfile
FROM openjdk:17-jdk-slim
COPY target/todoapp-backend-1.0.0.jar app.jar
EXPOSE 8000
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

## 开发指南

### 添加新的 API 接口

1. 在 `controller` 包中添加新的控制器
2. 在 `service` 包中实现业务逻辑
3. 在 `repository` 包中添加数据访问方法
4. 添加相应的测试用例

### 数据库迁移

1. 在 `src/main/resources/db/` 目录下添加 SQL 脚本
2. 更新 `application.yml` 中的初始化配置

## 常见问题

### Q: 如何修改数据库连接？

A: 编辑 `src/main/resources/application.yml` 文件中的 `spring.datasource` 配置。

### Q: 如何启用/禁用 Swagger 文档？

A: 在 `application.yml` 中配置 `springdoc` 相关属性。

### Q: 如何添加新的验证规则？

A: 在实体类或 DTO 类中使用 Jakarta Validation 注解。

## 贡献指南

1. Fork 项目
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 打开 Pull Request

## 许可证

本项目采用 MIT 许可证 - 查看 [LICENSE](LICENSE) 文件了解详情。

## 联系方式

- 项目链接: [https://github.com/your-username/todoapp-backend](https://github.com/your-username/todoapp-backend)
- 问题反馈: [https://github.com/your-username/todoapp-backend/issues](https://github.com/your-username/todoapp-backend/issues)
