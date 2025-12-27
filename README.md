# 实验室设备预约系统（JSP + Servlet + JDBC + JavaBean + EL + JSTL）

## 1. 技术栈与架构

- 后端：JSP + Servlet + JDBC + JavaBean + EL + JSTL
- 架构：MVC 分层（Entity/Bean、DAO、Service、Servlet/Controller、Filter）
- 前端：原生 HTML/CSS/JS + Bootstrap（CDN）
- 数据库：MySQL
- 运行环境：Eclipse + Tomcat + JDK

## 2. 项目目录结构（Dynamic Web Project）

```
/src/main/java
  /entity
  /dao
  /dao/impl
  /service
  /service/impl
  /servlet
    /admin
  /filter
  /util
/src/main/resources
  db.properties
/src/main/webapp
  /css
  /js
  /img
  /WEB-INF
     /views
        /common
        /user
        /admin
     web.xml
  index.jsp
  login.jsp
  register.jsp
  error.jsp
/database
  lab_reservation.sql
```

## 3. 如何运行（Eclipse + Tomcat）

### 3.1 初始化数据库

1) 打开 MySQL 客户端（Navicat / Workbench / 命令行均可）
2) 执行：`database/lab_reservation.sql`
3) 确认数据库创建成功：`lab_reservation`

### 3.2 配置数据库连接

修改：`src/main/resources/db.properties`

- `jdbc.url`：确认端口/时区
- `jdbc.username` / `jdbc.password`：改为你本机 MySQL 账号密码

### 3.3 Eclipse 导入项目

方式 A（推荐，实训常用）：

1) Eclipse -> `File -> New -> Dynamic Web Project`
2) Project name 随意（例如 `LabReservation`）
3) Target runtime 选择你的 Tomcat
4) 创建后，将本仓库的 `src/` 与 `WebContent/` 复制/替换到项目中（或直接把本目录作为项目根目录导入）
5) 确保 `WebContent/WEB-INF/lib/` 下的 jar 被加入（一般会自动生效）

方式 B（已有项目直接导入）：

1) Eclipse -> `File -> Import -> Existing Projects into Workspace`
2) 选择本目录
3) 若没有 Web Facet，可右键项目 -> `Properties -> Project Facets` 勾选 `Dynamic Web Module`

### 3.4 Tomcat 运行

1) 将项目添加到 Tomcat Server
2) 启动 Server
3) 访问：`http://localhost:8080/你的项目名/`

## 3.5 在 VS Code 运行（Maven + 外置 Tomcat）

### A. 准备环境

- 安装 JDK（建议 8/11），并确保 VS Code 能识别（`JAVA_HOME` 正确）
- 安装 Tomcat（8.5/9 均可）
- VS Code 安装插件：`Extension Pack for Java`

### B. 构建 WAR

在项目根目录执行：

`mvn -v`

`mvn clean package`

生成：`target/lab-reservation.war`

### C. 部署到 Tomcat（不依赖 VS Code Tomcat 插件）

方式 1（手动）：

- 把 `target/lab-reservation.war` 复制到 `TOMCAT_HOME/webapps/`
- 启动 `TOMCAT_HOME/bin/startup.bat`
- 访问：`http://localhost:8080/lab-reservation/`

> 数据库连接修改：`src/main/resources/db.properties`

### D. VS Code 一键任务（可选）

已提供 VS Code 任务：`.vscode/tasks.json`

1) 先设置环境变量 `TOMCAT_HOME`（指向你的 Tomcat 根目录）
2) VS Code -> `Terminal -> Run Task...`
3) 依次运行：
   - `mvn: package`
   - `tomcat: deploy war`
   - `tomcat: startup`（或你手动启动 Tomcat）

## 4. 演示账号

- 管理员：admin / admin123
- 普通用户：alice / 123456
- 普通用户：bob / 123456

## 5. 关键功能说明

### 5.1 时间冲突校验（同一设备同一时间段不可重复预约）

核心判定（交叉重叠）：

- `start_time < 申请结束时间 AND end_time > 申请开始时间`
- 且排除 `REJECTED / CANCELED` 的预约

实现位置：`src/dao/impl/ReservationDaoImpl.java` 的 `hasTimeConflict(...)`

### 5.2 状态流转（预约状态 + 设备状态）

预约状态：`PENDING -> APPROVED/REJECTED -> IN_USE -> FINISHED`，支持取消 `CANCELED`

设备状态（简化维护）：`AVAILABLE -> RESERVED -> IN_USE -> AVAILABLE`

实现位置：

- 创建预约：`src/service/impl/ReservationServiceImpl.java` 的 `createReservation(...)`
- 审批：`src/service/impl/ReservationServiceImpl.java` 的 `approve(...)`
- 使用登记：`src/service/impl/ReservationServiceImpl.java` 的 `checkin(...)`
- 归还登记：`src/service/impl/ReservationServiceImpl.java` 的 `checkout(...)`

### 5.3 审批流程

- 管理员在“预约审批”页面对 `PENDING` 预约执行 `APPROVED/REJECTED` 并填写意见
- 审批结果写入 `approval` 表，同时更新 `reservation.status`

页面：`WebContent/WEB-INF/views/admin/reservation_approve.jsp`

## 6. 演示流程（闭环）

1) 访问系统 -> 注册（或使用 alice/bob）
2) 登录 -> 设备列表 -> 查看设备详情
3) 发起预约（选择日期与开始/结束时间、用途）
4) 系统校验规则（时间冲突、设备状态、时长、个人并发预约数）
5) 管理员登录（admin）-> 预约审批 -> 通过/驳回并填写意见
6) 普通用户 -> 我的预约 查看审批结果（可取消未开始的预约）
7) 管理员 -> 使用记录管理：对已通过预约“登记使用”
8) 管理员 -> 使用记录管理：对使用中预约“登记归还”，填写设备状况备注
9) 普通用户 -> 使用记录 查询个人使用记录
