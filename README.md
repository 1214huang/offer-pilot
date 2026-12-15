# OfferPilot

> 实习投递、岗位匹配与简历优化助手

OfferPilot 是一个面向实习求职者的全栈工具：粘贴岗位描述，分析技能差距；诊断简历，给出可执行的修改建议；记录投递进度，查看面试转化。它不是招聘网站，也不自动投简历，而是帮你把“找工作”这件事变得可量化、可复盘。

<p align="center">
  <img src="docs/screenshots/login.png" alt="OfferPilot 登录页" width="49%" />
  <img src="docs/screenshots/dashboard.png" alt="OfferPilot 数据看板" width="49%" />
</p>
<p align="center">
  <img src="docs/screenshots/match.png" alt="OfferPilot 岗位匹配页" width="49%" />
  <img src="docs/screenshots/apply.png" alt="OfferPilot 投递记录页" width="49%" />
</p>
<p align="center">
  <img src="docs/screenshots/resume.png" alt="OfferPilot 简历优化页" width="72%" />
</p>
<p align="center">
  <img src="docs/screenshots/login-success.png" alt="登录成功动画" width="72%" />
</p>
<p align="center"><sub>登录成功：曲线向上生长，成功页从底部升起并做虚化过渡</sub></p>

## 在线 Demo

| 项目 | 地址 |
|---|---|
| 前端 | https://offer-pilot-z8ym.netlify.app |
| 后端 API | https://offer-pilot-production-b6e971d8.up.railway.app |
| 演示账号 | `demo` / `demo123456` |

## 功能

- 注册 / 登录，JWT 鉴权
- 技能库可随时修改，岗位匹配始终使用最新技能
- 粘贴岗位描述，自动提取技能关键词
- 与个人技能库对比，输出匹配分、已掌握、待补齐
- 匹配结果可一键带入投递，保留岗位关联
- 简历诊断：简历 + 招聘要求，拆出硬性项和加分项，输出匹配分、缺失关键词、结构检查和总结草稿
- 诊断历史自动存档，显示与上一次的分数变化，支持回看、删除和导出 txt 报告
- 缺失项只给“怎么补”的建议，不替用户编经历，也不把“了解”写成“精通”
- 记录公司、岗位、投递日期、状态和备注
- 投递记录支持关键词 / 状态筛选和整条编辑
- 看板统计投递数、笔试数、面试数、Offer 数和推进率
- 看板 2.0：本周 5 次投递目标、近 8 周趋势、当前状态漏斗和状态分布

## 技术栈

| 层 | 技术 |
|---|---|
| 后端 | Java 21、Spring Boot 4.2、MyBatis-Plus 3.5 |
| 数据库 | H2 文件库（后续可切 MySQL） |
| 鉴权 | JWT + BCrypt |
| 前端 | Vue 3、Vite、Vue Router、Element Plus、ECharts |
| 构建 | Maven Wrapper、npm |

## 设计参考

界面改版参考了 GitHub 上几个热门项目：

- [shadcn-ui/ui](https://github.com/shadcn-ui/ui)：中性色、细边框、可组合组件
- [shadcn-admin](https://github.com/satnaing/shadcn-admin)：侧边栏、数据页布局、命令搜索
- [Tabler](https://github.com/tabler/tabler)：admin dashboard 的信息密度
- [Tremor](https://github.com/tremorlabs/tremor)：KPI 卡片与图表语言

共同点是：少用大面积渐变，强调留白、边框、层级和数据的可读性。本项目的侧边栏、卡片、状态标签和匹配分数环都按这个方向重做。登录页则单独做成暗色居中卡片，输入框用胶囊曲线，登录成功时有一条弯折线向上生长，成功页从底部升起并做模糊过渡。

## 架构

```mermaid
flowchart LR
    U[Vue3 前端] -->|HTTP / JSON| C[Controller]
    C --> S[Service]
    S --> M[Mapper]
    M --> DB[(H2 / MySQL)]
    S --> SM[SkillMatcher]
    C --> J[JWT 拦截器]
```

请求路径：

```text
前端 → Controller → Service → Mapper → 数据库
```

## 快速开始

### 环境要求

- JDK 21
- Node.js 18+
- 不需要单独安装 Maven，项目自带 `mvnw`

### 1. 启动后端

```powershell
.\mvnw.cmd spring-boot:run
```

后端默认地址：

```text
http://localhost:8080
```

健康检查：

```text
GET http://localhost:8080/api/health
```

### 运行后端测试

```powershell
.\mvnw.cmd test
```

当前覆盖：简历诊断评分与自动存档、投递状态统计与 8 周趋势、诊断历史分数变化、历史回看与归属校验。

### 2. 启动前端

```powershell
cd frontend
npm install
npm run dev
```

打开：

```text
http://localhost:5173
```

首次使用请注册账号，技能用逗号分隔，例如：

```text
Java, Spring Boot, MySQL
```

## 云端演示

仓库内置了 `demo` 配置和演示数据，适合部署公网 Demo：

| 账号 | 密码 |
|---|---|
| `demo` | `demo123456` |

演示环境使用 H2 内存库，服务重启后数据会重置。

### 后端部署（Railway）

项目根目录的 `Dockerfile` 可直接构建后端。当前演示环境部署在 Railway，配置：

```text
SPRING_PROFILES_ACTIVE=demo
JWT_SECRET=换成一串至少 32 位的随机字符串
APP_CORS_ALLOWED_ORIGINS=*
```

健康检查地址：

```text
/api/health
```

### 前端部署（Netlify）

当前演示环境部署在 Netlify：

```text
https://offer-pilot-z8ym.netlify.app
```

构建配置：

```text
Base directory: frontend
Build command: npm run build
Publish directory: dist
VITE_API_BASE: https://offer-pilot-production-b6e971d8.up.railway.app/api
```

仓库也保留了 GitHub Pages 的 Actions 配置作为备选方案。

## API

| 方法 | 路径 | 说明 | 鉴权 |
|---|---|---|---|
| POST | `/api/auth/register` | 注册 | 否 |
| POST | `/api/auth/login` | 登录，返回 JWT | 否 |
| GET | `/api/auth/me` | 当前用户信息 | 是 |
| PUT | `/api/auth/skills` | 更新当前用户技能 | 是 |
| POST | `/api/jd/match` | 岗位匹配 | 是 |
| GET | `/api/jd/history` | 匹配历史 | 是 |
| POST | `/api/resume/optimize` | 简历诊断与优化建议 | 是 |
| GET | `/api/resume/history` | 诊断历史与分数变化 | 是 |
| GET | `/api/resume/history/{id}` | 回看某次诊断结果 | 是 |
| DELETE | `/api/resume/history/{id}` | 删除诊断记录 | 是 |
| POST | `/api/apply` | 新增投递 | 是 |
| GET | `/api/apply/list` | 投递列表，可传 `status` / `keyword` | 是 |
| PUT | `/api/apply/{id}` | 修改投递 | 是 |
| DELETE | `/api/apply/{id}` | 删除投递 | 是 |
| GET | `/api/stat/summary` | 投递统计 | 是 |

鉴权方式：

```text
Authorization: Bearer <token>
```

## 数据库

| 表 | 作用 |
|---|---|
| `app_user` | 用户、密码哈希、技能库 |
| `jd_record` | 每次岗位匹配的结果 |
| `resume_record` | 每次简历诊断的结果 |
| `apply_record` | 投递记录与状态 |

H2 控制台：

```text
http://localhost:8080/h2-console
JDBC URL: jdbc:h2:file:./data/intern-assistant
User: sa
Password: 留空
```

## 项目结构

```text
intern-assistant/
├── src/main/java/com/example/assistant/
│   ├── controller/      # HTTP 接口
│   ├── service/         # 业务逻辑
│   ├── mapper/          # MyBatis-Plus Mapper
│   ├── entity/          # 数据库实体
│   ├── dto/             # 请求 / 响应对象
│   ├── security/        # JWT 与登录拦截
│   └── common/          # 统一返回、全局异常
├── src/main/resources/
│   ├── application.yml
│   ├── schema.sql
│   └── skills.txt       # 技能词典
├── frontend/            # Vue3 前端
├── pom.xml
└── README.md
```

## 设计要点

- **用户隔离**：所有业务接口从 JWT 中取 `userId`，只能读写自己的数据。
- **技能匹配**：`skills.txt` 维护技能别名，用边界正则匹配，避免把 `JavaScript` 误判成 `Java`。
- **统一返回**：`Result<T>` 统一 `code / message / data`，前端只需处理一种结构。
- **密码安全**：BCrypt 哈希，不存明文密码。
- **可迁移**：当前 H2 文件库，换 MySQL 只需要改 `application.yml` 和建表 SQL。

## 后续计划

- 切换 MySQL + Redis 缓存
- Docker Compose 一键启动
- 部署公网 Demo
- 补充页面截图 / GIF
- 增加投递转化分析和技能学习建议
