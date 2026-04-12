# ManageMyself 项目

基于SpringBoot + Vue 3的前后端一体财务管理系统，支持H5移动端。

## 项目结构

```
ManageMyself/
├── backend/                    # 后端项目
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/manage/
│   │   │   │   ├── config/     # 配置类
│   │   │   │   ├── controller/ # 控制层
│   │   │   │   ├── dto/       # 数据传输对象
│   │   │   │   ├── entity/    # 实体类
│   │   │   │   ├── mapper/    # 数据访问层
│   │   │   │   ├── service/   # 业务逻辑层
│   │   │   │   ├── common/    # 公共类
│   │   │   │   └── FinanceApplication.java
│   │   │   └── resources/
│   │   │       ├── static/     # 前端静态资源（打包后放入）
│   │   │       ├── db/         # 数据库脚本
│   │   │       └── application.yml
│   └── pom.xml
├── frontend/                   # 前端项目
│   ├── src/
│   │   ├── api/               # API接口
│   │   ├── views/             # 页面组件
│   │   ├── router/            # 路由配置
│   │   ├── store/             # 状态管理
│   │   ├── main.js
│   │   └── App.vue
│   ├── package.json
│   └── vite.config.js
├── md/                        # 文档目录
└── README.md
```

## 技术栈

### 后端
- SpringBoot 2.7.18
- MyBatis-Plus 3.5.5
- MySQL 8.0
- Lombok

### 前端
- Vue 3
- Vite
- Vant 4（移动端UI组件库）
- Axios
- Vue Router

## 快速开始

### 1. 数据库配置

在MySQL中执行以下SQL脚本：

```sql
-- 执行建表脚本
source backend/src/main/resources/db/schema.sql

-- 执行初始化数据脚本
source backend/src/main/resources/db/data.sql
```

修改 `backend/src/main/resources/application.yml` 中的数据库配置：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/finance_system?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
    username: root
    password: root  # 修改为你的数据库密码
```

### 2. 启动后端服务

```bash
cd backend
mvn clean install
mvn spring-boot:run
```

后端服务将在 http://localhost:8080 启动

### 3. 启动前端服务（开发模式）

```bash
cd frontend
npm install
npm run dev
```

前端开发服务将在 http://localhost:5173 启动

### 4. 打包前端并集成到后端

```bash
# 1. 打包前端
cd frontend
npm run build

# 2. 将打包后的dist目录内容复制到后端的static目录
# Windows: xcopy dist\* ..\backend\src\main\resources\static\ /E /Y
# Linux/Mac: cp -r dist/* ../backend/src/main/resources/static/

# 3. 启动后端（此时访问 http://localhost:8080 即可打开前端页面）
cd ../backend
mvn spring-boot:run
```

### 5. 生产部署

```bash
# 1. 打包前端
cd frontend
npm run build

# 2. 将前端静态资源复制到后端
# ...复制步骤同上...

# 3. 打包后端为Jar包
cd ../backend
mvn clean package

# 4. 运行Jar包
java -jar target/finance-system-1.0.0.jar
```

## 功能模块

1. **记账录入** - 支持收入/支出录入，金额、日期、备注等信息
2. **记账明细** - 支持按日期、类型筛选查询，支持编辑和删除
3. **分类管理** - 支持收入/支出分类的新增、编辑、删除
4. **统计分析** - 支持今日、本周、本月、自定义日期范围统计

## API接口

### 分类管理
- `POST /account/category/add` - 新增分类
- `PUT /account/category/edit` - 编辑分类
- `DELETE /account/category/delete/{id}` - 删除分类
- `GET /account/category/list` - 查询分类列表

### 记账管理
- `POST /account/record/add` - 新增记账
- `PUT /account/record/edit` - 编辑记账
- `DELETE /account/record/delete/{id}` - 删除记账
- `GET /account/record/list` - 查询记账列表（支持分页）

### 统计分析
- `GET /account/statistic` - 获取统计数据

## 数据库表设计

### account_category（记账分类表）
- id: 分类ID
- category_name: 分类名称
- category_type: 分类类型（1=收入，2=支出）
- create_time: 创建时间
- update_time: 更新时间
- is_delete: 删除标识

### account_record（记账记录表）
- id: 记录ID
- category_id: 分类ID
- amount: 金额
- record_date: 记账日期
- remark: 备注
- create_time: 创建时间
- update_time: 更新时间
- is_delete: 删除标识

### system_config（系统配置表）
- id: 配置ID
- config_key: 配置键
- config_value: 配置值
- remark: 配置说明

## 移动端适配

- 采用Rem布局，适配不同尺寸手机
- 使用Vant 4移动端组件库
- 支持主流手机浏览器（微信、Chrome、Safari等）

## 开发环境要求

- **Node.js**: 16+
- **Java**: 8+
- **Maven**: 3.6+
- **MySQL**: 8.0+
