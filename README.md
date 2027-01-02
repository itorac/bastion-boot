<h1 align="center" style="margin: 30px 0 30px; font-weight: bold;">磐石 Bastion Boot v1.0.0</h1>
<h4 align="center">基于 Spring Boot 的安全加固型多语言企业级后台管理脚手架</h4>

## 系统截图

> 以下图片均为本地真实运行环境截图（Bootstrap 5.3.9 / Font Awesome 6.7.2，管理后台为默认浅色主题），原始文件位于 `docs/images/`，每张图下方附对应页面说明。

<p align="center">
  <img src="docs/images/admin-dashboard-light.png" alt="管理后台首页 · 浅色主题" width="92%">
</p>
<p align="center">管理后台首页 · 干净浅色主题（默认）</p>

<p align="center">
  <img src="docs/images/admin-dashboard-dark.png" alt="管理后台首页 · 深色主题" width="45%">
  <img src="docs/images/admin-topnav-light.png" alt="顶部横向菜单模式" width="45%">
</p>
<p align="center">深色科技风主题（顶栏太阳按钮切换） / 顶部横向菜单模式</p>

<p align="center">
  <img src="docs/images/admin-login.png" alt="后台登录页" width="45%">
  <img src="docs/images/admin-users.png" alt="用户管理列表" width="45%">
</p>
<p align="center">后台登录页 / 用户管理列表</p>

<p align="center">
  <img src="docs/images/admin-dict.png" alt="字典管理" width="45%">
  <img src="docs/images/admin-server.png" alt="服务监控" width="45%">
</p>
<p align="center">字典管理 / 服务监控</p>

<p align="center">
  <img src="docs/images/admin-menu.png" alt="菜单管理" width="45%">
  <img src="docs/images/admin-profile.png" alt="个人资料" width="45%">
</p>
<p align="center">菜单管理 / 个人资料</p>

## 系统简介

磐石（Bastion Boot）是一套基于 Spring Boot 构建的后台管理脚手架，内置用户、角色、部门、菜单、字典、参数、通知公告、操作日志、登录日志、在线用户、服务监控、缓存监控与连接池监控等基础能力，并提供细粒度的权限控制与数据范围隔离。

项目按**多模块脚手架**组织：`bastion-boot-core` 沉淀通用工具与框架底座，`bastion-boot-manage` 承载后台业务与页面，`bastion-boot-starter` 作为唯一启动入口。新项目可直接基于本仓库套用、裁剪与扩展。

## 近期更新（2027-01-01）

| 类别 | 更新内容 |
|------|----------|
| 运行时 | 由 JDK 27 回落至 **JDK 25 LTS**（长期支持），`Dockerfile` 基础镜像同步为 `eclipse-temurin:25-jre-alpine` |
| 前端 A 层 | jQuery 3.8.0、jQuery Validation 1.22.1、Layui 2.14.0、bootstrap-table 1.28.0、ECharts 6.1.0、Summernote 0.10.2、Select2 4.2.0 |
| 前端 B 层 | Bootstrap 3.4.1 → **5.3.9**、Font Awesome 4.7.0 → **6.7.2 LTS**，模板/JS/CSS 批量迁移 `data-bs-*` 与 BS5 类名，图标选择器升级为 1390 个 FA6 图标 |
| 兼容层 | 新增 `bootstrap3-compat.css` 与 `bootstrap5-bridge.js`，修复登录左右分栏、表单栅格、侧栏菜单折叠、顶部横向菜单与 tab 栏重叠等布局问题；`bootstrap5-bridge.js` 1.2.0 将 bootstrap-table 1.28 默认的 Bootstrap Icons 工具栏按钮改为 Font Awesome 6，`bootstrap3-compat.css` 补齐 262 条 glyphicon 内容定义，修复表格树工具栏等残留图标空白 |
| 后端 | Lombok 统一 **1.18.48**，POJO 全面 `@Data`、日志全面 `@Slf4j`；**MyBatis-Plus 3.5.19** 分页全面替换 PageHelper，全部业务 Mapper 继承 `BaseMapper`，单主键实体补 `@TableId` |
| 界面主题 | 管理后台精简为**两套主题**：干净浅色（默认）+ 现有深色科技风；顶栏新增月亮/太阳按钮一键切换并持久化（`localStorage` 键 `admin-theme`），iframe 内容页自动同步；移除旧 15 套皮肤切换页与 `skins.css`；`docs/images/` 后台截图按浅色默认主题重采，并新增深色 / 顶部横向菜单对照图 |
| 主题 | 修复服务监控 / 个人中心等原生表格在深色主题下白底灰字的问题：BS5 给 `.table` 单元格注入 `background-color: var(--bs-table-bg)`（白色），深色主题未覆盖导致对比度失效；tech CSS 统一透明化单元格背景，深浅两套主题均已校验（170 页巡检 0 失败） |
| 清理 | 删除无模板、无调用的 `SysRoleController#selectMenuTree` 端点（原请求返回 500）；修复用户新增 / 编辑 / 授权页按钮区 `offset-sm-5 col-sm-10`（5+10 超出 12 列栅格）导致的 383px 横向溢出 |
| 文档 | `docs/images/` 扩充为整套真实运行截图（后台 9 张，含浅色 / 深色 / 顶部横向菜单对照），README 同步技术栈、分页架构、双主题与回归结论 |
| 模块 | 模块目录与 `artifactId` 统一加 `boot` 前缀：`bastion-app` / `bastion-core` / `bastion-manage` → `bastion-boot-starter` / `bastion-boot-core` / `bastion-boot-manage`，与 `bastion` 仓库保持同构命名；可执行 JAR（`bastion-boot-starter.jar`）、日志文件名、Docker/脚本/README 同步更新 |
| 认证 | RememberMe Cookie 更名为 `bastion-boot-remember-me`（与 `bastion`、`foundry` 系隔离，避免同域 localhost 多应用互相覆盖）；未配置 `BASTION_REMEMBER_ME_KEY` 时改用 `~/.bastion-boot/remember-me.key` 本地持久化签名密钥，重启后「记住我」不再失效 |
| 前端分离接口 | 新增 `/manage/api/**` 只增不改接口（`auth/info`、`auth/csrf`、`menu/routers`、`dict/{type}`、`dict/batch`）与仅作用于该包的 `ApiExceptionAdvice`；未登录 / 无权限 / CSRF 失败返回标准 401 / 403 JSON；旧后台模板、旧接口与 `sys_menu` 数据全部保留；登录页支持 `?redirect=` 站内回跳 |
| 基线 | 新增 Phase 0 基线：`docs/ui-baseline.md`（`sys_menu` 菜单 / 权限清单）、`docs/api-baseline.md`（既有 JSON 接口 / 页面视图 / `/manage/api/**` 清单）与 `scripts/regression/` 回归脚本（接口冒烟 + 旧页面巡检，仅依赖 Python 标准库） |

## Phase 0 基线文件与回归脚本

| 文件 | 说明 |
|------|------|
| `docs/ui-baseline.md` | 界面功能基线：运行库 `sys_menu` 导出的目录 / 菜单 / 按钮权限清单，作为 Vue 迁移的功能对照清单 |
| `docs/api-baseline.md` | 接口基线：既有 JSON 接口、Thymeleaf 页面视图与 `/manage/api/**` 新增接口清单，作为契约冻结与回归依据 |
| `scripts/regression/api_smoke.py` | 预留接口 + 旧接口回归冒烟（15 项，仅用 Python 标准库） |
| `scripts/regression/page_crawl.py` | 旧后台页面巡检（登录后逐页校验 HTTP 200 / HTML / 未跳登录页） |

```bash
# 启动服务时需关闭验证码（bastion 系：BASTION_CAPTCHA_ENABLED=false；foundry 系：--shiro.user.captchaEnabled=false）
python scripts/regression/api_smoke.py --base-url http://127.0.0.1:18082
python scripts/regression/page_crawl.py --base-url http://127.0.0.1:18082 --with-cms --portal
```

## 前端分离预留接口（/manage/api）

为后续 Vue 等独立前端预留的同源接口层，**只新增不修改**：旧后台 Thymeleaf 页面与原有 `/manage/**` 接口全部保留并继续可用，两者共用同一会话（Cookie）、同一 `sys_menu` 菜单与权限点。

| 接口 | 方法 | 说明 |
|------|------|------|
| `/manage/api/auth/info` | GET | 当前登录用户、角色、权限码（`permissions`，管理员为 `*:*:*`）、界面配置（标题/页脚/标签页/菜单风格）、密码过期与锁屏状态 |
| `/manage/api/auth/csrf` | GET | 当前会话 CSRF 令牌（`X-CSRF-Token`），与旧页面共用 |
| `/manage/api/menu/routers` | GET | 当前用户菜单树（`selectMenusByUser`，含多语言翻译），菜单 `url` 仍为 `/manage/...` |
| `/manage/api/dict/{dictType}` | GET | 按类型取字典数据（带缓存） |
| `/manage/api/dict/batch?types=a,b` | GET | 批量取字典数据 |

约定：

- 返回结构沿用 `AjaxResult`：成功 `{"code":0,"msg":"操作成功","data":...}`（与旧接口一致）；业务异常 HTTP 200 + `code:500`。
- `/manage/api/**` 未登录 → HTTP 401 `{"code":401,...}`（旧路径仍按原逻辑跳转登录页）；无权限 → HTTP 403；CSRF 校验失败（开启 CSRF 校验时）→ HTTP 403；参数校验失败 → HTTP 400。
- 仅作用于 `/manage/api/**` 的 `ApiExceptionAdvice` 位于 `web.controller.api` 包，旧 `GlobalExceptionHandler` 行为不变。
- 登录页支持 `?redirect=/ui/...` 登录后回跳（仅站内绝对路径），未传时保持原 `/manage/index`。
- 前端独立部署时，Nginx 同源反代即可（`/manage/**` 与 `/manage/api/**` 转发到后端，`/ui/**` 指向 Vue 构建产物并做 `index.html` 回退），无需改认证与 CORS。

## 技术选型

| 层次 | 技术 |
|------|------|
| 核心框架 | Spring Boot 4.2.1（Spring Framework 7.1.1 / Java 25 LTS） |
| Web 容器 | Tomcat 11（由 `spring-boot-starter-web` 引入） |
| 安全框架 | Spring Security 7.2.1（Session 会话认证 + `@PreAuthorize` 方法级权限） |
| 本地缓存 | Caffeine 3.3.1（字典/参数缓存、权限缓存、登录重试锁定） |
| 模板引擎 | Thymeleaf 3.1.7 |
| 持久层 | MyBatis 3.5.19（`mybatis-spring-boot-starter` 4.1.0）+ MyBatis-Plus 3.5.19（`mybatis-plus-spring-boot4-starter`，分页 / `BaseMapper` / `LambdaQueryWrapper`） |
| 数据库连接池 | Druid 1.2.28（`druid-spring-boot-4-starter`） |
| 数据库 | MySQL 8.0+ |
| JSON | Jackson 3.1.9（`tools.jackson`） |
| 并发模型 | JDK 25 LTS 虚拟线程（Virtual Threads） |
| 对象映射 | Lombok 1.18.48（`@Data` / `@Slf4j`） |

## Spring Boot 4 升级要点

项目已从 Spring Boot 3.5.16 升级至 **Spring Boot 4.2.1**（Spring Framework 7.1.1 / Tomcat 11），主要适配如下：

| 变更项 | 升级前 | 升级后 |
|--------|--------|--------|
| 核心框架 | Spring Boot 3.5.16 | Spring Boot 4.2.1 |
| AOP Starter | `spring-boot-starter-aop` | `spring-boot-starter-aspectj`（Boot 4 更名） |
| Druid Starter | `druid-spring-boot-3-starter` | `druid-spring-boot-4-starter`，配置类包名改为 `com.alibaba.druid.spring.boot4.autoconfigure` |
| 安全框架 | Apache Shiro 3.0.2 | Spring Security 7.2.1（Session 认证，详见下方安全迁移说明） |
| MyBatis | `mybatis-spring-boot-starter` 3.0.5 | 4.1.0（MyBatis 3.5.19） |
| 分页 | `pagehelper-spring-boot-starter` 2.1.1 | 已移除 PageHelper；切换 **MyBatis-Plus 3.5.19** `MybatisPlusInterceptor` + `PaginationInnerInterceptor`（MySQL 方言） |
| Jackson | Jackson 2（`com.fasterxml.jackson`） | Jackson 3（`tools.jackson`）：`JSON`/`JSONObject`/脱敏序列化器已迁移；注解仍使用 `com.fasterxml.jackson.annotation` |
| 自动配置包 | `org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration` | `org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration` |
| Lombok | 1.18.30 | 1.18.48 |
| 其他依赖 | — | OSHI 7.9.1、POI 6.0.1 |

> 已在 JDK 25 LTS（`25.0.5.1`）通过 `mvn clean verify` 全量构建、单元测试与启动/页面回归验证；应用启动可正常进入 Spring 上下文与 Banner 输出，连接本地 MySQL 需按环境提供 `DB_PASSWORD`。2026-12-31 追加 Lombok 1.18.48 统一、MyBatis-Plus 3.5.19 全量分页替换与全部 Mapper 继承 `BaseMapper`。

## 安全框架迁移（Shiro → Spring Security）

项目已将安全层由 Apache Shiro 3.0.2 完整迁移至 **Spring Security 7.2.1 + Session**，保留原有登录业务逻辑与旧密码算法：

| 能力 | 迁移前（Shiro） | 迁移后（Spring Security） |
|------|----------------|---------------------------|
| 登录认证 | `UserRealm` + `UsernamePasswordToken` | `BastionAuthenticationProvider` 复用 `SysLoginService`（保留验证码、密码重试锁定、用户/角色状态校验、登录日志） |
| 密码算法 | `MD5(loginName+password+salt)` | 原样保留，已有账号无需重置密码 |
| 会话与在线用户 | `OnlineSessionDAO` + `sys_user_online` 表（序列化会话同步 DB） | 标准 `HttpSession` + `SessionRegistry`（内存实时枚举在线用户，已移除 `sys_user_online` 表） |
| 单设备登录 / 强退 | `KickoutSessionFilter`、`OnlineSessionFilter` | `maximumSessions` + `ConcurrentSessionFilter` + `SessionRegistry.expireNow()` |
| 方法级权限 | `@RequiresPermissions`（117 处） | `@PreAuthorize("@ss.hasPermi('...')")`（管理员支持 `*:*:*` 通配） |
| 模板按钮权限 | `shiro:hasPermission`（12 个模板 42 处） | `th:if="${@permission.isPermitted('...')}"`，保留 `permission.hasPermi` 用法 |
| RememberMe | `CustomCookieRememberMeManager` | `TokenBasedRememberMeServices`（`bastion-boot-remember-me` Cookie，默认 30 天） |
| 验证码 / CSRF | `CaptchaValidateFilter` / `CsrfValidateFilter` | `CaptchaService`（登录/注册接口校验）；CSRF 过滤器默认开启，前端 POST 自动携带 `X-CSRF-Token` |
| 本地缓存 | Shiro Cache / EhCache | Caffeine（`CacheUtils` 字典/参数缓存、权限缓存、登录重试缓存） |
| 配置项 | `shiro.*` | `bastion.security.*`（登录地址、验证码、RememberMe、最大会话数等） |

安全配置项（`application.yml` 的 `bastion.security`）：

| 配置项 | 说明 | 默认值 |
|--------|------|--------|
| `bastion.security.login-url` / `unauthorized-url` / `index-url` | 登录、无权限、首页地址 | `/manage/login` / `/manage/unauth` / `/manage/index` |
| `bastion.security.captcha-enabled` / `captcha-type` | 验证码开关与类型（math/char），可用 `BASTION_CAPTCHA_ENABLED` 覆盖 | `true` / `math` |
| `bastion.security.remember-me-enabled` | 是否开启记住我 | `true` |
| `bastion.security.remember-me-key` | RememberMe 签名密钥，生产务必设置固定值 `BASTION_REMEMBER_ME_KEY`；为空时使用本地持久化密钥 `~/.bastion-boot/remember-me.key`（可用 `BASTION_REMEMBER_ME_KEY_FILE` 指定路径，重启后复用） | 空 |
| `bastion.security.remember-me-validity-days` | 记住我有效期（天） | `30` |
| `bastion.security.max-session` | 同一用户最大会话数，`-1` 不限制，`1` 为单设备登录（后登录踢出前者），可用 `BASTION_MAX_SESSION` 覆盖 | `-1` |
| `csrf.enabled` / `csrf.whites` | CSRF 校验开关与白名单（POST 需携带 `X-CSRF-Token`，登录/注册接口除外；退出登录为 POST） | `true` / `/druid` |
| `bastion.security.require-remember-me-key` | 生产环境强制检查固定 RememberMe 密钥，未配置则启动失败 | `false` |
| `bastion.security.login-max-attempts-per-ip` | 单 IP 10 分钟内最大登录失败次数（单机内存 / 多实例 Redis 共享） | `30` |
| `bastion.cluster.mode` | 部署模式：`single`（默认，无需 Redis）/ `cluster`（多实例，需 Redis） | `single` |
| `bastion.security.hsts-enabled` | HTTPS 环境开启 HSTS 响应头 | `false` |

> 会话 Cookie 默认 `HttpOnly`、`SameSite=Lax`，超时 30 分钟；登录后通过 `changeSessionId` 防护会话固定攻击。

## 前端技术栈升级（2026-12-31）

后台前端已完成 **A 层（低风险库）+ B 层（Bootstrap 5 / Font Awesome 6）** 全面升级，所有静态资源均为本地化部署，无外网 CDN 依赖。

### A 层：基础库升级

| 库 | 升级前 | 升级后 | 说明 |
|----|--------|--------|------|
| jQuery | 3.7.1 | **3.8.0** | 3.x 最新安全补丁（修复 ReDoS），保留 jQuery 插件生态 |
| jQuery Validation | 1.21.0 | **1.22.1** | 兼容 jQuery 4 验证体系，自定义中文消息与扩展规则保留 |
| Layui | 2.8.18 | **2.14.0** | 修复 table/tree/layer XSS 与原型污染 |
| bootstrap-table | 1.24.1 | **1.28.0** | 主库、中文语言包、mobile/export 及全部在用扩展同步升级 |
| ECharts | 4.2.1 | **6.1.0** | 统一 `echarts.min.js`，监控图表能力升级 |
| Summernote | 0.8.18 | **0.10.2** | 采用 `summernote-bs5` 构建，修复粘贴/拖放脚本执行风险 |
| Select2 | 4.0.13 | **4.2.0** | 安全与无障碍修复，主题样式做兼容适配 |

### B 层：Bootstrap 5 与 Font Awesome 6 迁移

| 项目 | 升级前 | 升级后 |
|------|--------|--------|
| Bootstrap CSS / JS | 3.4.1（jQuery 插件） | **5.3.9**（原生组件 + 内置 Popper `bootstrap.bundle.min.js`） |
| Font Awesome | 4.7.0 | **6.7.2 LTS**（`all.min.css` + `v4-font-face` + `v4-shims`；命中 v4 映射的图标保留官方 `.fa` 写法，其余迁移为 `.fa-solid`） |
| 模板与自研 JS | `data-toggle` / `pull-right` / `col-xs-*` / `input-group-addon` | 批量迁移至 `data-bs-*` / `float-end` / `col-*` / `input-group-text` 等 BS5 原生写法 |
| 图标选择器 | 451 个 FA4 图标 | **1390 个 FA6 图标**，新增按名称实时搜索 |
| jQuery 废弃 API | `$.isArray` / `$.trim` / `.bind()` | 替换为 `Array.isArray` / `String.prototype.trim` / `.on()` |

为保护既有后台业务与第三方插件（bootstrap-select、bootstrap-datetimepicker、bootstrap-fileinput、bootstrap-table-tree 等）不因一次性重写而失效，提供两个显式兼容层：

- `css/bootstrap3-compat.css`：在 Bootstrap 5 之上恢复 BS3 `.row` 块级 clearfix + float 栅格（消除查询区与表格大片空白、页签栏按钮错位），并补齐组件类名、链接下划线与 metisMenu `.collapse.in` 折叠兼容。
- `js/bootstrap5-bridge.js`：将遗留 `data-*` 自动映射为 `data-bs-*`，为 jQuery 恢复 `$.fn.modal/tab/collapse/dropdown/tooltip/popover` 代理方法，并补回 bootstrap-table 1.28 移除的全局 `TABLE_EVENTS` 常量。

### BS5 布局兼容修复（回归验证）

- **登录分栏**：BS5 `.row` 自带 `flex-wrap: wrap`，与登录主题 `52% + 48%` 再加 `40px` 间距冲突导致两列换行；`login-theme.css` 显式设置 `flex-wrap: nowrap` 与 `flex: 1 1 0`，恢复品牌文字在左、登录卡片在右。
- **表单栅格**：BS5 移除 `form-horizontal` 且 `col-*` 改为 flex，导致 `.form-group` 内标签与输入框上下堆叠、说明文字粘连；compat 层恢复 `.form-horizontal .form-group [class*="col-"]{float:left}`，并将 `col-sm-offset-*` 批量迁移为 `offset-sm-*`。
- **侧栏菜单**：BS5 `.nav` 默认 flex 与 `metisMenu` 的 `.collapse.in` 不兼容，compat 层恢复 `#side-menu` 块级布局及 `.collapse.in{display:block}`，修复菜单点击后快速收缩。
- **链接下划线**：BS5 默认给 `<a>` 添加下划线，compat 层恢复 BS3 默认无下划线、hover 显示下划线的行为。
- **顶部横向菜单与 tab 栏**：BS5 响应式工具类 `.d-sm-block`（`display:block!important`）覆盖了 `index-topnav.html` 的 `.navbar-toolbar{display:flex}`，导致一级菜单纵向堆叠并溢出到下方页签栏，与 tab 与左右滚动按钮重叠；现改为 `display:flex!important` 并限制 `#navMenu` 高度 50px，同时统一页签胶囊样式与 `*-tech.css?v=20261231` 缓存参数。
- **i18n 词典顺序**（`foundry-boot`）：将 `window.__I18N_DICT__` 与 `i18n-client.js` 前移至 `<head>`，修复角色新增等页面顶层校验规则在脚本加载前调用 `t()` 的 `ReferenceError`。

**全页面回归（2026-12-31 终版）**：四项目共 93 个页面（全部菜单页、表单页、监控页、门户页与图标选择器）逐一通过宽度溢出（0px）、表单标签/控件并排、链接下划线（0）、FA6 字体加载与 JS 零异常检查；`docs/images/` 与登录分栏、门户配置、个人资料等截图已按最终效果更新。回归用例：构建与单测 4/4、HTTP 46/46、登录/菜单/布局 52/52、逐级菜单点击切换 70/70、顶部横向菜单与 tab 专项 46/46、功能与边界（查询/CSRF/layer 弹窗）24/24。

> 弹窗内核 `layer 3.7.0` 与多标签 iframe 架构保持稳定，避免高风险交互重构；`docs/images/` 中的系统截图均采集自升级后的真实运行环境。

## Lombok 与 MyBatis-Plus 支持（2026-12-31）

- **Lombok 1.18.48**：四项目统一版本；实体/VO/DTO 使用 `@Data`（继承基类时配 `@EqualsAndHashCode(callSuper = true)`），日志统一 `@Slf4j`；`@Builder` 仅用于代码内构造的 DTO，避免破坏 MyBatis/Jackson 依赖的无参构造。
- **MyBatis-Plus 3.5.19 分页**：已彻底移除 PageHelper（依赖、配置与全部 API 调用），分页改由 `MybatisPlusInterceptor` + `PaginationInnerInterceptor`（MySQL 方言，`maxLimit=500`）承担；`PageUtils` 构建 MP `Page`（排序经 `SqlUtil` 校验后转为 `OrderItem`），`PageParamInterceptor` 将线程上下文 `Page` 注入查询参数，`BaseController.getDataTable` 从 `Page.total` 取总数。`pageSize` 上限 500、页码下限 1，非法 `orderByColumn` 以业务异常拒绝。
- **Mapper 全部继承 BaseMapper**：本项目 **14 个业务 Mapper** 全部继承 `BaseMapper<Entity>`，**10 个单主键实体**标注 `@TableId`（复合主键关联表除外）；新代码可直接使用 `selectById` / `selectList` / `insert` / `updateById` / `deleteById` 与 `LambdaQueryWrapper`，无需编写 XML。
- **兼容性**：存量 **14 个 Mapper XML / 123 条 SQL / 14 处 `startPage()`** 调用零改动，分页、排序、条件过滤与注入防护行为均已回归验证。

新功能推荐写法（无需 XML）：

```java
// 实体：@Data + @TableName("biz_xxx") + 主键 @TableId(value = "id", type = IdType.AUTO)
// Mapper：public interface BizXxxMapper extends BaseMapper<BizXxx> {}

Page<BizXxx> page = new Page<>(1, 10);
bizXxxMapper.selectPage(page, Wrappers.<BizXxx>lambdaQuery()
        .like(BizXxx::getName, keyword)
        .orderByDesc(BizXxx::getCreateTime));
```

## 内置功能

1. 用户管理：系统用户配置与维护
2. 部门管理：组织机构树形管理，支持数据权限
3. 菜单管理：系统菜单、操作权限、按钮权限标识配置
4. 角色管理：角色菜单权限分配与数据范围划分
5. 字典管理：常用固定数据维护
6. 参数管理：系统动态参数配置
7. 通知公告：公告发布与已读状态跟踪
8. 操作日志：正常操作与异常日志记录查询
9. 登录日志：登录记录与异常登录查询
10. 在线用户：当前活跃用户状态监控
11. 服务监控：CPU、内存、磁盘、JVM 等运行指标
12. 缓存监控：缓存查询与清理
13. 连接池监控：数据库连接池状态与慢 SQL 分析

后台界面支持中英文切换（`static/bastion/js/admin-i18n.js` 词典实时翻译），登录/注册页品牌文案可通过「系统管理 → 参数设置」中的 `login.*` 参数配置。

## 模块结构

```
Bastion Boot
├── bastion-boot-core      核心底座：通用工具 + 框架层(Spring Security 安全/AOP/配置) + 系统业务(domain/mapper/service)
├── bastion-boot-manage    后台管理：后台 Controller + 后台页面模板 + 静态资源
└── bastion-boot-starter   启动入口：唯一启动类 + 全局配置，聚合 bastion-boot-manage
```

依赖关系：`bastion-boot-starter → bastion-boot-manage → bastion-boot-core`。

| 模块 | Maven 坐标 | 产物 |
|------|------------|------|
| 父工程 | `com.bastion:bastion-boot:1.0.0` | `pom` |
| 核心底座 | `com.bastion:bastion-boot-core` | `bastion-boot-core.jar` |
| 后台管理 | `com.bastion:bastion-boot-manage` | `bastion-boot-manage.jar` |
| 启动入口 | `com.bastion:bastion-boot-starter` | `bastion-boot-starter/target/bastion-boot-starter.jar` |

## 快速开始

### 环境要求

- JDK 25 LTS（已在 `25.0.5.1` 完成 `mvn clean verify` 全量构建、11 个单元测试与启动/页面回归验证）
- Maven 3.6+
- MySQL 8.0+

### 配置

数据库口令通过环境变量 `DB_PASSWORD` 注入，不写入配置文件；其他连接参数可用 `DB_URL` / `DB_USER` 覆盖。生产环境务必同时设置 `DRUID_PASSWORD`、`DRUID_ALLOW` 与 `BASTION_REMEMBER_ME_KEY`，并开启 `BASTION_REQUIRE_REMEMBER_ME_KEY=true` 实现启动 fail-fast；详见 `.env.example`。

```bash
export DB_URL="jdbc:mysql://localhost:3306/bastion?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=false&serverTimezone=GMT%2B8&allowPublicKeyRetrieval=true"
export DB_USER=root
export DB_PASSWORD=your_password
```

### 初始化数据库

SQL 脚本位于 `sql/` 目录：

| 脚本 | 说明 |
|------|------|
| `sql/bastion_schema.sql` | 幂等建表脚本（15 张系统基础表，`CREATE TABLE IF NOT EXISTS`，可安全重跑） |
| `sql/bastion_schema_drop.sql` | 仅开发环境使用的清库脚本（**切勿在生产执行**） |
| `sql/migrations/V2__bcrypt_password.sql` | 已有数据库升级：扩容 `sys_user.password` 至 100 以容纳 BCrypt 哈希 |
| `sql/bastion_data.sql` | 初始化数据（菜单权限、字典、参数等系统基础数据） |

```bash
mysql -uroot -p -e "CREATE DATABASE bastion DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;"
mysql -uroot -p bastion < sql/bastion_schema.sql
mysql -uroot -p bastion < sql/bastion_data.sql
```

> 已有数据库升级：执行 `sql/migrations/V2__bcrypt_password.sql` 扩容密码字段；建表脚本已改为 `CREATE TABLE IF NOT EXISTS`，不再带 `drop table`，可安全重跑。

### 构建与启动

```bash
# 需使用 JDK 25 LTS（JAVA_HOME 指向 JDK 25）
mvn clean package -DskipTests
java -jar bastion-boot-starter/target/bastion-boot-starter.jar
```

或在 IDEA 中直接运行 `com.bastion.BastionApplication` 主类。

默认账号：`admin / 123456`（演示库口令与登录口令一致，生产请修改）

生产部署可使用 `bastion.sh` / `bastion.bat`（start / stop / restart / status），默认启动同目录下的 `bastion-boot-starter.jar`，已预置 G1GC、2G 堆、OOM 退出等 JVM 参数；Docker 部署见 `Dockerfile` 与 `docker-compose.yml`（`./install.sh init` 可一键生成 `.env`、构建并启动容器）。

## 脚手架复用清单

本系统按**单租户**设计：一个项目一套部署。基于本脚手架创建新项目时，按以下清单替换即可，无需改动代码结构。

### 1. 工程标识

| 位置 | 说明 |
|------|------|
| 根 `pom.xml` | `artifactId` / `name` / `description`（当前为 `bastion-boot`） |
| 各子模块 `pom.xml` | `parent` 中的父工程坐标 |
| Java 包名 | 当前为 `com.bastion`，可按项目重命名 |
| `application.yml` | `bastion.name`、`bastion.version`、`bastion.profile` |
| `banner.txt` | 启动 Banner 文案 |

### 2. 数据库

```bash
mysql -uroot -p -e "CREATE DATABASE bastion DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;"
mysql -uroot -p bastion < sql/bastion_schema.sql
mysql -uroot -p bastion < sql/bastion_data.sql
```

> 已有数据库升级：执行 `sql/migrations/V2__bcrypt_password.sql` 扩容密码字段；建表脚本已改为 `CREATE TABLE IF NOT EXISTS`，不再带 `drop table`，可安全重跑。

修改 `bastion-boot-starter/src/main/resources/application-druid.yml` 中 `master.url` 的库名（如 `bastion` 改为项目专属库名）。

### 3. 品牌文案

登录/注册页的品牌名、标语、能力列表已配置化，登录后台在「系统管理 → 参数设置」中维护以下参数即可（每种语言一个键，未配置时回退内置默认值）：

| 参数键 | 说明 |
|--------|------|
| `login.brand` / `login.brand.en` | 品牌名称（中文/英文） |
| `login.slogan` / `login.slogan.en` | 标语（中文/英文） |
| `login.capabilities` / `login.capabilities.en` | 能力列表，每行一条（中文/英文） |

其余文案位置加了 `<!-- BRAND -->` 注释标记，全局搜索 `BRAND` 即可定位：

| 文件 | 位置 |
|------|------|
| `templates/login.html` | 页面标题、description、Logo 文字、欢迎语 |
| `templates/register.html` | 页面标题、description、Logo 文字、欢迎语 |
| `templates/index.html`、`index-topnav.html` | 页面标题 |
| `templates/main.html` | 系统介绍、平台能力文案 |
| `static/favicon.ico` | 浏览器图标（如需定制） |

### 4. 初始数据

登录后台后在「系统管理」中维护用户、角色、菜单、部门、字典与参数。

## 安全加固与代码独立性

代码为完全独立的 Bastion 体系：

**关于 `rx` / `ry`**：它们是 SVG 规范的标准几何属性（`<rect>`、`<ellipse>` 的水平/垂直圆角半径，源自 radius-x / radius-y；`<radialGradient>` 的焦点属性 `fx` / `fy` 同为 SVG 标准属性），必须保持标准写法（如 `rx="1"`、`ry='1.15'`），否则浏览器不识别圆角、图元退化为直角。`bastion`、`country`、`matrix` 等单词内部包含 `ry` / `rx` 的同样不改；第三方压缩库（`echarts-all.min.js`）与二进制内部数据不属项目自有代码。可用以下命令一键校验（无输出即 PASS）：


| 加固项 | 实现 | 配置项 |
|--------|------|--------|
| XSS 过滤 | `xss.urlPatterns` 对齐真实后台路径 `/manage/*`，排除上传与登录/注册 | `xss.enabled` / `xss.excludes` / `xss.urlPatterns` |
| 异常外泄防护 | 未知异常默认返回「系统繁忙，请稍后重试」，堆栈仅写日志；业务异常保留明确提示 | `bastion.security.expose-exception-detail`（默认 `false`） |
| Druid 监控台 | 默认仅 `127.0.0.1` 访问，非默认账号与非弱口令默认值，禁用多语句执行 | `DRUID_ALLOW` / `DRUID_USERNAME` / `DRUID_PASSWORD` / `DRUID_STAT_VIEW_ENABLED` |
| 优雅停机 | 应用关闭时由 `ShutdownManager` 执行资源清理 | 内置 |
| 认证与会话 | Spring Security Session 认证，Cookie `HttpOnly` + `SameSite=Lax`，登录后 `changeSessionId` 防会话固定 | `bastion.security.*` / `server.servlet.session.*` |
| 方法级权限 | `@PreAuthorize("@ss.hasPermi('...')")`，管理员 `*:*:*` 通配，拒绝时按 Ajax/页面分别返回 JSON 或无权限页 | `bastion.security.*` |
| 在线用户与强退 | `SessionRegistry` 实时维护在线会话，支持单设备踢出与管理员强制下线 | `bastion.security.max-session` |
| RememberMe | `TokenBasedRememberMeServices`，生产请设置固定密钥 `BASTION_REMEMBER_ME_KEY` | `bastion.security.remember-me-*` |
| CSRF 校验 | 默认开启，校验 `X-CSRF-Token` 与 Session 令牌；退出登录为 POST | `csrf.enabled` / `csrf.whites` |
| 生产模板缓存 | 默认开启，开发调试可设 `THYMELEAF_CACHE=false` | `THYMELEAF_CACHE` |

## 部署模式：单机默认 / 多实例开关

项目通过 `bastion.cluster.mode` 与 `application-cluster.yml` 支持双模式，**默认单实例启动完全不连接 Redis**：

| 能力 | `single`（默认） | `cluster`（多实例） |
|------|------------------|---------------------|
| 会话存储 | 容器 HttpSession（内存） | Spring Session Redis（`bastion:session:*`） |
| 在线用户 / 并发会话 / 强退 | `SessionRegistryImpl` + `LocalOnlineUserProvider` | `SpringSessionBackedSessionRegistry` + `RedisOnlineUserProvider`（跨节点可见与强退） |
| 字典/参数/权限/重试计数/IP 限流 | `CaffeineCacheStore` | `RedisCacheStore`（`bastion:cache:*` 共享） |
| 文件上传 | 本地磁盘 `${BASTION_UPLOAD_PATH}` | 需挂载共享卷（NFS / 云盘）或对接对象存储 |
| 外部依赖 | 仅 MySQL | MySQL + Redis |

**切换为多实例**：
1. 启动 Redis（如 `docker compose --profile cluster up -d redis`）；
2. 启动每个应用实例时激活 `cluster` profile 与开关：
   ```bash
   BASTION_CLUSTER_MODE=cluster REDIS_HOST=... REDIS_PORT=6379 \
     java -jar bastion-boot-starter.jar --spring.profiles.active=druid,cluster --bastion.cluster.mode=cluster
   ```
3. 所有实例指向同一 MySQL 与 Redis；`BASTION_UPLOAD_PATH` 指向共享存储；
4. 前置负载均衡开启会话保持并非必须（会话已共享），但需透传 `X-Forwarded-For` 以便 IP 限流准确。

**取舍**：多实例模式比单机多一个 Redis 依赖与共享文件存储要求，但避免将来业务扩容时重写会话与缓存层；默认关闭保证脚手架零成本本地开发。

## 数据库迁移与日志

- **Flyway**：`bastion-boot-starter/src/main/resources/db/migration/` 下 `V1__init.sql`（完整表结构与基础数据）、`V2__bcrypt_password.sql`（密码列扩容）。启动自动执行；对已有库配置 `baseline-on-migrate=true`、`baseline-version=1`，只会补跑 V2。手动初始化脚本仍保留于 `sql/`，`sql/bastion_schema_drop.sql` 仅开发重置用。
- **结构化日志**：`logback-spring.xml` 输出 JSON（含 `traceId`），同时写入 `${BASTION_LOG_PATH:-./logs}/bastion-boot-starter.log` 并按天滚动；`TraceIdFilter` 写入 MDC 与响应头 `X-Request-Id`。
- **安全响应头**：`X-Content-Type-Options: nosniff`、`X-Frame-Options: SAMEORIGIN`、`Referrer-Policy`、`Permissions-Policy`；HTTPS 环境可设 `BASTION_HSTS_ENABLED=true` 开启 HSTS（CSP 因历史内联脚本建议在前置 Nginx 按策略配置）。

## 运行参数与性能

| 优化项 | 配置 / 实现 |
|--------|-------------|
| 虚拟线程 | `spring.threads.virtual.enabled=true`，降低并发线程内存开销 |
| Tomcat | `max-connections=10000`、`accept-count=1000`、`threads.max=400` |
| Druid | `maxActive=100`、`initialSize=5`、`minIdle=10` |
| JVM | G1GC、初始/最大堆 2048m、`ExitOnOutOfMemoryError`、`DisableExplicitGC` |
| 日志 | 生产级别 `info`，JSON 结构化输出 + `traceId` + 滚动文件 |
| 健康检查 | Actuator `/actuator/health`、`/actuator/info`，Dockerfile 已配置 HEALTHCHECK |

## 多语言（国际化）

系统内置后台中英文双语（默认中文），语言识别与切换规则：

- **识别优先级**：`?lang=zh|en` → Session/Cookie（`bastion_lang`）→ 浏览器 `Accept-Language` → 网关/代理国家请求头（`CF-IPCountry`、`CloudFront-Viewer-Country`、`X-Country-Code`、`X-Region-Code`）→ 服务器默认 Locale → 默认语言 `zh`。
- **登录/注册入口**固定默认语言（中文），避免英文浏览器直接打开登录页变英文；通过 `?lang=en` 显式切换仍生效。进入后台后按访问环境自动识别。
- **切换入口**：登录页与首页顶栏提供语言下拉框；切换后写入 Session 与 `bastion_lang` Cookie，后续请求持续生效。
- **翻译来源**：
  - 服务端校验/异常消息：`bastion-boot-core/src/main/resources/i18n/messages.properties` 与 `messages_en.properties`（由 `MessageUtils` 按当前 Locale 解析）。
  - 后台页面文案：`static/bastion/js/admin-i18n.js` 词典实时翻译（覆盖菜单、按钮、表单标签、校验提示、弹窗与表格分页）；新增页面文案可在该词典增量补充。
  - 登录/注册页品牌文案：由 `sys_config` 的 `login.*.zh` / `login.*.en` 参数提供，可在「系统管理 → 登录页配置」中维护。
  - 后台菜单/目录英文名：由 `sys_menu_i18n` 表提供，非默认语言访问时自动替换菜单名称；未配置翻译的菜单回退中文。

**新增语言（如日语 `ja`）**：
1. `application.yml` 的 `bastion.i18n.locales` 增加 `ja`（`code` / `tag` / `label`）；如需覆盖自动识别，可配置 `bastion.i18n.server-default-lang` 或 `region-languages`。
2. `bastion-boot-core/src/main/resources/i18n/` 增加 `messages_ja.properties`。
3. `static/bastion/js/admin-i18n.js` 增量补充日语词条；登录页文案按 `login.*.ja` 维护。

新增语言无需修改表结构或 Java 代码（按需在 `sys_menu_i18n` 录入对应语言的菜单名即可）。当前项目只保留后台管理国际化，不包含门户 URL 前缀语言、CMS 内容多语言翻译表与多币种价格换算。

## 数据权限

系统通过 `@DataScope` 注解结合 AOP 切面实现数据权限过滤，支持五级数据范围：

- 全部数据权限
- 自定义数据权限
- 本部门数据权限
- 本部门及以下数据权限
- 仅本人数据权限

超级管理员不受数据权限限制。

## 当前裁剪状态与扩展

- 数据库脚本为 15 张系统基础表，代码与初始化数据保持一致；
- 安全层已完成 Spring Security 改造并回归验证：登录/退出、密码重试锁定与解锁、权限拒绝与管理员通配、模板按钮显隐、单设备踢人、强制下线、记住我、验证码、CSRF、注册、修改密码、在线用户与缓存监控。
- 后台国际化能力（中英文自动识别与切换、`messages*.properties` 服务端消息、`admin-i18n.js` 前端词典、`login.*.zh/en` 登录页配置）与 `bastion-dev_springboot4` 的非 CMS 部分保持一致；门户/栏目/内容多语言与多币种未迁移。
- 生产安全加固：BCrypt 密码平滑升级（旧 MD5 首次登录自动升级）、CSRF 默认开启、POST 登出、单 IP 登录失败限流、Actuator 健康检查、生产密钥启动 fail-fast、DataScope 白名单校验与角色权限批量查询。
- 已内置 11 个单元测试（7 个测试类：密码升级、权限通配、数据权限白名单、缓存存储、登录限流、JSON 日期一致性、MyBatis-Plus 能力）与 GitHub Actions CI（`mvn -B verify`）；本地验证执行 `mvn clean verify`。
- 如需扩展业务能力，建议新增独立可选模块（如 `bastion-cms`、`bastion-portal`）并挂载到 `bastion-boot-starter`，避免污染核心底座。

## 验证与测试

最近一次完整验证（2026-12-31，JDK 25 LTS `25.0.5.1`）：

| 用例组 | 覆盖内容 | 结果 |
|--------|----------|------|
| 构建与单元测试 | `mvn -o -B clean verify`（7 个测试类 / 11 个用例，含 `LoginUserTest`、`MybatisPlusCapabilityTest`） | 通过 |
| 启动冒烟 | fat jar 启动，日志 `Started BastionApplication`，`/actuator/health` 返回 `UP` | 通过 |
| HTTP 与分页 | 健康检查、库版本特征、FA6 `wOF2` 字体魔数、列表接口真实分页（`total`/`rows`） | 46/46 + 35/35（四项目合计） |
| 登录与菜单 | 登录、验证码、CSRF、表单校验、左右分栏、菜单展开/折叠、无下划线 | 52/52（四项目合计） |
| 全页面巡检 | 本项目 16 个页面（全部菜单页、表单页、监控页与图标选择器）宽度溢出、表单对齐、FA6 字体、JS 零异常 | 16/16（BAD=0） |
| 逐级菜单点击 | 真实点击切换 12 个功能菜单 | 70/70（四项目合计） |
| 顶部横向菜单与 tab | 单行 flex、不溢出、多 tab 切换、滚动按钮边界 | 46/46（四项目合计） |
| 功能与边界 | 表格加载、查询边界、CSRF、layer 弹窗、`pageNum`/`pageSize` 边界、排序注入拒绝 | 24/24 + 38/38（四项目合计） |

快速验证命令：

```bash
mvn -o -B clean verify                       # 编译 + 单元测试
java -jar bastion-boot-starter/target/bastion-boot-starter.jar # 启动后访问 http://127.0.0.1:8080/actuator/health
```

## 许可

本项目采用 [MIT License](LICENSE) 开源，版权归 `itorac`（2026）所有；完整的归属说明、项目来源与第三方组件许可清单见 [NOTICE](NOTICE)。

**授权范围**：可自由使用、复制、修改、合并、发布、分发、再授权及商业销售（包括闭源商业产品），无需支付许可费用。

**分发义务**：在分发本软件或其实质性部分（含修改后版本）时，须保留 `LICENSE` 中的版权声明与 MIT 许可正文，建议一并保留 `NOTICE`。

**免责声明**：软件按「现状」提供，不附带任何明示或暗示的担保（含适销性、特定用途适用性与不侵权保证），作者或版权持有人不承担由此产生的索赔与损害责任。

**贡献许可**：向本项目提交的源码、文档、Issue 与 Pull Request，默认以相同的 MIT 许可授权给项目及公众，除非另有书面声明。

**商标与名称**：MIT 许可不授予使用项目名称、标识或作者姓名进行背书与宣传的权利。

- 项目仓库：<https://github.com/itorac/bastion-boot>
- Maven 元数据：`pom.xml` 已声明 `<inceptionYear>`、`<url>`、`<licenses>`、`<developers>`、`<scm>`，发布至仓库时会自动携带 MIT 许可信息。
- 第三方依赖：Spring Boot、Spring Security、MyBatis、MyBatis-Plus、Druid、Thymeleaf、jQuery、Bootstrap 等依赖各自遵循其原始许可（多为 Apache-2.0 / MIT），详见 `NOTICE` 及各依赖随附许可；本项目 MIT 许可不覆盖第三方组件。
- 项目来源：`bastion-boot` 由同一作者基于 `foundry-boot` 演进而来，详见 `NOTICE`。
- 如需更换版权主体，同步修改 `LICENSE`、`NOTICE`、`README.md` 与 `pom.xml` 四处。
