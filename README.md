# 万阙星语（Countless_Star_Whispers）

## 项目概述

这是一个基于 **Spring Boot 3** + **Vue 3** 的大模型会话平台，支持多角色对话、流式响应、会话管理等功能。系统采用前后端分离架构，提供完整的 RESTful API 和 SSE 流式接口，实现了类似微信的聊天界面和丰富的角色管理功能。

**核心特性**：
- 🎭 完整的角色档案系统（30+字段）
- 💬 实时流式对话（SSE技术）
- 👤 用户资料管理和头像上传
- 🎨 主题自定义（背景图、透明度、主题色）
- 📝 消息格式化处理（Markdown转换）
- 🔐 Sa-Token权限认证
- 📱 响应式设计，类微信界面

## 技术栈

### 后端
- **Spring Boot 3.2.0** - 快速开发框架
- **MyBatis-Plus 3.5.4** - ORM框架
- **MySQL 8** - 关系数据库
- **Redis** - 缓存和会话存储
- **Sa-Token 1.37.0** - 权限认证框架
- **OkHttp 4.11.0** - HTTP客户端
- **Swagger/OpenAPI** - API文档

### 前端
- **Vue 3** - 渐进式JavaScript框架
- **Vite** - 下一代前端构建工具
- **Pinia** - Vue状态管理
- **Vue Router** - 路由管理
- **Axios** - HTTP客户端
- **Naive UI** - Vue 3组件库

## 项目结构

```
Large_Model_Conversation_Platform/
├── backend/                                # 后端项目
│   ├── src/main/java/com/llm/chat/
│   ├── Application.java                    # 主应用程序入口
│   ├── config/                             # 配置类
│   │   ├── SaTokenConfig.java             # Sa-Token权限配置
│   │   ├── SwaggerConfig.java             # Swagger API文档配置
│   │   ├── CorsConfig.java                # CORS跨域配置
│   │   ├── SecurityConfig.java            # 安全配置（密码编码器）
│   │   └── GlobalExceptionHandler.java    # 全局异常处理
│   ├── entity/                             # 数据库实体类
│   │   ├── User.java                      # 用户实体
│   │   ├── ChatRole.java                  # 角色实体
│   │   ├── ChatSession.java               # 会话实体
│   │   ├── ChatMessage.java               # 消息实体
│   │   ├── UserAvatarHistory.java         # 头像历史记录
│   │   └── ChatRoleHistory.java           # 角色操作历史
│   ├── mapper/                             # MyBatis-Plus数据访问层
│   │   ├── UserMapper.java
│   │   ├── ChatRoleMapper.java
│   │   ├── ChatSessionMapper.java
│   │   ├── ChatMessageMapper.java
│   │   ├── UserAvatarHistoryMapper.java
│   │   └── ChatRoleHistoryMapper.java
│   ├── service/                            # 业务逻辑层
│   │   ├── IUserService.java              # 用户服务接口
│   │   ├── UserServiceImpl.java           # 用户服务实现
│   │   ├── IChatRoleService.java          # 角色服务接口
│   │   ├── ChatRoleServiceImpl.java       # 角色服务实现
│   │   ├── IChatSessionService.java       # 会话服务接口
│   │   ├── ChatSessionServiceImpl.java    # 会话服务实现
│   │   ├── IChatMessageService.java       # 消息服务接口
│   │   └── ChatMessageServiceImpl.java    # 消息服务实现
│   ├── controller/                         # 控制层（RESTful API）
│   │   ├── AuthController.java            # 用户认证接口
│   │   ├── ChatRoleController.java        # 角色管理接口
│   │   ├── ChatSessionController.java     # 会话管理接口
│   │   └── ChatMessageController.java     # 消息和聊天接口
│   ├── dto/                                # 数据传输对象
│   │   ├── ApiResponse.java               # 统一API响应格式
│   │   ├── LoginRequest.java              # 登录请求
│   │   ├── LoginResponse.java             # 登录响应
│   │   ├── RegisterRequest.java           # 注册请求
│   │   ├── ChatMessageRequest.java        # 消息请求
│   │   ├── ChatMessageResponse.java       # 消息响应
│   │   └── RoleWithTimeDTO.java           # 角色带时间信息DTO
│   ├── exception/                          # 异常处理
│   │   └── BusinessException.java         # 业务异常类
│   ├── llm/                                # 大模型API封装
│   │   ├── LLMClient.java                 # LLM客户端（支持同步、流式调用）
│   │   ├── LLMRequest.java                # LLM请求对象
│   │   └── LLMResponse.java               # LLM响应对象
│   │   └── util/                               # 工具类（预留）
│   ├── src/main/resources/
│   │   └── application.yml                    # 应用配置
│   └── pom.xml                                # Maven配置
│
├── fronted/                                # 前端项目
│   ├── src/
│   │   ├── views/                          # 页面组件
│   │   │   ├── Login.vue                   # 登录页面
│   │   │   ├── Register.vue                # 注册页面
│   │   │   └── Chat.vue                    # 聊天主界面
│   │   ├── stores/                         # Pinia状态管理
│   │   │   ├── user.js                     # 用户状态
│   │   │   └── chat.js                     # 聊天状态
│   │   ├── router/                         # 路由配置
│   │   │   └── index.js                    # 路由定义
│   │   ├── utils/                          # 工具函数
│   │   │   └── request.js                  # Axios封装
│   │   ├── assets/                         # 静态资源
│   │   ├── App.vue                         # 根组件
│   │   └── main.js                         # 入口文件
│   ├── public/
│   │   └── default-avatar.svg              # 默认头像
│   ├── index.html                          # HTML模板
│   ├── vite.config.js                      # Vite配置
│   └── package.json                        # 依赖配置
│
├── ddatabase/                              # 数据库脚本
│   └── Large_Model_Conversation_Platform.sql
│
├── upload/                                 # 文件上传目录
│   └── img/
│       └── avater_img/                     # 头像存储
│
└── README.md                               # 项目说明
```

## 核心功能

### 1. 用户系统
- ✅ 用户注册、登录、登出
- ✅ 用户资料编辑（昵称、头像、个性签名、生日、性别、地区等）
- ✅ 头像上传（支持JPG、PNG、GIF、WEBP，最大20MB）
- ✅ 用户信息下拉框（鼠标悬停显示详细信息）
- ✅ 头像历史记录

### 2. 角色系统
- ✅ 公开角色和私有角色
- ✅ 完整的角色档案（30+字段）
  - 基本信息：姓名、别名、性别、年龄、生日、身高、职业、声线来源
  - 外观设定：外貌描述、代表色、象征动物
  - 性格设定：性格特点、语气风格
  - 世界观设定：背景故事、活动地点
  - 能力设定：技能、饮食偏好
  - 好感度系统：5个阶段（初始、友好、心动、热恋、满羁绊）
  - AI配置：系统提示词
- ✅ 角色创建和编辑（数据回显）
- ✅ 角色头像上传
- ✅ 角色信息下拉框（鼠标悬停显示角色详情）
- ✅ 角色列表排序（按最新会话时间）
- ✅ 角色搜索功能

### 3. 会话管理
- ✅ 多会话支持
- ✅ 自动创建会话
- ✅ 会话列表显示最新消息预览
- ✅ 会话时间显示（智能格式化）
- ✅ 会话存档功能
- ✅ 会话删除功能

### 4. 消息系统
- ✅ 实时流式对话（SSE）
- ✅ 消息历史记录
- ✅ 消息时间显示
- ✅ 打字动画效果
- ✅ 消息自动滚动
- ✅ 消息删除功能
- ✅ 支持多行输入（Enter发送，Shift+Enter换行）
- ✅ **消息格式化处理**：
  - 自动将 `*` 和 `**` 转换为 `（）`（成对替换）
  - 移除空行（连续换行符）
  - 前端实时处理，保持流式体验
  - 数据库保存原始内容（带 `*`）
  - 历史消息加载时自动格式化

### 5. 界面特性
- ✅ 类微信聊天界面
- ✅ 响应式设计
- ✅ 头像悬停显示详细信息（1秒延迟）
- ✅ 平滑动画效果
- ✅ 错误处理和加载状态
- ✅ 默认头像支持
- ✅ **主题自定义系统**：
  - 全局背景图上传和透明度调节
  - 主题色自定义（应用到按钮、链接等）
  - 输入框透明度调节
  - AI消息框透明度调节
  - 用户消息框透明度调节
  - 实时预览效果
  - 设置持久化保存

## 快速开始

### 前置条件

1. **Java 17+**
2. **Maven 3.6+**
3. **Node.js 16+**
4. **MySQL 8.0+**
5. **Redis 6.0+**

### 1. 数据库初始化

在MySQL中执行数据库脚本：

```bash
mysql -u root -p < ddatabase/Large_Model_Conversation_Platform.sql
```

### 2. 后端配置

修改 `backend/src/main/resources/application.yml`：

```yaml
server:
  port: 8088  # 后端服务端口

spring:
  datasource:
    url: jdbc:mysql://[YOUR_HOST]:3306/Large_Model_Conversation_Platform?useUnicode=true&characterEncoding=utf-8&useSSL=false&serverTimezone=Asia/Shanghai
    username: root
    password: YOUR_PASSWORD
    driver-class-name: com.mysql.cj.jdbc.Driver
  
  data:
    redis:
      host: [YOUR_REDIS_HOST]
      port: 6379
      password:  # 如果有密码请填写
      timeout: 10000ms

mybatis-plus:
  type-aliases-package: com.llm.chat.entity
  configuration:
    map-underscore-to-camel-case: true

sa-token:
  token-name: token  # Token名称（前端请求头使用）
  token-value-type: uuid
  timeout: 86400  # Token有效期（秒）24小时
  active-timeout: 1800  # 活跃超时（秒）30分钟
  allow-concurrent-login: false  # 不允许同时登录
  is-read-header: true  # 从请求头读取token
  not-login-redirect: false  # 未登录不重定向

llm:
  base-url: https://api.ppinfra.com/openai  # LLM API地址
  api-key: YOUR_API_KEY  # 替换为您的API密钥
  model: qwen/qwen3-vl-235b-a22b-instruct  # 使用的模型
  timeout: 60  # 请求超时（秒）

logging:
  level:
    root: INFO
    com.llm.chat: DEBUG  # 开发时可设为DEBUG

spring:
  servlet:
    multipart:
      enabled: true
      max-file-size: 20MB  # 文件上传大小限制
      max-request-size: 25MB
```

### 3. 前端配置

修改 `fronted/vite.config.js`（如需修改后端地址）：

```javascript
export default defineConfig({
  server: {
    port: 3000,  // 前端端口
    proxy: {
      '/api': {
        target: 'http://localhost:8088',  // 后端地址
        changeOrigin: true
      },
      '/img': {
        target: 'http://localhost:8088',  // 图片资源代理
        changeOrigin: true
      }
    }
  }
})
```

### 4. 启动后端

```bash
cd backend
mvn spring-boot:run
```

或使用IDE直接运行 `Application.java`

后端启动成功后访问：
- **Swagger UI**: http://localhost:8088/swagger-ui.html
- **API文档**: http://localhost:8088/v3/api-docs

### 5. 启动前端

```bash
cd fronted
npm install
npm run dev
```

前端启动成功后访问：http://localhost:3000

### 6. 默认账号

系统没有默认账号，请先注册新用户。

## API 接口概览

### 1. 认证模块 `/api/auth`

| 方法 | 路由 | 描述 | 认证 |
|------|------|------|------|
| POST | `/register` | 用户注册 | 否 |
| POST | `/login` | 用户登录 | 否 |
| POST | `/logout` | 用户登出 | 是 |
| GET | `/me` | 获取当前用户信息 | 是 |
| PUT | `/me` | 更新用户信息 | 是 |
| POST | `/avatar` | 更新用户头像 | 是 |

**用户信息字段**：
- username（用户名，唯一，不可修改）
- email（邮箱）
- displayName（显示昵称）
- currentAvatarUrl（头像URL）
- bio（个性签名）
- birthday（生日）
- gender（性别：0=保密，1=男，2=女）
- country（国家）
- province（省份/州）
- region（城市/地区）

### 2. 角色模块 `/api/roles`

| 方法 | 路由 | 描述 | 认证 |
|------|------|------|------|
| GET | `/public` | 获取所有公开角色 | 否 |
| GET | `/public/with-time` | 获取所有公开角色（带时间和最新消息） | 是 |
| GET | `/{roleId}` | 获取角色详情 | 是 |
| GET | `/user/my-roles` | 获取我的角色 | 是 |
| POST | `/` | 创建角色（自动创建会话） | 是 |
| PUT | `/{roleId}` | 更新角色 | 是 |
| DELETE | `/{roleId}` | 删除角色 | 是 |

**角色字段**（完整档案）：
- 基本信息：name（名称）、alias（别名）、gender（性别）、age（年龄）、birthday（生日）、heightCm（身高）、avatarUrl（头像）、occupation（职业）、voiceActor（声线来源）
- 外观设定：appearance（外貌描述）、representColor（代表色）、representAnimal（象征动物）
- 性格设定：personality（性格特点）、toneStyle（语气风格）
- 世界观：worldview（世界观与地点）、backgroundStory（背景故事）
- 能力：skills（技能与能力）、preferences（饮食偏好）
- 好感度：affinityInitial（初始）、affinityFriendly（友好）、affinityRomantic（心动）、affinityLove（热恋）、affinityMax（满羁绊）
- AI配置：systemPrompt（系统提示词）

### 3. 会话模块 `/api/sessions`

| 方法 | 路由 | 描述 | 认证 |
|------|------|------|------|
| POST | `/` | 创建会话 | 是 |
| GET | `/{sessionId}` | 获取会话详情 | 是 |
| GET | `/` | 获取我的会话列表 | 是 |
| GET | `/role/{roleId}/latest` | 获取角色的最新会话 | 是 |
| PUT | `/{sessionId}` | 更新会话 | 是 |
| POST | `/{sessionId}/archive` | 存档会话 | 是 |
| DELETE | `/{sessionId}` | 删除会话 | 是 |

### 4. 消息模块 `/api/messages`

| 方法 | 路由 | 描述 | 认证 |
|------|------|------|------|
| GET | `/session/{sessionId}` | 获取会话消息列表（分页） | 是 |
| POST | `/send` | 发送消息（同步，返回完整响应） | 是 |
| GET | `/send-stream` | 流式发送消息（SSE，实时返回） | 特殊* |
| DELETE | `/{messageId}` | 删除消息 | 是 |

**注意**：`/send-stream` 接口使用 SSE（Server-Sent Events）技术，由于 EventSource 不支持自定义请求头，token 通过 URL 参数传递：
```
GET /api/messages/send-stream?sessionId=1&content=你好&token=xxx
```

## 认证方式

本项目使用 **Sa-Token** 进行权限认证，所有需要认证的API请求需在请求头中添加Token：

```
token: {your_token_value}
```

**注意**：
- Token 名称为 `token`（不是 `Authorization`）
- Token 通过登录接口 `/api/auth/login` 获取
- Token 默认有效期 24 小时
- 活跃超时 30 分钟（30分钟无操作自动过期）
- 不允许同一账号同时登录

**登录响应示例**：
```json
{
  "code": 0,
  "message": "登录成功",
  "data": {
    "token": "uuid-token-value",
    "userId": 1,
    "username": "admin",
    "displayName": "管理员",
    "currentAvatarUrl": "https://...",
    "bio": "个性签名",
    "birthday": "1990-01-01",
    "gender": 1,
    "country": "中国",
    "province": "广东省",
    "region": "深圳市"
  },
  "timestamp": 1702468800000
}
```

## LLM 调用流程

### 同步调用（`/api/messages/send`）

1. 用户发送消息到会话
2. 保存用户消息到数据库
3. 获取该角色的系统提示词（systemPrompt）
4. 获取该会话的历史消息作为上下文
5. 将系统提示词 + 历史消息 + 用户消息组合发送给LLM API
6. 等待LLM完整响应
7. 保存AI回复到数据库
8. 返回完整AI回复给前端

### 流式调用（`/api/messages/send-stream`）

1. 用户通过 SSE 连接发送消息
2. 保存用户消息到数据库
3. 获取角色系统提示词和历史消息
4. 调用LLM流式API
5. **实时推送**每个数据块到前端（通过SSE）
6. 流式响应完成后保存完整AI回复到数据库
7. 发送完成信号并关闭SSE连接

**SSE 事件类型**：
- `data`: 数据块（AI回复的每个片段）
- `done`: 完成信号
- `error`: 错误信息

**前端接收示例**：
```javascript
const eventSource = new EventSource(`/api/messages/send-stream?sessionId=1&content=你好&token=${token}`)

eventSource.onmessage = (event) => {
  const eventId = event.lastEventId || 'message'
  const data = event.data
  
  if (eventId === 'data') {
    // 接收数据块，逐步显示
    aiMessage.content += data
  } else if (eventId === 'done') {
    // 完成
    eventSource.close()
  } else if (eventId === 'error') {
    // 错误处理
    console.error(data)
    eventSource.close()
  }
}
```

## 文件上传说明

### 头像上传

- **接口**: `POST /api/upload/avatar`
- **支持格式**: JPG、PNG、GIF、WEBP
- **大小限制**: 20MB
- **存储路径**: `upload/img/avater_img/`
- **访问路径**: `/img/avater_img/xxx.jpg`（通过Vite代理）
- **用途**: 用户头像、角色头像

### 背景图上传

- **接口**: `POST /api/upload/background`
- **支持格式**: JPG、PNG、GIF、WEBP
- **大小限制**: 20MB
- **存储路径**: `upload/img/Background_img/`
- **访问路径**: `/img/Background_img/xxx.jpg`（通过Vite代理）
- **用途**: 全局背景图（应用于除登录页外的所有页面）

### 静态资源映射

后端配置了静态资源映射：
- `/img/**` → `upload/img/`

前端通过Vite代理访问：
- `http://localhost:3000/img/avater_img/xxx.jpg` → `http://localhost:8088/img/avater_img/xxx.jpg`

## 部署说明

### 后端部署

```bash
cd backend
mvn clean package
java -jar target/large-model-conversation-platform-1.0.0.jar
```

### 前端部署

```bash
cd fronted
npm run build
```

构建产物在 `fronted/dist/` 目录，可部署到Nginx或其他Web服务器。

**Nginx配置示例**：

```nginx
server {
    listen 80;
    server_name your-domain.com;
    
    # 前端静态文件
    location / {
        root /path/to/fronted/dist;
        try_files $uri $uri/ /index.html;
    }
    
    # 后端API代理
    location /api/ {
        proxy_pass http://localhost:8088;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }
    
    # 图片资源代理
    location /img/ {
        proxy_pass http://localhost:8088;
    }
}
```

## 错误处理规范

### 统一错误码

本项目使用 **HTTP 标准状态码** 作为错误码：

| Code | 说明 | 使用场景 |
|------|------|---------|
| 0    | 成功 | 所有成功响应 |
| 400  | 参数错误 | 参数格式错误、业务逻辑错误（如"用户名已存在"） |
| 401  | 未授权 | Token 无效或过期 |
| 403  | 权限不足 | 无权限访问资源 |
| 404  | 资源不存在 | 数据不存在、路径不存在 |
| 500  | 服务器错误 | 未捕获的异常 |

### 使用 BusinessException

在 Controller 或 Service 中抛出业务异常：

```java
import com.llm.chat.exception.BusinessException;

// 参数错误或业务逻辑错误
throw BusinessException.badRequest("用户名不能为空");

// 资源不存在
throw BusinessException.notFound("会话不存在");

// 权限不足
throw BusinessException.forbidden("无权限访问此会话");

// 未授权
throw BusinessException.unauthorized("请先登录");
```

### Controller 最佳实践

**推荐** - 直接抛出异常，由 GlobalExceptionHandler 统一处理：

```java
@PostMapping("/login")
public ApiResponse<LoginResponse> login(@RequestBody LoginRequest request) {
    LoginResponse response = userService.login(request);
    return ApiResponse.success(response, "登录成功");
}
```

Service 层抛出异常：

```java
public LoginResponse login(LoginRequest request) {
    User user = userMapper.selectByUsername(request.getUsername());
    if (user == null) {
        throw BusinessException.badRequest("用户名或密码错误");
    }
    // ...
}
```

### 响应格式

所有 API 返回统一格式：

```json
{
  "code": 0,
  "message": "Success",
  "data": {},
  "timestamp": 1702468800000
}
```

错误响应示例：

```json
{
  "code": 404,
  "message": "会话不存在",
  "data": null,
  "timestamp": 1702468800000
}
```

## 使用指南

### 1. 注册和登录

1. 访问 http://localhost:3000
2. 点击"注册"创建新账号
3. 使用账号密码登录

### 2. 创建角色

1. 点击左侧边栏的"+"按钮
2. 填写角色信息（至少填写角色名称）
3. 可选：上传角色头像、填写性格设定、系统提示词等
4. 点击"确定添加"

### 3. 开始对话

1. 在左侧角色列表中选择一个角色
2. 系统自动创建会话
3. 在底部输入框输入消息
4. 按Enter发送（Shift+Enter换行）
5. AI会实时流式返回回复（自动格式化显示）

### 4. 编辑角色

1. 鼠标悬停在聊天消息中的AI头像上
2. 等待1秒显示角色信息下拉框
3. 点击"编辑角色"按钮
4. 修改角色信息后点击"保存修改"

### 5. 编辑个人资料

1. 鼠标悬停在顶部导航栏的用户头像上
2. 等待1秒显示用户信息下拉框
3. 点击"编辑资料"按钮
4. 修改个人信息后点击"保存"

### 6. 自定义主题

1. 点击顶部导航栏的"⚙️"设置按钮
2. 在"主题设置"标签页中：
   - 上传全局背景图并调节透明度
   - 选择主题色
   - 调节输入框、AI消息框、用户消息框的透明度
3. 点击"保存设置"应用更改
4. 在"系统设置"标签页中可以查看账号信息和退出登录

## 注意事项

1. 确保MySQL和Redis服务正常运行
2. 检查LLM API密钥是否正确配置
3. 第一次启动时会自动检查表结构（MyBatis-Plus）
4. Sa-Token默认使用Redis存储会话信息
5. 文件上传目录 `upload/` 需要有写入权限
6. 头像文件会保存在 `upload/img/avater_img/` 目录
7. 前端通过Vite代理访问后端API和图片资源
8. **不要在 Controller 中使用 try-catch，直接抛出异常**

## 技术亮点

### 后端
1. **流式响应**：使用 SSE 技术实现实时流式对话，提升用户体验
2. **权限认证**：Sa-Token 轻量级权限框架，支持Token自动续签
3. **统一异常处理**：GlobalExceptionHandler 统一处理所有异常
4. **统一响应格式**：ApiResponse 封装所有API响应
5. **MyBatis-Plus**：简化数据库操作，支持自动填充、逻辑删除等
6. **Swagger文档**：自动生成API文档，方便前后端协作
7. **CORS配置**：支持跨域请求，方便前后端分离开发
8. **文件上传**：支持头像和背景图上传，自动生成唯一文件名
9. **静态资源映射**：配置静态资源访问路径
10. **LLM客户端封装**：支持同步和流式调用，统一错误处理

### 前端
1. **Vue 3 Composition API**：使用最新的组合式API，代码更简洁
2. **Pinia状态管理**：轻量级状态管理，替代Vuex
3. **Vite构建**：快速的开发服务器和构建工具
4. **SSE实时通信**：使用EventSource实现流式对话
5. **响应式设计**：适配不同屏幕尺寸
6. **交互优化**：
   - 鼠标悬停延迟显示（1秒）
   - 平滑动画效果
   - 自动滚动到最新消息
   - 打字动画效果
7. **错误处理**：统一的错误提示和处理（Naive UI）
8. **图片上传预览**：实时预览上传的头像和背景图
9. **消息格式化**：前端实时处理Markdown格式，保持流式体验
10. **主题系统**：完整的主题自定义功能，支持背景图、透明度、主题色等

## 项目特色

### 1. 完整的角色档案系统
- 支持30+字段的详细角色设定
- 包含外观、性格、世界观、能力等多维度信息
- 好感度系统设计（5个阶段）
- 系统提示词配置，影响AI回复风格

### 2. 流式对话体验
- 使用SSE技术实现实时流式响应
- 打字动画效果，模拟真实对话
- 自动滚动到最新消息
- 支持长文本流式输出
- **前端实时格式化**：在流式输出过程中实时处理Markdown格式

### 3. 丰富的交互细节
- 鼠标悬停延迟显示详细信息
- 平滑的动画过渡效果
- 智能时间格式化（刚刚、X分钟前、X小时前）
- 消息预览（显示最新消息前8个字）

### 4. 完善的文件管理
- 头像和背景图上传
- 支持多种图片格式（JPG、PNG、GIF、WEBP）
- 文件大小限制和格式验证
- 自动生成唯一文件名
- 跨平台路径处理

### 5. 主题自定义系统
- 全局背景图设置（应用于除登录页外的所有页面）
- 背景图透明度调节（0-100%）
- 主题色自定义（应用到按钮、链接等元素）
- 输入框透明度调节
- AI消息框透明度调节
- 用户消息框透明度调节
- 实时预览效果
- 设置持久化保存到后端

### 6. 消息格式化处理
- **自动转换Markdown格式**：将 `*` 和 `**` 转换为 `（）`
- **成对替换**：确保开闭标记正确配对
- **移除空行**：自动移除连续的换行符
- **前端实时处理**：在流式输出过程中实时格式化，保持流畅体验
- **数据库保存原始内容**：保留原始Markdown格式便于后续处理
- **历史消息自动格式化**：加载历史消息时自动应用格式化

## 常见问题

### 后端问题

**1. Token验证失败**
- 检查请求头是否正确设置 `token: xxx`
- 检查Token是否过期（默认24小时）
- 检查Redis连接是否正常

**2. SSE连接失败**
- 确保使用GET请求
- Token通过URL参数传递：`?token=xxx`
- 检查浏览器是否支持EventSource

**3. 数据库连接失败**
- 检查MySQL服务是否启动
- 检查数据库连接信息是否正确
- 检查数据库是否已创建

**4. LLM调用失败**
- 检查API密钥是否正确
- 检查网络连接是否正常
- 检查API配额是否充足

**5. 文件上传失败**
- 检查 `upload/img/avater_img/` 目录是否存在
- 检查目录是否有写入权限
- 检查文件大小是否超过20MB
- 检查文件格式是否支持

**6. 角色编辑权限错误**
- 公共角色（ownerUserId为null）允许任何人编辑
- 私有角色只能由创建者编辑
- 检查角色的ownerUserId字段

### 前端问题

**1. 页面无法访问**
- 检查前端服务是否启动（npm run dev）
- 检查端口3000是否被占用
- 检查浏览器控制台是否有错误

**2. 登录后跳转失败**
- 检查路由配置是否正确
- 检查Token是否正确存储到localStorage
- 清除浏览器缓存重试

**3. 头像不显示**
- 检查后端静态资源映射是否配置
- 检查Vite代理配置是否正确
- 检查图片路径是否正确
- 打开浏览器开发者工具查看网络请求

**4. SSE连接断开**
- 检查网络连接是否稳定
- 检查后端服务是否正常运行
- 检查Token是否有效
- 查看浏览器控制台错误信息

**5. 消息发送失败**
- 检查会话是否已创建
- 检查输入内容是否为空
- 检查后端LLM API是否配置正确
- 查看浏览器控制台和后端日志

## 项目维护
- **版本**: 1.5.0
- **最后更新**: 2025-12-13
- **主题更新**: 实现主题的自定义
- **页面优化**: 登录和注册页面优化
- **输出优化**: 大模型输出优化

- **版本**: 1.0.0
- **最后更新**: 2025-12-13
- **开发语言**: Java 17+ / JavaScript (ES6+)
- **后端框架**: Spring Boot 3.2.0
- **前端框架**: Vue 3
- **数据库**: MySQL 8.0
- **缓存**: Redis 6.0

## 贡献指南

欢迎提交Issue和Pull Request！

### 开发规范

**后端**：
- 遵循阿里巴巴Java开发手册
- 使用Lombok简化代码
- 统一使用BusinessException抛出业务异常
- Controller不使用try-catch，由GlobalExceptionHandler统一处理
- 所有API返回ApiResponse统一格式

**前端**：
- 使用Vue 3 Composition API
- 遵循Vue官方风格指南
- 使用Pinia进行状态管理
- 统一使用request.js封装的axios实例
- 组件命名使用PascalCase

## 许可证

本项目仅供学习和研究使用。

## 联系方式

如有问题或建议，欢迎通过以下方式联系：
- 提交Issue
- 发送邮件
- QQ邮箱：3273495516@qq.com
- Gmail: eighteenthstuai@gmail.com
---

**感谢使用大模型会话平台！** 🎉
