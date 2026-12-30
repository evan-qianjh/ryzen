# 设计理念

Ryzen 是一个事件驱动型微服务开发框架，旨在降低分布式系统的构建与维护成本，让开发者专注于业务本身，而不必反复处理基础设施与工程架构问题。开发者只需定义事件、发布事件并实现订阅者，即可按约定接入整个事件驱动体系。

# 项目目标

Ryzen 希望逐步建设一套能够应用于真实业务项目的微服务基础框架：

**开箱可用**：提供清晰的项目结构与通用基础能力，减少从零搭建系统的重复工作。

**易于理解**：优先采用清晰、直接的设计，让开发者能够理解框架的实现原理，而不仅是调用封装好的接口。

**便于扩展**：通过明确的模块边界和统一的技术约定，支持业务能力持续扩展。

**可靠运行**：重视消息交付、事务一致性、异常处理与故障恢复等分布式系统的基础问题。

**持续演进**：依托成熟的开源技术生态，在保持核心设计稳定的同时，允许具体实现随业务需求和技术发展而调整。

**服务真实业务**：不止于提供演示性质的代码模板，更致力于沉淀能够被实际业务项目采用、验证并持续改进的工程实践。

# 工程结构

- ryzen
    - docs
        - framework.drawio [框架设计图]
        - saas.drawio [SaaS模型设计图]
        - stream.drawio [事件模型设计图]
    - scripts
        - secure-storage-util.sh [密钥存储工具]
    - ryzen-framework [框架]
        - ryzen-framework-common [通用]
        - ryzen-framework-gateway [网关]
        - ryzen-framework-http [HTTP]
        - ryzen-framework-http-webmvc [HTTP-webmvc]
        - ryzen-framework-http-webflux [HTTP-webflux]
        - ryzen-framework-security [安全]
        - ryzen-framework-stream [事件流]
        - ryzen-framework-token [令牌]
        - ryzen-framework-websocket [WebSocket]
    - ryzen-plugin [插件]
        - ryzen-plugin-aliyun [阿里云]
        - ryzen-plugin-aliyun-oss [阿里云-OSS]
        - ryzen-plugin-aliyun-sms [阿里云-短信]
        - ryzen-plugin-oss [OSS]
        - ryzen-plugin-sms [短信]
    - ryzen-gateway [网关]
        - ryzen-gateway-console-app [Console APP]
        - ryzen-gateway-manage-app [Manage APP]
        - ryzen-gateway-partner-open [Partner OpenAPI]
        - ryzen-gateway-user-app [用户 APP]
        - ryzen-gateway-user-open [用户 OpenAPI]
    - ryzen-user [用户]
        - ryzen-user-http [HTTP接口]
        - ryzen-user-ws [WS接口]
        - ryzen-user-job [定时任务]
        - ryzen-user-stream [事件处理]
        - ryzen-user-lib-entity [数据库实体]
        - ryzen-user-lib-model [开放模型]
        - ryzen-user-lib-service [业务代码]
    - ryzen-console [Console]（同 ryzen-user）
    - ryzen-manage [Manage]（同 ryzen-user）
    - ryzen-partner [Partner]（同 ryzen-user）
    - ryzen-ims [聚合聊天]
        - ryzen-ims-http [接口]
        - ryzen-ims-stream [事件流]
        - ryzen-ims-rpa-executor [执行器]
        - ryzen-ims-rpa-scheduler [调度器]
        - ryzen-ims-lib-entity [实体]
        - ryzen-ims-lib-model [模型]
        - ryzen-ims-lib-service [业务]

# 业务执行驱动方式

**按触发业务执行的因素分类**

| 驱动方式 | 模块命名       | 说明                         | 事件角色      |
|----------|----------------|------------------------------|---------------|
| 请求驱动 | ryzen-*-http   | HTTP 接口，遵循 RESTful 规范 | 生产者        |
| 请求驱动 | ryzen-*-ws     | WebSocket 接口               | 生产者        |
| 事件驱动 | ryzen-*-stream | 消费 MQ 消息                 | 生产者/消费者 |
| 时间驱动 | ryzen-*-job    | 定时任务                     | 生产者        |

# Controller前缀

| PATH                      | 说明                                                      |
|---------------------------|-----------------------------------------------------------|
| /cli/**                   | 开发、运维使用                                            |
| /service/**               | 服务内部调用，一般不建议使用                              |
| /partner/open[/public]/** | 面向合作方的开放接口（如支付宝/微信支付回调、第三方通知） |
| /partner/app[/public]/**  | 面向合作方的应用接口（如合作系统）                        |
| /user/app[/public]/**     | 面向用户的应用接口                                        |
| /user/open[/public]/**    | 面向用户的开放接口                                        |
| /manage/app[/public]/**   | 面向管理系统的开放接口                                    |
| /console/app[/public]/**  | 面向控制台的开放接口                                      |

# 域名规则

| 参与者         | 接入方式 | SDK 请求                                                   | 网页无跨域请求                                         | Controller 前缀 | 备注 |
|----------------|----------|------------------------------------------------------------|--------------------------------------------------------|-----------------|------|
| 合作方 Partner | APP      | https://partner-appapi.qianjh.com/{service}/{partner}/xxx  | https://partner.qianjh.com/api/{service}/{partner}/xxx | /partner/app    |      |
| 合作方 Partner | OPEN     | https://partner-openapi.qianjh.com/{service}/{partner}/xxx |                                                        | /partner/open   |      |
| 用户端 User    | APP      | https://user-appapi.qianjh.com/{service}[/public]/xxx      | https://www.qianjh.com/api/{service}[/public]/xxx      | /user/app       |      |
| 用户端 User    | OPEN     | https://user-openapi.qianjh.com/{service}[/public]/xxx     |                                                        | /user/open      |      |
| 管理端 Manage  | APP      | https://manage-appapi.qianjh.com/{service}[/public]/xxx    | https://manage.qianjh.com/api/{service}[/public]/xxx   | /manage/app     |      |
| 控制台 Console | APP      | https://console-appapi.qianjh.com/{service}[/public]/xxx   | https://console.qianjh.com/api/{service}[/public]/xxx  | /console/app    |      |

# 代码公约

- 数据库表设计
    - 通常每张表包含：
        - created_time DATETIME DEFAULT CURRENT_TIMESTAMP NOT NULL
        - updated_time DATETIME NULL ON UPDATE CURRENT_TIMESTAMP
        - Java 代码中使用 LocalDateTime
    - 表中的枚举字段请使用 varchar(?) 或 enum('A','B','C')，不要使用魔法数字
- 数据库表实体类 Entity
    - Spring Boot + MyBatis-Plus 通常使用贫血模型（Anemic Domain Model）
    - Spring Boot + JPA/Hibernate 通常使用充血模型（Rich Domain Model）
    - 本框架倾向于**贫血模型**，因此数据库表实体中不应出现表结构以外的字段。两种模型并无优劣之分，各有适用场景。
- 枚举：枚举应具有自解释性
    - 接口请求、响应及事件模型中涉及字典值时，一律使用枚举名称而非数字，例如 NORMAL/EXPIRED/REVOKED，而不是 0/1/2
- 逻辑删除
    - 先评估是否需要逻辑删除；对于关联关系表，物理删除也是不错的选择
    - 逻辑删除是业务状态的一种特殊取值，而不是所有数据库表都必须拥有的独立字段。
- 数据库查询
    - （含连表查询）优先使用 MyBatis-Plus / mybatis-plus-join；若难以实现，可在 Mapper 类上通过注解实现，避免使用 XML
    - 涉及多表的复杂操作，不要在 XxxService 中直接处理，应上抽到更高层进行编排。例如：CreateAccountService.create() ->
      AccountService.create() / AccountSecretService.create()
    - 数据库有模糊查询需求，默认都是likeRight，不能用like。如果涉及到查询后四位等需求，需要把后四位单独抽出来作为字段建索引，不能用likeLeft
- Controller 层
    - 获取当前请求方身份时，应从请求头中读取网关传递给下游的主体标识
    - 需要鉴权的接口请添加 `RequirePermission` 注解
- Service 层
    - 应尽量做到跨 Controller 复用；不具备复用性的查询，可考虑直接在 Controller 层完成
    - 业务系统 Service 中面向 OEM 的方法，入参通常都包含 oemId
    - 一般不使用 service.getById(id)，而是封装 service.getById(oemId, id)；后者既支持按 oemId 分库分表，又天然具备防越权能力

# RESTful

核心思想：一切皆资源

应用 API 使用 id，OPEN API 使用 code

| 场景                  | METHOD | PATH                        | 参数                       | 解读                                                                           | 备注                                    |
|-----------------------|--------|-----------------------------|----------------------------|--------------------------------------------------------------------------------|-----------------------------------------|
| 查询列表/分页查询     | GET    | /factorys?a=1&b=2           | RequestParam               | Resp\<List\<?>>、Resp\<OffsetPage\<?>>、Resp\<CursorPage\<?>>                  |                                         |
| 获取指定              | GET    | /factory/{id/code}          | PathVariable               | “获取”意为根据【唯一性标识】取出资源                                           | 变体，官方：/factorys/{id}              |
| 查询单个              | GET    | /factory?a=1&b=2            | RequestParam               | “查询”意为根据【条件】查找资源                                                 | 变体，官方：/factorys?a=1&b=2           |
| 创建                  | POST   | /factory                    | RequestBody                |                                                                                | 变体，官方：/factorys，为了区分批量创建 |
| 批量创建              | POST   | /factorys 或 /batch-factory | RequestBody                |                                                                                |                                         |
| 全量修改-整个对象替换 | PUT    | /factory/{id/code}          | PathVariable + RequestBody | 全量修改，使用较少，一般用于管理后台对数据的维护                               |                                         |
| 全量修改-限定范围     | PUT    | /factory/{id/code}/status   | PathVariable + RequestBody | 全量修改，使用较少，一般用于应用 API、OPEN API，限定修改范围，安全性更高       |                                         |
| 局部修改              | PATCH  | /factory/{id/code}          | PathVariable + RequestBody | 局部修改，未传字段不修改，一般用于管理后台对数据的维护                         |                                         |
| 局部修改-限定范围     | PATCH  | /factory/{id/code}/status   | PathVariable + RequestBody | 局部修改，未传字段不修改，一般用于应用 API、OPEN API，限定修改范围，安全性更高 |                                         |
| 删除指定              | DELETE | /factory/{id/code}          | PathVariable               |                                                                                |                                         |

# 命名

- 命名的主体是名词，例如：order
- 名词之前的词用于修饰、限定主体，例如：factory_order
- 名词之后的词用于延伸、扩展主体，例如：order_snapshot

# TODO

- 业务系统操作留痕

## License

[MIT © Ryzen-2027](./LICENSE)

## Author

Evan Qian

Email: qianjh@qq.com
