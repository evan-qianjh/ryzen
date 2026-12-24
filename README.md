# 设计理念

Ryzen是一个事件驱动型微服务开发框架，旨在降低分布式系统的构建与维护成本，让开发者能够专注于业务本身，而不是反复解决基础设施与工程架构问题。开发者只需定义事件、发布事件和实现订阅者，就能按约定参与整个事件驱动体系。

# 项目目标

Ryzen希望逐步建设一套能够应用于真实业务项目的微服务基础框架：

**开箱可用**：提供清晰的项目结构与通用基础能力，减少从零搭建系统的重复工作。

**易于理解**：优先采用清晰、直接的设计，让开发者能够理解框架的实现，而不是只能调用封装好的接口。

**便于扩展**：通过明确的模块边界和统一的技术约定，支持业务能力持续增加。

**可靠运行**：重视消息交付、事务一致性、异常处理与故障恢复等分布式系统的基础问题。

**持续演进**：依托成熟的开源技术生态，在保持核心设计稳定的同时，允许具体实现随业务需求和技术发展而调整。

**服务真实业务**：不仅提供演示性质的代码模板，更致力于沉淀可以被实际业务项目采用、验证和持续改进的工程实践。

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
    - ryzen-console [Console]（同ryzen-user）
    - ryzen-manage [Manage] （同ryzen-user）
    - ryzen-partner [Partner] （同ryzen-user）
    - ryzen-ims [聚合聊天]
        - ryzen-ims-http [接口]
        - ryzen-ims-stream [事件流]
        - ryzen-ims-rpa-executor [执行器]
        - ryzen-ims-rpa-scheduler [调度器]
        - ryzen-ims-lib-entity [实体]
        - ryzen-ims-lib-model [模型]
        - ryzen-ims-lib-service [业务]

# 业务执行驱动方式

**按什么因素触发业务执行进行分类**

| 驱动方式 | 模块命名       | 说明                  | 事件角色      |
|----------|----------------|-----------------------|---------------|
| 请求驱动 | ryzen-*-http   | HTTP接口，遵循RESTful | 生产者        |
| 请求驱动 | ryzen-*-ws     | WebSocket接口         | 生产者        |
| 事件驱动 | ryzen-*-stream | 消费MQ消息            | 生产者/消费者 |
| 时间驱动 | ryzen-*-job    | 定时任务              | 生产者        |

# Controller前缀

| PATH                      | 说明                                                  |
|---------------------------|-------------------------------------------------------|
| /cli/**                   | 开发/运维使用                                         |
| /service/**               | 服务内部调用，一般不建议使用                          |
| /partner/open[/public]/** | 面向合作方-开放接口 (如支付宝/微信支付回调、三方通知) |
| /partner/app[/public]/**  | 面向合作方-应用接口 (如合作系统)                      |
| /user/app[/public]/**     | 面向用户-应用接口                                     |
| /user/open[/public]/**    | 面向用户-开放接口                                     |
| /manage/app[/public]/**   | 面向管理系统-开放接口                                 |
| /console/app[/public]/**  | 面向控制台-开放接口                                   |

# 域名规则

| 参与者         | 接入方式 | SDK请求                                                    | 网页无跨域请求                                         | Controller前缀 | 备注 |
|----------------|----------|------------------------------------------------------------|--------------------------------------------------------|----------------|------|
| 合作方 Partner | APP      | https://partner-appapi.qianjh.com/{service}/{partner}/xxx  | https://partner.qianjh.com/api/{service}/{partner}/xxx | /partner/app   |      |
| 合作方 Partner | OPEN     | https://partner-openapi.qianjh.com/{service}/{partner}/xxx |                                                        | /partner/open  |      |
| 用户端 User    | APP      | https://user-appapi.qianjh.com/{service}[/public]/xxx      | https://www.qianjh.com/api/{service}[/public]/xxx      | /user/app      |      |
| 用户端 User    | OPEN     | https://user-openapi.qianjh.com/{service}[/public]/xxx     |                                                        | /user/open     |      |
| 管理端 Manage  | APP      | https://manage-appapi.qianjh.com/{service}[/public]/xxx    | https://manage.qianjh.com/api/{service}[/public]/xxx   | /manage/app    |      |
| 控制台 Console | APP      | https://console-appapi.qianjh.com/{service}[/public]/xxx   | https://console.qianjh.com/api/{service}[/public]/xxx  | /console/app   |      |

# 代码公约

- 数据库表设计
    - 通常每张表都有：
        - created_time DATETIME DEFAULT CURRENT_TIMESTAMP NOT NULL
        - updated_time DATETIME NULL ON UPDATE CURRENT_TIMESTAMP
        - Java代码中用LocalDateTime
    - 表中的枚举请用varchar(?)或enum('A','B','C')枚举，而不是魔法数字
- 数据库表实体类 Entity
    - Spring Boot + MyBatis-Plus 通常使用贫血模型（Anemic Domain Model）
    - Spring Boot + JPA/Hibernate 通常使用充血模型（Rich Domain Model）
    - 本框架倾向于**贫血模型**，因此数据库表实体中不要出现表以外的字段。两种模型没有好坏之分，各有优缺点。
- 枚举：枚举应该具有自解释性
    - 接口请求/响应/事件模型中凡是涉及到字典，一律用枚举名称，不用数字枚举。例如NORMAL/EXPIRED/REVOKED，而不是0/1/2
- 逻辑删除
    - 先评估是否需要逻辑删除，如关联关系表物理删除也是不错的选择
    - 逻辑删除应改融入到状态枚举中，不要额外维护逻辑删除字段
- 数据库查询
    - （含连表查询）优先使用mybatis-plus/mybatis-plus-join，如果难以实现，在class Mapper上用注解实现，不用xml
    - 单表以外的复杂操作，不要在xxxService中直接操作，应该拔高一层去操作。例如：CreateAccountService.create() ->
      AccountService.create()/AccountSecretService.create()
- Controller层
    - 获取当前是谁请求，应从请求头获取网关传给下游的主体标识
    - 需要鉴权的接口请增加RequirePermission注解
- Service层
    - 应尽量做到跨Controller复用，不存在复用性的查询，应考虑在Controller层直接查。
    - 业务系统service面向oem的方法入参一般都含（oemId）。
    - 一般不用service.getById(id)，而是自己封装service.getById(oemId, id)，后者即支持按照oemId分库分表，又天然支持防越权攻击

# RESTful

核心思想：一切皆资源

应用 API用id、OPEN API用code

| 场景                  | METHOD | PATH                        | 参数                       | 解读                                                                        | 备注                                   |
|-----------------------|--------|-----------------------------|----------------------------|-----------------------------------------------------------------------------|----------------------------------------|
| 查询列表/分页查询     | GET    | /factorys?a=1&b=2           | RequestParam               | Resp\<List\<?>>、Resp\<OffsetPage\<?>>、Resp\<CursorPage\<?>>               |                                        |
| 获取指定              | GET    | /factory/{id/code}          | PathVariable               | “获取”的语义是根据【唯一性标识】“取”。                                      | 变体，官方:/factorys/{id}              |
| 查询单个              | GET    | /factory?a=1&b=2            | RequestParam               | “查询”是根据【条件】“查”                                                    | 变体，官方:/factorys?a=1&b=2           |
| 创建                  | POST   | /factory                    | RequestBody                |                                                                             | 变体，官方:/factorys，为了区分批量创建 |
| 批量创建              | POST   | /factorys 或 /batch-factory | RequestBody                |                                                                             |                                        |
| 全量修改-整个对象替换 | PUT    | /factory/{id/code}          | PathVariable + RequestBody | 全量修改，用的较少，一般用于管理后台对数据的维护                            |                                        |
| 全量修改-限定范围     | PUT    | /factory/{id/code}/status   | PathVariable + RequestBody | 全量修改，用的较少，一般用于应用API、OPEN API，限定修改范围，安全性更高     |                                        |
| 局部修改              | PATCH  | /factory/{id/code}          | PathVariable + RequestBody | 局部修改，未传的不修改，一般用于管理后台对数据的维护                        |                                        |
| 局部修改-限定范围     | PATCH  | /factory/{id/code}/status   | PathVariable + RequestBody | 局部修改，未传的不修改，一般用于应用API、OPEN API，限定修改范围，安全性更高 |                                        |
| 删除指定              | DELETE | /factory/{id/code}          | PathVariable               |                                                                             |                                        |

# 命名

- 命名的主体是名词，例如：order
- 名词“前”的是修饰、限定主体的，例如：factory_order
- 名词“后”的是延申、扩展主体的，例如：order_snapshot

# TODO

- 业务系统操作留痕

## License

[MIT © Ryzen-2027](./LICENSE)

## Author

Evan Qian

Email: qianjh@qq.com