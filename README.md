# YOYO 自习室智能推荐系统

一个面向校园场景的智能课表与自习室推荐系统，支持用户注册登录、课程管理、自习室查询、智能推荐、地图查看、签到签退与学习统计等功能。

## 项目简介

本项目旨在解决校园学习场景中的两个核心问题：

1. 课表信息分散，不便于统一管理与查看
2. 自习室选择依赖经验，难以结合距离、设施、空闲情况和天气进行综合判断

系统通过整合课表管理、自习室排课、用户偏好、签到记录和天气信息，为用户提供更贴近实际使用场景的自习室推荐结果。

## 功能特性

- 用户注册与登录
- JWT 鉴权与登录状态管理
- 个人信息维护
- 用户学习偏好设置
- 课程表增删改查与批量导入
- 空闲时间计算
- 自习室列表与详情查看
- 按时间段查询可用自习室
- 结合距离、设施、空闲率、人气和天气的智能推荐
- 校园地图展示与定位
- 自习签到 / 签退
- 学习时长统计与自习室使用率统计

## 技术栈

### 后端

- Java 17
- Spring Boot 3
- Spring Security
- MyBatis-Plus
- MySQL
- Redis
- JWT
- Hutool

### 前端

- Vue 3
- TypeScript
- Vite
- Vue Router
- Pinia
- Axios
- Element Plus
- ECharts
- 高德地图 JS API

## 项目结构

```text
YOYO_project/
├─ backend/                        # Spring Boot 后端
│  ├─ pom.xml
│  └─ src/main/
│     ├─ java/com/yoyo/studyroom/
│     │  ├─ config/                # 安全、Redis、MyBatis 等配置
│     │  ├─ controller/            # 接口控制层
│     │  ├─ dto/                   # 请求/响应 DTO
│     │  ├─ entity/                # 实体类
│     │  ├─ exception/             # 全局异常处理
│     │  ├─ mapper/                # MyBatis Mapper
│     │  ├─ service/               # 业务接口与实现
│     │  ├─ util/                  # JWT、距离、天气等工具类
│     │  └─ StudyRoomApplication.java
│     └─ resources/
│        ├─ application.yml        # 后端配置文件
│        ├─ mapper/                # XML SQL 映射
│        └─ sql/init.sql           # 数据库初始化脚本
│
├─ frontend/                       # Vue 3 前端
│  ├─ package.json
│  ├─ vite.config.ts
│  └─ src/
│     ├─ api/                      # 接口请求封装
│     ├─ components/               # 通用组件
│     ├─ router/                   # 路由配置
│     ├─ stores/                   # Pinia 状态管理
│     ├─ utils/                    # 请求封装等工具
│     ├─ views/                    # 页面视图
│     ├─ App.vue
│     └─ main.ts
│
├─ dataset/                        # 数据集资料（当前业务系统运行非必需）
├─ update_buildings.sql            # 建筑信息更新脚本
└─ .gitignore
```

## 运行环境

建议使用以下版本：

- JDK 17
- Maven 3.9+
- Node.js 18+
- MySQL 8.x
- Redis 6.x 或 7.x

## 快速开始

### 1. 克隆项目

```bash
git clone https://github.com/FatePoison/Studyroom.git
cd Studyroom
```

### 2. 初始化数据库

1. 创建 MySQL 数据库
2. 执行初始化脚本：

```sql
source backend/src/main/resources/sql/init.sql;
```

该脚本会自动创建数据库 `yoyo_studyroom`、表结构以及测试数据。

### 3. 修改后端配置

编辑文件：

```text
backend/src/main/resources/application.yml
```

需要重点检查以下配置是否与你本机一致：

- MySQL 地址、用户名、密码
- Redis 地址和端口
- JWT 密钥
- 和风天气 API Key

示例配置项：

```yml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/yoyo_studyroom?useUnicode=true&characterEncoding=utf-8&serverTimezone=Asia/Shanghai&useSSL=false
    username: root
    password: 你的数据库密码

  data:
    redis:
      host: localhost
      port: 6379

server:
  port: 8080
```

### 4. 启动后端

进入后端目录并启动：

```bash
cd backend
mvn spring-boot:run
```

默认启动地址：

```text
http://localhost:8080
```

### 5. 启动前端

新开一个终端：

```bash
cd frontend
npm install
npm run dev
```

默认启动地址：

```text
http://localhost:5173
```

前端已通过 Vite 代理将 `/api` 请求转发到后端 `http://localhost:8080`。

## 默认测试账号

初始化脚本中已内置测试用户，密码均为：

```text
123456
```

示例账号：

- `zhangsan`
- `lisi`

## 主要页面说明

- `登录 / 注册`：用户身份认证
- `我的课表`：查看、添加、编辑课程
- `智能推荐`：根据时间、天气、偏好和距离推荐自习室
- `校园地图`：在地图上查看自习室位置并支持定位
- `学习统计`：查看学习时长与签到统计
- `个人中心`：维护个人资料和偏好设置

## 后端接口概览

### 认证

- `POST /api/auth/register` 用户注册
- `POST /api/auth/login` 用户登录

### 课程

- `GET /api/courses` 获取课程列表
- `GET /api/courses/day/{dayOfWeek}` 获取某天课程
- `POST /api/courses` 添加课程
- `PUT /api/courses/{id}` 更新课程
- `DELETE /api/courses/{id}` 删除课程
- `POST /api/courses/import` 批量导入课程
- `GET /api/courses/free-time` 获取空闲时间

### 自习室

- `GET /api/rooms` 获取全部自习室
- `GET /api/rooms/{id}` 获取自习室详情
- `GET /api/rooms/available` 查询可用自习室
- `GET /api/rooms/recommend` 获取智能推荐结果
- `GET /api/rooms/{id}/schedule` 获取教室排课
- `GET /api/rooms/usage-stats` 获取使用率统计

### 签到与统计

- `POST /api/checkin` 签到
- `POST /api/checkout` 签退
- `GET /api/checkin/current` 获取当前签到状态
- `GET /api/stats/study-time` 获取学习时长统计

### 用户

- `GET /api/user/profile` 获取个人信息
- `PUT /api/user/profile` 更新个人信息
- `GET /api/user/preference` 获取用户偏好
- `PUT /api/user/preference` 更新用户偏好

### 天气

- `GET /api/weather` 获取实时天气

## 推荐逻辑说明

系统会综合以下因素对自习室进行评分：

- 用户当前位置与教室距离
- 教室设施是否符合偏好
- 当前时段空闲情况
- 历史签到热度
- 当前天气与温度

在恶劣天气或高温条件下，系统会动态调整推荐权重，使推荐结果更贴合真实使用场景。

## 注意事项

- 当前项目中的地图 Key、天气 Key 和数据库连接信息建议改为你自己的配置
- `dataset/` 目录目前更像实验或附加资料，非前后端主流程运行必需
- 若前端地图无法加载，请优先检查高德地图 API Key 是否有效
- 若推荐功能异常，请检查 MySQL、Redis 与天气接口是否均正常可用

## 后续可优化方向

- 增加 Docker 一键部署
- 补充单元测试与接口文档
- 增加管理员端教室管理能力
- 支持课表导入模板
- 将敏感配置迁移到环境变量或 `.env` 文件

## License

仅供学习与课程设计使用。
