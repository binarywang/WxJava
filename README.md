<div align="center">

# WxJava - 微信开发 Java SDK

微信服务端 `Java` 开发工具包，覆盖微信支付、公众号、小程序、企业微信、开放平台、视频号、微信小店等全场景。

[![Github](https://img.shields.io/github/stars/binarywang/WxJava?logo=github&style=flat&label=Stars)](https://github.com/binarywang/WxJava)
[![Gitee](https://gitee.com/binary/weixin-java-tools/badge/star.svg?theme=blue)](https://gitee.com/binary/weixin-java-tools)
[![GitCode](https://gitcode.com/binary/WxJava/star/badge.svg)](https://gitcode.com/binary/WxJava)

[![GitHub release](https://img.shields.io/github/release/binarywang/WxJava?label=Release)](https://github.com/binarywang/WxJava/releases)
[![Maven Central](https://img.shields.io/maven-central/v/com.github.binarywang/wx-java?label=Maven)](https://central.sonatype.com/artifact/com.github.binarywang/wx-java/versions)
[![Maven Tests](https://github.com/binarywang/WxJava/actions/workflows/maven-test.yml/badge.svg)](https://github.com/binarywang/WxJava/actions/workflows/maven-test.yml)
[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](https://opensource.org/licenses/Apache-2.0)
[![使用IntelliJ IDEA开发维护](https://img.shields.io/badge/IntelliJ%20IDEA-支持-blue.svg)](https://www.jetbrains.com/?from=WxJava-weixin-java-tools)
[![Ask DeepWiki](https://deepwiki.com/badge.svg)](https://deepwiki.com/binarywang/WxJava)

**[五分钟体验 AI 接入微信](docs/ai/quickstart.md)** · [复制业务需求](docs/ai/quickstart.md#选择业务需求) · [配置编程助手](docs/ai/quickstart.md#配置编程助手)

[AI 快速接入](#ai-快速接入) · [核心特性](#核心特性) · [模块选型](#模块选型) · [快速开始](#快速开始) · [AI 编程 SKILL](#ai-编程-skill) · [文档与资源](#文档与资源) · [社区交流](#社区交流) · [特别赞助](#特别赞助)

</div>

---

## AI 快速接入

在自己的业务项目中打开 AI 编程助手，复制下面的指令并替换业务需求。无需安装 Skill 即可阅读[接入指南](docs/ai/README.md)。

> 请阅读 https://github.com/binarywang/WxJava/blob/develop/docs/ai/README.md ，为当前项目接入小程序登录。先核对实际依赖版本，复用现有认证和用户绑定机制，完成配置、业务代码与 Mock 测试，运行编译和测试，列出待配置的环境变量及联调步骤。

- **小程序** · [登录](docs/ai/scenarios/miniapp-login.md) · [多租户登录](docs/ai/scenarios/multi-tenant.md) · [获取手机号](docs/ai/scenarios/miniapp-phone.md) · [订阅消息](docs/ai/scenarios/miniapp-subscribe.md) · [生成小程序码](docs/ai/scenarios/miniapp-code.md) · [文本内容安全](docs/ai/scenarios/miniapp-content.md) · [物流轨迹](docs/ai/scenarios/miniapp-logistics.md)
- **第三方平台** · [管理员授权与绑定](docs/ai/scenarios/open-authorize.md) · [代公众号读取菜单](docs/ai/scenarios/open-mp.md) · [代小程序生成码](docs/ai/scenarios/open-miniapp.md)
- **网站应用** · [微信扫码登录](docs/ai/scenarios/website-login.md)
- **公众号** · [网页授权](docs/ai/scenarios/mp-oauth.md) · [JS-SDK 签名](docs/ai/scenarios/mp-js-sdk.md) · [订阅通知](docs/ai/scenarios/mp-subscribe.md) · [菜单发布](docs/ai/scenarios/mp-menu.md) · [批量打标签](docs/ai/scenarios/mp-tags.md) · [模板消息](docs/ai/scenarios/mp-template.md) · [消息接收与回复](docs/ai/scenarios/mp-message.md)
- **微信支付 V3** · [JSAPI 下单](docs/ai/scenarios/pay-jsapi.md) · [Native 扫码支付](docs/ai/scenarios/pay-native.md) · [H5 支付](docs/ai/scenarios/pay-h5.md) · [APP 支付](docs/ai/scenarios/pay-app.md) · [只读查单](docs/ai/scenarios/pay-order-query.md) · [支付回调](docs/ai/scenarios/pay-notify.md) · [申请退款](docs/ai/scenarios/pay-refund.md) · [退款查询](docs/ai/scenarios/pay-refund-query.md) · [分账查询](docs/ai/scenarios/pay-profit-sharing-query.md) · [退款通知](docs/ai/scenarios/pay-refund-notify.md) · [新版商家转账](docs/ai/scenarios/pay-transfer.md) · [交易账单](docs/ai/scenarios/pay-bill.md)
- **微信小店** · [商品草稿比价](docs/ai/scenarios/store-product.md) · [订单查询与状态刷新](docs/ai/scenarios/store-order.md) · [自寄快递发货](docs/ai/scenarios/store-delivery.md) · [售后查询](docs/ai/scenarios/store-after-sale.md)
- **企业微信** · [网页授权](docs/ai/scenarios/cp-oauth.md) · [部门同步](docs/ai/scenarios/cp-directory.md) · [客户联系](docs/ai/scenarios/cp-customers.md) · [应用消息](docs/ai/scenarios/cp-message.md) · [群机器人](docs/ai/scenarios/cp-robot.md)

以上场景均可[导出独立 Maven 测试工程](docs/ai/templates/README.md#独立运行-mockmvc-测试)。可选 TestNG 或 JUnit 5，用 MockMvc 验证业务行为，并[启动真实 Starter](docs/ai/templates/README.md#验证真实-starter-装配)核对配置和组件装配，无需配置真实微信账号。

[首次接入与独立安装](docs/ai/onboarding.md) · [生成接入方案](docs/ai/onboarding.md#生成接入方案) · [用本地依赖预检示例](docs/ai/onboarding.md#场景编译预检) · [连接本地 MCP Server](docs/ai/mcp.md) · [本地项目诊断](docs/ai/doctor.md) · [Agent 接入评测](docs/ai/evaluation.md) · [按业务描述查找接口](docs/ai/tools.md) · [能力索引](docs/ai/capabilities.json) · [使用同版文档包](docs/ai/tools.md#版本化文档包)

[补充接入指南](docs/ai/business.md)覆盖 [Redis 共享令牌](docs/ai/scenarios/shared-redis.md)、[公众号多账号](docs/ai/scenarios/multi-account.md)和 [HTTP 正向代理](docs/ai/scenarios/http-proxy.md)。需要接入多个功能时，参照[登录后绑定手机号等 7 个组合流程](docs/ai/workflows.md)。

[运行离线业务示例](docs/ai/examples/README.md) · [按现象排查](docs/ai/troubleshooting/README.md) · [依赖与配置](docs/ai/configuration.md) · [版本核对](docs/ai/compatibility.md) · [API 索引](docs/ai/reference/README.md) · [核对 getter 和 setter](docs/ai/reference/README.md#查询实际编译的访问方法) · [Agent 文档索引](llms.txt) · [安装 Skill](#ai-编程-skill)

## 特别赞助

<table>
  <tr>
    <td align="center">
      <a href="https://www.jeequan.com/product/jeepay.html">
        <img height="72" src="https://jeequan.oss-cn-beijing.aliyuncs.com/jeepay/img/wxjava_jeepay.png" alt="计全支付Jeepay,开源支付系统" />
      </a>
    </td>
    <td align="center">
      <a href="https://github.crmeb.net/u/wxjava">
        <img height="72" src="https://crmebjavamer.oss-cn-beijing.aliyuncs.com/crmebimage/image/2026/01/30/0a71b2b3535d42b187fff977c33faa30mh9gipgeja.png" alt="CRMEB" />
      </a>
    </td>
  </tr>
</table>

<p>
  <a href="https://bewild.ai/?code=COOLOK">
    <img src="images/banners/wildai-banner.png" alt="WildAI - ChatGPT Plus / Claude Pro 订阅与续费，优惠码 COOLOK 享专属折扣" width="720" />
  </a>
</p>

> 赞助商招募中，欢迎联系合作（联系方式见下方 [社区交流与支持](#社区交流)）。

---

## 核心特性

- **全生态微信服务端能力**：覆盖微信公众号、微信小程序、微信支付（V2/V3）、企业微信、开放平台、视频号、微信小店等主流微信业务模块。
- **主流框架开箱即用**：内置官方 Spring Boot Starters（支持单账号与多账号）和 Solon Plugins，同时提供 [Quarkus 集成指南](docs/QUARKUS_SUPPORT.md) 与 GraalVM Native Image 辅助支持（`weixin-graal`）。
- **灵活的存储与 HTTP 适配**：支持 Memory、Jedis、RedisTemplate、Redisson 等多配置存储，支持 Apache HttpClient 4.x / 5.x、OkHttp、Jodd-Http 切换。
- **统一版本管理**：提供 `wx-java-bom` 统一管理多模块依赖版本，基础环境要求 `JDK 8+`。
- **原生 AI 编程支持**：提供统一入口和 7 个专项 Skill，覆盖首次接入、模块选型、业务接入、接入检查、排障、贡献和升级。

---

## 模块选型

| 业务场景 | 核心模块 (`artifactId`) | Spring Boot Starter（单账号 / 多账号） | Solon Plugin |
|---|---|---|---|
| 微信公众号 | `weixin-java-mp` | `wx-java-mp-spring-boot-starter` / `wx-java-mp-multi-spring-boot-starter` | `wx-java-mp-solon-plugin` / `wx-java-mp-multi-solon-plugin` |
| 微信小程序 | `weixin-java-miniapp` | `wx-java-miniapp-spring-boot-starter` / `wx-java-miniapp-multi-spring-boot-starter` | `wx-java-miniapp-solon-plugin` / `wx-java-miniapp-multi-solon-plugin` |
| 微信支付（V2/V3） | `weixin-java-pay` | `wx-java-pay-spring-boot-starter` / `wx-java-pay-multi-spring-boot-starter` | `wx-java-pay-solon-plugin` |
| 企业微信 | `weixin-java-cp` | `wx-java-cp-spring-boot-starter` / `wx-java-cp-multi-spring-boot-starter` / `wx-java-cp-tp-multi-spring-boot-starter` | `wx-java-cp-solon-plugin` / `wx-java-cp-multi-solon-plugin` |
| 微信开放平台（第三方平台） | `weixin-java-open` | `wx-java-open-spring-boot-starter` / `wx-java-open-multi-spring-boot-starter` | `wx-java-open-solon-plugin` |
| 微信视频号 | `weixin-java-channel` | `wx-java-channel-spring-boot-starter` / `wx-java-channel-multi-spring-boot-starter` | `wx-java-channel-solon-plugin` / `wx-java-channel-multi-solon-plugin` |
| 微信小店（独立新模块） | `weixin-java-store` | `wx-java-store-spring-boot-starter` / `wx-java-store-multi-spring-boot-starter` | `wx-java-store-solon-plugin` / `wx-java-store-multi-solon-plugin` |

- **微信小店模块说明**：微信小店已拆分为独立模块 `weixin-java-store`，原有 `weixin-java-channel` 中的小店接口已标记为 `@Deprecated`，迁移方式详见 [微信小店模块迁移指南](docs/WEIXIN_JAVA_STORE_MIGRATION.md)。
- **移动应用（iOS/Android）接入说明**：客户端登录、分享等能力需集成微信官方移动端 SDK，本项目为服务端 SDK；服务端 OAuth 网页授权可使用 `weixin-java-open`，支付使用 `weixin-java-pay`。`weixin-java-open` 主要用于第三方平台代公众号或小程序进行开发和管理。

<details>
<summary>展开查看扩展与辅助模块（企点 / 智能对话 / GraalVM / BOM）</summary>

| 场景 / 用途 | `artifactId` | 配套集成 / 说明 |
|---|---|---|
| 腾讯企点 | `weixin-java-qidian` | 对应 `wx-java-qidian-spring-boot-starter`、`wx-java-qidian-solon-plugin` |
| 微信智能对话 | `weixin-java-aispeech` | 微信对话开放平台服务端 SDK |
| GraalVM Native Image | `weixin-graal` | 配合生成 native-image 配置的辅助模块 |
| 依赖版本管理 | `wx-java-bom` | 统一管理 WxJava 各核心模块与 Starter/Plugin 版本 |

</details>

---

## 快速开始

最新稳定版为 **4.8.0**（[GitHub Releases](https://github.com/binarywang/WxJava/releases) · [![Maven Central](https://img.shields.io/maven-central/v/com.github.binarywang/wx-java.svg)](https://central.sonatype.com/artifact/com.github.binarywang/wx-java/versions)）。

### 1. 引入依赖

#### 方式一：使用 BOM 统一管理版本（推荐，多模块场景）

`wx-java-bom` 从 `4.8.3.B`（正式版 `4.8.4+`）开始提供，导入后各模块与 Starter 无需重复指定版本号：

```xml
<properties>
  <wx-java.version>4.8.6.B</wx-java.version>
</properties>

<dependencyManagement>
  <dependencies>
    <dependency>
      <groupId>com.github.binarywang</groupId>
      <artifactId>wx-java-bom</artifactId>
      <version>${wx-java.version}</version>
      <type>pom</type>
      <scope>import</scope>
    </dependency>
  </dependencies>
</dependencyManagement>
```

之后按需引入核心模块或 Starter 即可：

```xml
<dependency>
  <groupId>com.github.binarywang</groupId>
  <artifactId>wx-java-mp-spring-boot-starter</artifactId>
</dependency>
<dependency>
  <groupId>com.github.binarywang</groupId>
  <artifactId>wx-java-pay-spring-boot-starter</artifactId>
</dependency>
```

#### 方式二：直接引入单个模块 / Spring Boot Starter

```xml
<dependency>
  <groupId>com.github.binarywang</groupId>
  <artifactId>wx-java-mp-spring-boot-starter</artifactId>
  <!-- 如不使用 Spring Boot Starter，可替换为对应的核心模块，如 weixin-java-mp -->
  <version>4.8.0</version>
</dependency>
```

<details>
<summary>Gradle（Groovy / Kotlin DSL）引入方式</summary>

**Groovy DSL (`build.gradle`)：**

```groovy
dependencies {
  implementation platform('com.github.binarywang:wx-java-bom:4.8.6')
  implementation 'com.github.binarywang:wx-java-mp-spring-boot-starter'
  implementation 'com.github.binarywang:wx-java-pay-spring-boot-starter'
}
```

**Kotlin DSL (`build.gradle.kts`)：**

```kotlin
dependencies {
  implementation(platform("com.github.binarywang:wx-java-bom:4.8.0"))
  implementation("com.github.binarywang:wx-java-mp-spring-boot-starter")
  implementation("com.github.binarywang:wx-java-pay-spring-boot-starter")
}
```

</details>

### 2. 最小示例

<details open>
<summary>Spring Boot Starter 示例：微信公众号（获取 AccessToken）</summary>

1. 在 `application.yml` 中配置公众号参数：

```yaml
wx:
  mp:
    app-id: your-app-id
    secret: your-secret
    config-storage:
      http-client-type: HttpClient
```

这里显式使用 Apache HttpClient 4.x。已有兼容的 HttpClient 5 和 HttpCore 5 时可保留单账号 Starter 的默认选项 `HttpComponents`。参见[客户端配置](docs/ai/configuration.md#单账号-starter-的-http-客户端)。

2. 直接注入 `WxMpService` 调用 API：

```java
@Service
@RequiredArgsConstructor
public class WxMpDemoService {
  private final WxMpService wxMpService;

  public void checkAccess() throws WxErrorException {
    wxMpService.getAccessToken();
  }
}
```

</details>

<details>
<summary>Spring Boot Starter 示例：微信支付 V3（查询订单）</summary>

1. 在 `application.yml` 中配置普通商户 V3 公钥模式（V2 与服务商配置见 [wx-java-pay-spring-boot-starter](spring-boot-starters/wx-java-pay-spring-boot-starter/README.md)）：

```yaml
wx:
  pay:
    appId: your-app-id
    mchId: your-mch-id
    apiV3Key: your-api-v3-key
    certSerialNo: your-cert-serial-no
    privateKeyPath: ${WX_PAY_PRIVATE_KEY_PATH}
    fullPublicKeyModel: true
    publicKeyId: ${WX_PAY_PUBLIC_KEY_ID}
    publicKeyPath: ${WX_PAY_PUBLIC_KEY_PATH}
```

2. 注入 `WxPayService` 调用 V3 接口：

```java
@Service
@RequiredArgsConstructor
public class WxPayDemoService {
  private final WxPayService wxPayService;

  public WxPayOrderQueryV3Result queryOrder(String outTradeNo) throws WxPayException {
    return wxPayService.queryOrderV3(null, outTradeNo);
  }
}
```

</details>

<details>
<summary>原生 Java 示例：公众号（MP）与小程序（MiniApp）</summary>

**公众号（MP）获取 AccessToken：**

```java
WxMpDefaultConfigImpl config = new WxMpDefaultConfigImpl();
config.setAppId("your-app-id");
config.setSecret("your-secret");

WxMpService wxMpService = new WxMpServiceImpl();
wxMpService.setWxMpConfigStorage(config);

wxMpService.getAccessToken();
```

**小程序（MiniApp）code2Session：**

```java
WxMaDefaultConfigImpl config = new WxMaDefaultConfigImpl();
config.setAppid("your-app-id");
config.setSecret("your-secret");

WxMaService wxMaService = new WxMaServiceImpl();
wxMaService.setWxMaConfig(config);

WxMaJscode2SessionResult result = wxMaService.getUserService().getSessionInfo("js-code");
// 在服务端使用 AppID 和 result.getOpenid() 查询业务账号。
```

</details>

---

## AI 编程 SKILL

仓库的 [`skills`](skills) 目录提供面向 WxJava 用户和贡献者的通用 `SKILL`，以 `SKILL.md` 为入口，支持主流 AI 编程智能体直接安装使用。

支持远程安装 SKILL 的智能体，可直接使用自然语言指令安装，例如：

> 安装 https://github.com/binarywang/WxJava/tree/develop/skills/wxjava 中的技能。

可安装的 SKILL 包括：

- [统一入口（wxjava）](skills/wxjava/SKILL.md) · 例如 `使用 $wxjava 为当前项目接入小程序登录`
- [模块选择（wxjava-module-selector）](https://github.com/binarywang/WxJava/tree/develop/skills/wxjava-module-selector)
- [首次接入向导（wxjava-init）](skills/wxjava-init/SKILL.md)
- [接入指南（wxjava-integration-guide）](https://github.com/binarywang/WxJava/tree/develop/skills/wxjava-integration-guide)
- [业务接入检查（wxjava-integration-review）](skills/wxjava-integration-review/SKILL.md)
- [故障排查（wxjava-troubleshooter）](https://github.com/binarywang/WxJava/tree/develop/skills/wxjava-troubleshooter)
- [接口贡献（wxjava-api-contributor）](https://github.com/binarywang/WxJava/tree/develop/skills/wxjava-api-contributor)
- [升级迁移（wxjava-upgrade-guide）](https://github.com/binarywang/WxJava/tree/develop/skills/wxjava-upgrade-guide)

重启或新建智能体会话后，即可按需触发，例如：`使用 wxjava-integration-guide 为我的 Spring Boot 项目接入微信支付。`

### 一键安装全部 Skill

在可信的 WxJava 源码或同版 AI 文档包根目录运行。以下命令将 8 个 Skill 安装到指定业务项目。请将路径换成实际项目目录。

```shell
python3 scripts/ai-docs/wxjava.py install --agent codex --project /path/to/my-app
```

支持 Codex、Claude Code、Cursor、GitHub Copilot 的目录预设及自定义目录。见[搜索、更新、卸载与版本选择](docs/ai/tools.md)。

---

## 文档与资源

### 核心文档与 Demo
- **开发文档 Wiki**：[GitHub Wiki](https://github.com/binarywang/WxJava/wiki) / [Gitee Wiki](https://gitee.com/binary/weixin-java-tools/wikis/Home)（部分文档可能未能及时更新，欢迎上报或自行修正）
- **Demo 项目参考**：[Demo 项目列表](demo.md)（本项目仅提供服务端 SDK，未包含 Web 实现，可参考 Demo 或模块单元测试快速上手）
- **AI 文档问答**：[DeepWiki](https://deepwiki.com/binarywang/WxJava)

### 专题指南（`docs/`）
- [微信小店模块迁移指南（channel → store）](docs/WEIXIN_JAVA_STORE_MIGRATION.md)
- [HttpClient 4.x / 5.x 升级与切换指南](docs/HTTPCLIENT_UPGRADE_GUIDE.md)
- [微信支付新版商家转账接入指南](docs/NEW_TRANSFER_API_USAGE.md)
- [Quarkus 集成支持](docs/QUARKUS_SUPPORT.md)
- [Spring Boot 多租户 / 多账号模式说明](spring-boot-starters/MULTI_TENANT_MODE_IMPROVEMENT.md)
- [企业微信会话存档安全用法](docs/CP_MSG_AUDIT_SDK_SAFE_USAGE.md)

### 在线 Javadoc
- [weixin-java-miniapp](http://binary.ac.cn/weixin-java-miniapp-javadoc/) · [weixin-java-pay](http://binary.ac.cn/weixin-java-pay-javadoc/) · [weixin-java-mp](http://binary.ac.cn/weixin-java-mp-javadoc/) · [weixin-java-common](http://binary.ac.cn/weixin-java-common-javadoc/) · [weixin-java-cp](http://binary.ac.cn/weixin-java-cp-javadoc/) · [weixin-java-open](http://binary.ac.cn/weixin-java-open-javadoc/)

### 环境与源码说明
- **JDK 版本要求**：最新版本最低要求 `JDK 8`；使用 `JDK 7` 请选择 `3.8.0` 及以前版本；`JDK 6` 用户请参考 [weixin-java-tools-for-jdk6](https://github.com/binarywang/weixin-java-tools-for-jdk6)。
- **源码编译依赖**：为简化实体类代码，本 SDK 使用了 `Lombok`；阅读或调试源码前不了解的同学可先阅读 [Lombok 介绍文章](https://mp.weixin.qq.com/s/cUc-bUcprycADfNepnSwZQ)。

---

## 版本与发布说明

<details>
<summary>点此展开查看版本发布规则与各模块最新版本</summary>

1. 正式版按需不定期发布（如 `4.1.0`～`4.8.0`），发布时将 `develop` 分支合并至 `release` 分支并打正式版本号（`X.Y.Z`）；遇到重大问题修复会及时发布新版本，欢迎提交 PR。
2. 测试版版本号带 `.B` 后缀（如 `4.8.6.B`），对应 `develop` 分支中的开发版本。
3. 普通 `develop` 提交仅执行测试，不自动发布；需要提前验证修复时，维护者可在 GitHub Actions 手动发布 `x.x.x-时间戳` 版本。
4. 总包最新版本为 [![Maven Central](https://img.shields.io/maven-central/v/com.github.binarywang/wx-java.svg)](https://central.sonatype.com/artifact/com.github.binarywang/wx-java/versions)，也可直接查看各主要模块的 Central 仓库版本：
   - [微信支付（pay）](https://central.sonatype.com/artifact/com.github.binarywang/weixin-java-pay/versions) · [小程序（miniapp）](https://central.sonatype.com/artifact/com.github.binarywang/weixin-java-miniapp/versions) · [公众号（mp）](https://central.sonatype.com/artifact/com.github.binarywang/weixin-java-mp/versions) · [企业微信（cp）](https://central.sonatype.com/artifact/com.github.binarywang/weixin-java-cp/versions) · [开放平台（open）](https://central.sonatype.com/artifact/com.github.binarywang/weixin-java-open/versions) · [视频号（channel）](https://central.sonatype.com/artifact/com.github.binarywang/weixin-java-channel/versions) · [微信小店（store）](https://central.sonatype.com/artifact/com.github.binarywang/weixin-java-store/versions) · [BOM（wx-java-bom）](https://central.sonatype.com/artifact/com.github.binarywang/wx-java-bom/versions)

</details>

### 小程序解密与 Bouncy Castle 依赖迁移

- `weixin-java-miniapp` 已移除公开方法 `WxMaCryptUtils.decryptAnotherWay`。解密微信小程序标准会话数据时，使用 `WxMaCryptUtils.decrypt(sessionKey, encryptedData, ivStr)`。旧方法会将密钥补零至 16 字节的整数倍，并按 AES 的 16 字节分组处理 PKCS#7 填充。`decrypt` 使用原始 AES 密钥和微信的 32 字节填充规则。若业务依赖旧方法的补零或填充行为，应在应用侧保留等价实现，并用历史密文验证。
- `weixin-java-miniapp`、`weixin-java-pay`、`weixin-java-channel` 和 `weixin-java-store` 不再传递引入 Bouncy Castle。应用直接使用 BC API 时，请显式声明需要的 `org.bouncycastle` 依赖。若应用原先依赖 WxJava 注册名为 `BC` 的 JCA Provider，请改为在应用初始化时注册。

---

## 社区交流

### 公众号与技术交流群
想获取 QQ 群 / 微信群 / 钉钉企业群加入方式，或接收版本更新通知与微信开发技术文章，请扫码关注 `WxJava` 公众号（也可在微信中搜索 `weixin-java-tools` 或 `WxJava`）：

<a href="https://mp.weixin.qq.com/mp/homepage?__biz=MzI3MzAwMzk4OA==&hid=1&sn=f31af3bf562b116b061c9ab4edf70b61&scene=18#wechat_redirect">
  <img src="images/qrcodes/mp.png" alt="WxJava 公众号二维码" width="200" />
</a>

- **钉钉技术交流群**：`32206329`（技术交流 2 群）、`30294972`（技术交流 1 群，已满）、`35724728`（通知群，实时同步 GitHub 变更记录）。

### 提问与反馈
- 有新功能需求、发现 BUG 或微信官方接口变更，欢迎在 [GitHub Issues](https://github.com/binarywang/WxJava/issues) 提交反馈。
- 提问前请先查阅 [开发文档 Wiki](https://github.com/binarywang/WxJava/wiki) 的常见问题部分，并参考 [提问的智慧](https://github.com/ryanhanwu/How-To-Ask-Questions-The-Smart-Way/blob/master/README-zh_CN.md)；粘贴大段代码或异常堆栈时建议使用 Issue 代码块折叠（`<details>`）或 GitHub Gist。

### 参与贡献
- 提交 PR 前请务必先阅读 [代码贡献指南](CONTRIBUTING.md)。
- 贡献源码视频教程（友情提供：[程序员小山与Bug](https://space.bilibili.com/473631007)）：[贡献源码全过程（上集）](https://mp.weixin.qq.com/s/3xUZSATWwHR_gZZm207h7Q)、[贡献源码全过程（下集）](https://mp.weixin.qq.com/s/nyzJwVVoYSJ4hSbwyvTx9A)。

### 商务合作、赞赏与代码托管
- **项目合作洽谈**：请联系微信 `binary0000`（搜索添加并注明来意；SDK 技术问题请通过社区群或 Issue 讨论，请勿加此微信）。
- **赞赏与评分**：如果本项目对您有帮助，欢迎前往 [Gitee 项目首页](https://gitee.com/binary/weixin-java-tools) 页尾点击“捐助”进行打赏，或在 [开源中国页面](https://www.oschina.net/p/weixin-java-tools-new) 留言评分 🙂。
- **同步托管仓库**：[GitHub](https://github.com/binarywang/WxJava) · [Gitee 码云](https://gitee.com/binary/weixin-java-tools) · [GitCode](https://gitcode.com/binary/WxJava)

---

## 应用案例

完整案例登记列表，请[【访问这里】](https://github.com/binarywang/WxJava/issues/729)查看，欢迎登记更多的案例。

<details>
<summary>以下为节选的部分案例，点此展开查看</summary>

#### 开源项目：
- 基于微信公众号的签到、抽奖、发送弹幕程序：https://github.com/workcheng/weiya
- Jeepay 支付系统：https://gitee.com/jeequan/jeepay
- 微同商城：https://gitee.com/fuyang_lipengjun/platform
- 微信点餐系统：https://github.com/sqmax/springboot-project
- 专注批量推送的小而美的工具：https://github.com/rememberber/WePush
- yshop意象商城系统：https://gitee.com/guchengwuyue/yshopmall
- wx-manage（微信公众号管理项目）：https://github.com/niefy/wx-manage
- 基于若依开发的微信公众号管理系统：https://gitee.com/joolun/JooLun-wx
- SAAS微信小程序电商：https://gitee.com/wei-it/weiit-saas
- mall4j 电商商城系统：https://gitee.com/gz-yami/mall4j

#### 小程序：
- （京东）友家铺子，友家铺子店长版，京粉精选
- [喵星人贴吧助手(扫码关注)](http://p98ahz3tg.bkt.clouddn.com/miniappqrcode.jpg)
- 树懒揽书+
- 广廉快线，鹏城巴士等
- 当燃挑战、sportlight轻灵运动
- 360考试宝典
- 民医台
- 来一团商家版
- 史必达（史丹利）
- 嘀嗒云印
- 维沃吼吼
- 王朝社区（比亚迪新能源社区）
- 极吼吼手机上门回收换新
- 未来信封
- 5G惠享
- 生菜wordpress转小程序
- 丽日购

#### 公众号：
- 中国电信上海网厅（sh_189）
- E答平台
- 宁夏生鲜365
- 通服货滴
- 神龙养车
- 沃音乐商务智能
- 光环云社群
- 手机排队
- [全民约跑健身便利店](http://www.oneminsport.com/)
- 民医台
- YshopMall
- 好行景区直通车以及全国40多个公众号
- 我奥篮球公众号
- 未来信封官微
- 银川智云问诊
- 5G惠享

#### 企业微信：
- HTC企业微信
- 掌上史丹利
- 药店益

#### 其他：
- 高善人力资源
- 小猪餐餐
- 餐饮系统
- 微信公众号管理系统：http://demo.joolun.com
- 锐捷网络：Saleslink

</details>

---

## 贡献者与社区荣誉

- [`WxJava` 荣获 `GitCode` 2024 年度十大开源社区奖项](https://mp.weixin.qq.com/s/wM_UlMsDm3IZ1CPPDvcvQw)
- 所有贡献者列表请在[此处](https://github.com/binarywang/WxJava/graphs/contributors)查看，感谢每一份 PR 与反馈！

<a href="https://github.com/binarywang/WxJava/graphs/contributors">
  <img src="https://contrib.rocks/image?repo=binarywang/WxJava" />
</a>

<p>
  <a href="https://hellogithub.com/repository/6de6147050c94db4aedfd7098d19f8d8"><img src="https://api.hellogithub.com/v1/widgets/recommend.svg?rid=6de6147050c94db4aedfd7098d19f8d8&claim_uid=mwKh0tILBfjlezR" alt="Featured｜HelloGitHub" width="250" height="55" /></a>
  <a href="https://trendshift.io/repositories/12152"><img src="https://trendshift.io/api/badge/repositories/12152" alt="binarywang/WxJava | 趋势转变" width="250" height="55" /></a>
  <a href="https://www.star-history.com/binarywang/wxjava"><img src="https://api.star-history.com/badge?repo=binarywang/WxJava" alt="Star History" width="250" height="55" /></a>
</p>

### GitHub Stargazers over time

<a href="https://www.star-history.com/?repos=binarywang%2FWxJava&type=date&legend=top-left">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="https://api.star-history.com/chart?repos=binarywang/WxJava&type=date&theme=dark&legend=top-left&sealed_token=OP4kucyxzW7JGPofQJzItoAcfUD3qaphFu3Ep_dTal_VwcvtSLVGMA_T-1emtwK6w0g5eKVdfZyfBBVYlcFqvLR9Ehk4P3uoD5yH44HUIT2zjvnNTIYhUA" />
    <source media="(prefers-color-scheme: light)" srcset="https://api.star-history.com/chart?repos=binarywang/WxJava&type=date&legend=top-left&sealed_token=OP4kucyxzW7JGPofQJzItoAcfUD3qaphFu3Ep_dTal_VwcvtSLVGMA_T-1emtwK6w0g5eKVdfZyfBBVYlcFqvLR9Ehk4P3uoD5yH44HUIT2zjvnNTIYhUA" />
    <img alt="Star History Chart" src="https://api.star-history.com/chart?repos=binarywang/WxJava&type=date&legend=top-left&sealed_token=OP4kucyxzW7JGPofQJzItoAcfUD3qaphFu3Ep_dTal_VwcvtSLVGMA_T-1emtwK6w0g5eKVdfZyfBBVYlcFqvLR9Ehk4P3uoD5yH44HUIT2zjvnNTIYhUA" />
  </picture>
</a>
