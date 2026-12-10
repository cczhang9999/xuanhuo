# Fastjson 安全升级说明（1.2.83 → Fastjson2 2.0.62）

| 项 | 内容 |
|---|---|
| 升级前 | `com.alibaba:fastjson:1.2.83` |
| 升级后 | `com.alibaba:fastjson:2.0.62`（兼容包，底层 Fastjson2 引擎） |
| 升级方式 | **兼容模式**（包名仍为 `com.alibaba.fastjson`，业务代码几乎零改动） |
| 日期 | 2026-07-23 |

---

## 1. 升级背景

Fastjson 1.2.x 历史版本存在 AutoType 反序列化安全风险。官方推荐迁移至 Fastjson2：默认关闭 AutoType、性能更好、持续维护。

本项目采用官方推荐的 **兼容模式**：依赖版本升到 `2.0.62`，API 包名不变，降低大规模改 import 的回归成本。

---

## 2. 依赖变更

### 2.1 Maven（`pom.xml`）

```xml
<!-- 变更前 -->
<dependency>
    <groupId>com.alibaba</groupId>
    <artifactId>fastjson</artifactId>
    <version>1.2.83</version>
</dependency>

<!-- 变更后：兼容包，底层为 Fastjson2 -->
<dependency>
    <groupId>com.alibaba</groupId>
    <artifactId>fastjson</artifactId>
    <version>2.0.62</version>
</dependency>
```

> 若后续要切换到原生 API，可改为 `com.alibaba.fastjson2:fastjson2:2.0.62`，并将 import 改为 `com.alibaba.fastjson2.*`。

### 2.2 配置项

| 配置位置 | 配置 | 说明 |
|---|---|---|
| `application-prod.yml` | `fastjson.parser.safeMode: true` | 1.x 时代安全开关；**业务代码未读取该 YAML** |
| `manifests/uat|release/configmap.yaml` | 同上 | 同上 |

Fastjson2 **默认关闭 AutoType**，安全基线已覆盖原 safeMode 意图。配置暂保留，避免 ConfigMap 差异引发运维误判。

---

## 3. 影响范围梳理

### 3.1 规模

- 直接引用 `com.alibaba.fastjson.*` 的 Java 源文件：**约 170 个**
- 主要 API：`JSON` / `JSONObject` / `JSONArray` 的 `parse` / `parseObject` / `parseArray` / `toJSONString`
- 并存 JSON 库：Jackson（Spring MVC）、Hutool `JSONUtil`（部分接口）——与本次升级无冲突

### 3.2 按模块划分

| 模块 | 代表路径 | 典型用途 |
|---|---|---|
| 流程监听器 | `process/listener/**` | 解析流程表单 `detail`/`configuration`、外部回调、通知内容 |
| 流程 Controller | `process/controller/**` | 回滚、服务器上下线、域名、批量导入、统计 |
| 域名池 | `domainsPool/**` | CDN/DNS/证书/Jenkins/CMDB API 响应解析 |
| 工具类 | `util/**` | CMDB、HttpClient、签名、Telegram、Admin301 |
| 系统管理 | `system/controller/**` | 用户、报表参数、订单统计、Gitlab 配置 |
| IP 加白 | `ipAddWhite/**` | 接口结果解析、Jenkins 推送 |
| 切面/拦截器 | `aspect/**`、`interceptor/**` | 操作日志、请求统计、字段加密相关日志 |
| 定时任务 | `schedule/**`、`*Timer*` | 流程统计、证书池、权限定时 |

### 3.3 高关注代码点（兼容性风险）

| 风险级别 | 位置 | 用法 | 风险说明 |
|---|---|---|---|
| **高** | `util/Admin301Util.java` | `SerializerFeature.MapSortField` | 签名场景依赖 Map Key 排序；若序列化顺序变化会导致验签失败 |
| **高** | `process/listener/domain/configurate/*` | `@JSONField` + `TypeReference` | 蛇形字段映射与泛型反序列化；字段名错配会导致空值 |
| **高** | `vo/DomainInfoVO.java` | `@JSONField(name=...)` | 外部域名 API 字段映射 |
| **中** | 各 Listener 中 `JSONArray.parseArray(actLog.getDetail())` | 历史工单 JSON 落库再解析 | 1.x 写出的历史数据需能被 2.x 正确读回 |
| **中** | `ServerRecordController` 等 Redis 缓存 | `JSONObject.toJSONString` 写入 | 缓存结构兼容性；可先清缓存验证 |
| **中** | `CMDBUtil` / `ApiUtils` / Jenkins 回调 | `JSON.parse` 后强转 `Map` | 外部接口 JSON 形态多样 |
| **低** | 仅 `toJSONString` 打日志 | 日志序列化 | 一般不影响业务正确性 |
| **低** | `ReportParamConfigController` | 曾导入未使用的 `JSONToken` | 已清理无用 import |

---

## 4. 兼容性风险评估

### 4.1 行为差异（Fastjson1 → Fastjson2）

| 行为 | Fastjson 1.x | Fastjson2 / 兼容包 | 对本项目影响 |
|---|---|---|---|
| AutoType | 需 safeMode/白名单 | **默认关闭** | 正向：更安全；若曾依赖 `@type` 多态反序列化会失败（本项目未发现 `WriteClassName`/`SupportAutoType`） |
| 循环引用检测 | 默认开启 | 默认关闭 | 一般无环对象；若有自引用对象输出格式可能变化 |
| Smart Match（字段名模糊匹配） | 默认偏宽松 | 更严格 | 字段名不一致时可能解析为空，依赖 `@JSONField` 的点需重点测 |
| 默认 Feature | 多项默认开 | 多项默认关 | 兼容包尽量对齐；深度特性需实测 |
| `MapSortField` | 支持 | 兼容包保留；原生 API 对应 `JSONWriter.Feature.MapSortField` / `SortMapEntriesByKeys` | Admin301 签名必须回归 |
| 日期格式 | 多种默认策略 | 默认行为有差异 | 若有 Date 字段序列化到外部系统需核对 |

### 4.2 总体结论

- **推荐风险等级：中**（影响面广，但 API 使用以标准 parse/serialize 为主，无 AutoType 深度定制）。
- 兼容模式可将代码改动风险降到最低，但 **不能替代联调与历史数据回归**。
- 官方说明：兼容模式在深度使用场景不保证 100% 兼容，问题可反馈至 [fastjson2 issues](https://github.com/alibaba/fastjson2/issues)。

---

## 5. 已实施变更清单

1. `pom.xml`：`fastjson` `1.2.83` → `2.0.62`
2. `ReportParamConfigController.java`：删除未使用的 `JSONToken` import
3. `application-prod.yml`、UAT/Release ConfigMap：补充 Fastjson2 / safeMode 说明注释
4. 本文档：依赖梳理、风险、自测方案

---

## 6. 功能自测方案

### 6.1 编译与启动冒烟

- [ ] `mvn -DskipTests clean package` 编译通过
- [ ] 依赖树确认无残留 `fastjson:1.2.x`（`mvn dependency:tree \| findstr fastjson`）
- [ ] 应用在 test/uat 正常启动，无 `NoClassDefFoundError` / `ClassNotFoundException`
- [ ] 健康检查 / 登录接口可用

### 6.2 JSON 序列化 / 反序列化（基础）

| 编号 | 场景 | 操作 | 期望 |
|---|---|---|---|
| S1 | Bean → JSON | 任选带字段实体 `JSON.toJSONString(obj)` | 字段完整、无异常 |
| S2 | JSON → Bean | `JSON.parseObject(str, Xxx.class)` | 字段正确赋值 |
| S3 | JSON → List | `JSON.parseArray(str, Xxx.class)` | 列表长度与元素正确 |
| S4 | 动态 JSON | `JSONObject`/`JSONArray` get/put/嵌套 | 与升级前一致 |
| S5 | 泛型 | `DomainConfigurateResultTask` 的 `TypeReference` 解析 | 嵌套泛型字段非空且类型正确 |
| S6 | 注解映射 | `DomainInfoVO` / `DomainConfigurateParam` 蛇形字段 | `@JSONField` 映射正确 |

### 6.3 接口调用（HTTP / 外部系统）

| 编号 | 模块 | 建议用例 | 关注点 |
|---|---|---|---|
| A1 | 登录 / 用户 | `UserController` 相关 | `JSON.parse` 转 Map |
| A2 | 任务 / 流程 | 发起工单、审批、待办查询 | 表单 detail 读写 |
| A3 | 回滚 | `RollbackController` 列表与导出 | `parseArray` + Excel VO |
| A4 | CMDB | 服务器上/下线、同步 CMDB | `CMDBUtil` 解析 |
| A5 | 域名购买/配置 | 域名配置流程、NS 结果回调 | `@JSONField` + 外部 API |
| A6 | Admin301 | 301 列表查询（若环境可用） | **MapSortField 签名** |
| A7 | IP 加白 | 加白申请与结果查询 | `JSONObject.parseObject(result)` |
| A8 | 发布类 | DC Nexus / EbPay / BIB / 自动发布 | Jenkins 结果 JSON |
| A9 | CDN/证书池 | 证书查询、CDN 配置 | `ApiUtils` / Timer |
| A10 | 报表统计 | 系统参数统计、订单统计 | `JSONArray.parseArray` 入参 |

### 6.4 历史数据解析（重点）

历史数据多存于流程日志 `detail`、表单 `configuration`、Redis 缓存，由 1.x 写出。

| 编号 | 数据来源 | 操作 | 期望 |
|---|---|---|---|
| H1 | 已办结工单 `act_log.detail` | 打开详情 / 触发依赖 Listener 的查询接口 | 数组/对象解析成功，页面字段不丢 |
| H2 | 表单 `configuration` | 邮件内容、芒果信息、IDC 通知等 Listener | `JSONArray.parseArray(configuration)` 正常 |
| H3 | 进行中工单 | 审批推进、自动节点回调 | 读写 detail 往返一致 |
| H4 | Redis 统计缓存 | 访问服务器日统计等接口 | 命中或重建缓存后结果正确 |
| H5 | 导出历史报表 | 环境/项目/品类统计 Excel | `parseArray(..., ExcelVo.class)` 行数正确 |

**抽样建议**：每种主要流程（域名、服务器、发布、加白、CMDB）各抽 ≥3 条升级前已办结单做只读校验。

### 6.5 签名与顺序敏感场景

| 编号 | 场景 | 步骤 | 期望 |
|---|---|---|---|
| G1 | Admin301 签名 | 同一入参分别在升级前后（或对比固定用例）生成 body + MD5 | `sign` 一致或对端验签通过 |
| G2 | Map 有序输出 | `TreeMap` + `MapSortField` 输出字符串 | Key 按字典序 |

### 6.6 回归与异常观察

- [ ] 关键 24h 内无新增 `JSONException` / `JSONParseException` 尖刺
- [ ] Telegram / 邮件通知内容完整
- [ ] WebSocket 推送（如 DNS 解析、子系统审批）JSON 可解析
- [ ] 对比升级前后同一接口响应字段（可用 Postman / 录制流量）

### 6.7 建议测试顺序

```text
编译启动 → 登录冒烟 → 基础序列化抽测
  → 历史工单只读 → 进行中流程推进
  → 外部 API（CMDB / 域名 / Jenkins）
  → Admin301 签名 → 报表导出 → 观察日志 24h
```

---

## 7. 回滚方案

1. 将 `pom.xml` 中 `fastjson` 版本改回 `1.2.83`
2. 重新构建部署
3. 如有 Redis 中由 2.x 新写入且 1.x 读失败的缓存，清理相关 key 后重建

---

## 8. 后续建议（非本次必须）

1. 条件允许时逐步迁移到原生 `com.alibaba.fastjson2` API，减少兼容层不确定性  
2. 对 `Admin301Util` 增加固定入参的单元测试，锁定签名字符串  
3. 确认 YAML 中 `fastjson.parser.safeMode` 可在稳定运行一段时间后删除，避免误导  
4. 新代码优先避免 `JSON.parse` 无类型强转，改用 `parseObject(str, Type)`  

---

## 9. 参考

- [Fastjson1 升级指南（中文）](https://github.com/alibaba/fastjson2/blob/main/docs/fastjson_1_upgrade_cn.md)
- [Fastjson2 Features](https://alibaba.github.io/fastjson2/features_cn.html)
- [Maven: fastjson2 2.0.62](https://mvnrepository.com/artifact/com.alibaba.fastjson2/fastjson2/2.0.62)
