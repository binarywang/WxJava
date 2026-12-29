# 选择依赖与配置

从[场景表](README.md)确定模块。下表使用单账号 Spring Boot Starter。小程序多账号请直接查看 [wx.ma](#ma)。选择对应行，将依赖加到启动模块，在生效的 application.yml 中合并所需的 wx 子节点。不要重复声明顶层 wx。环境变量名可自定，生产值由部署系统注入。

| 简称 | Spring Boot 单账号 | 原生 Java |
|---|---|---|
| miniapp | [wx-java-miniapp-spring-boot-starter](../../spring-boot-starters/wx-java-miniapp-spring-boot-starter/README.md) | weixin-java-miniapp |
| mp | [wx-java-mp-spring-boot-starter](../../spring-boot-starters/wx-java-mp-spring-boot-starter/README.md) | weixin-java-mp |
| pay | [wx-java-pay-spring-boot-starter](../../spring-boot-starters/wx-java-pay-spring-boot-starter/README.md) | weixin-java-pay |
| cp | [wx-java-cp-spring-boot-starter](../../spring-boot-starters/wx-java-cp-spring-boot-starter/README.md) | weixin-java-cp |
| open | [wx-java-open-spring-boot-starter](../../spring-boot-starters/wx-java-open-spring-boot-starter/README.md) | weixin-java-open |
| store | [wx-java-store-spring-boot-starter](../../spring-boot-starters/wx-java-store-spring-boot-starter/README.md) | weixin-java-store |

例如小程序使用以下 Maven 依赖。将 wx-java.version 定义为项目已确认可解析的版本。若已有 wx-java-bom 管理该坐标，省略 version 元素。Gradle 使用相同的 groupId、artifactId 和版本。

```xml
<dependency>
  <groupId>com.github.binarywang</groupId>
  <artifactId>wx-java-miniapp-spring-boot-starter</artifactId>
  <version>${wx-java.version}</version>
</dependency>
```

Starter 已引入对应 SDK，直接构造器注入场景表中的服务。原生 Java 参照[手动初始化](../../README.md#2-最小示例)。Solon 项目查看[插件坐标与配置前缀](#solon)，多账号项目查看[对应 multi Starter](../../spring-boot-starters) 的配置和账号选择方式，不套用下方单账号配置。多节点部署共享令牌存储，按应用隔离缓存。

## Solon

在启动模块中使用 `com.github.binarywang` 下对应的插件。下表列出 [Solon 父 POM](../../solon-plugins/pom.xml) 中的 artifactId 和配置前缀。沿用项目已确认的 SDK 版本，使用 [wx-java-bom](../../wx-java-bom/pom.xml) 时先确认实际版本管理了该坐标。表中的“无”表示当前仓库没有独立的多账号插件。

| 产品 | 单账号插件与前缀 | 多账号插件与前缀 |
|---|---|---|
| 小程序 | `wx-java-miniapp-solon-plugin` · `wx.miniapp` | `wx-java-miniapp-multi-solon-plugin` · `wx.ma` |
| 公众号 | `wx-java-mp-solon-plugin` · `wx.mp` | `wx-java-mp-multi-solon-plugin` · `wx.mp` |
| 微信支付 | `wx-java-pay-solon-plugin` · `wx.pay` | 无 |
| 企业微信 | `wx-java-cp-solon-plugin` · `wx.cp` | `wx-java-cp-multi-solon-plugin` · `wx.cp` |
| 开放平台 | `wx-java-open-solon-plugin` · `wx.open` | 无 |
| 微信小店 | `wx-java-store-solon-plugin` · `wx.store` | `wx-java-store-multi-solon-plugin` · `wx.store` |
| 视频号 | `wx-java-channel-solon-plugin` · `wx.channel` | `wx-java-channel-multi-solon-plugin` · `wx.channel` |
| 企点 | `wx-java-qidian-solon-plugin` · `wx.qidian` | 无 |

例如[小程序登录](scenarios/miniapp-login.md)，单账号在 `app.properties` 中配置 `wx.miniapp.appid` 和 `wx.miniapp.secret`，复用插件装配的 `WxMaService`。4.8.7.B 的 [WxMaProperties](../../solon-plugins/wx-java-miniapp-solon-plugin/src/main/java/com/binarywang/solon/wxjava/miniapp/properties/WxMaProperties.java) 默认选择 `HttpComponents`。运行时仅有 Apache HttpClient 4.x 时，显式设置 `wx.miniapp.config-storage.http-client-type=HttpClient`。多个小程序按[多租户指南](scenarios/multi-tenant.md)选择服务。其他产品即使前缀相同，也要按实际插件核对单账号与多账号的配置结构。

## 单账号 Starter 的 HTTP 客户端

4.8.7.B 的小程序、公众号和微信小店单账号 Starter 默认选择 `HttpComponents`，需要运行时提供兼容的 Apache HttpClient 5 和 HttpCore 5。分别单独引入这些 Starter 时，独立示例工程解析到了 HttpClient 4，未引入 5。因此下面的示例显式选择 `HttpClient`，复用已有的 4.x 依赖。

合并至现有应用时先核对启动模块的运行时类路径。已有可用客户端时保留原配置。使用 5.x 的项目可省略示例中的 `config-storage.http-client-type`，确保客户端与核心库的版本兼容。遇到 `org/apache/hc/core5` 缺类时参见[启动排查](troubleshooting/spring-boot.md)。

## miniapp

```yaml
wx:
  miniapp:
    appid: ${WX_MA_APP_ID}
    secret: ${WX_MA_SECRET}
    config-storage:
      http-client-type: HttpClient
```

## mp

以下示例用于公众号。[网站扫码登录](scenarios/website-login.md)也使用 `weixin-java-mp`，请为网站应用单独提供服务实例及凭据，保留原公众号配置。

```yaml
wx:
  mp:
    app-id: ${WX_MP_APP_ID}
    secret: ${WX_MP_SECRET}
    token: ${WX_MP_TOKEN}
    config-storage:
      http-client-type: HttpClient
```

接收公众号消息时，`wx.mp.token` 必须与后台配置一致。[加密推送](scenarios/mp-message.md#安全模式与兼容模式)还需设置 `wx.mp.aes-key` 并启用强制加密。仅做网页授权、菜单、标签、模板消息发送或 JS-SDK 签名时，示例可省略这一行。已有消息回调的应用应保留原配置。

## pay

境内普通商户 V3 完全公钥模式。cert-serial-no 是商户证书序列号，private-key-path 指向商户私钥。public-key-id 与 public-key-path 对应微信支付公钥 ID 及公钥文件。使用进程可读的外部绝对路径。

下方列出两种通知地址。下单时用 `notify-url` 指定支付成功通知地址。申请退款时可用 `refund-notify-url` 指定[退款结果通知](scenarios/pay-refund-notify.md)地址，已在请求或商户平台指定时可省略。仅查询退款或接收支付成功通知时，无需为该入口增加这两个地址。

```yaml
wx:
  pay:
    app-id: ${WX_PAY_APP_ID}
    mch-id: ${WX_PAY_MCH_ID}
    api-v3-key: ${WX_PAY_API_V3_KEY}
    cert-serial-no: ${WX_PAY_CERT_SERIAL_NO}
    private-key-path: ${WX_PAY_PRIVATE_KEY_PATH}
    full-public-key-model: true
    public-key-id: ${WX_PAY_PUBLIC_KEY_ID}
    public-key-path: ${WX_PAY_PUBLIC_KEY_PATH}
    notify-url: ${WX_PAY_NOTIFY_URL}
    refund-notify-url: ${WX_PAY_REFUND_NOTIFY_URL:}
```

## cp

```yaml
wx:
  cp:
    corp-id: ${WX_CP_CORP_ID}
    corp-secret: ${WX_CP_CORP_SECRET}
    agent-id: ${WX_CP_AGENT_ID}
```

`agent-id` 填写自建应用的数字 ID，`corp-secret` 使用该应用的 Secret。单账号 Starter 的 `agent-id` 在 4.8.0 绑定为 `Integer`，在 4.8.7.B 绑定为 `Long`。大于 2147483647 的应用 ID 无法绑定到 `Integer`，请[核对实际依赖和配置类型](onboarding.md#核对配置来源与绑定)，不要截断 ID。

## open

[wx-java-open-spring-boot-starter](../../spring-boot-starters/wx-java-open-spring-boot-starter/README.md) 对应 weixin-java-open。以下为第三方平台凭据。完成授权事件接收与票据存储后，才能发起授权。

```yaml
wx:
  open:
    app-id: ${WX_OPEN_APP_ID}
    secret: ${WX_OPEN_SECRET}
    token: ${WX_OPEN_TOKEN}
    aes-key: ${WX_OPEN_AES_KEY}
```

## store

[wx-java-store-spring-boot-starter](../../spring-boot-starters/wx-java-store-spring-boot-starter/README.md) 对应 weixin-java-store。使用微信小店应用的凭据。旧版视频号小店代码参见[迁移说明](../WEIXIN_JAVA_STORE_MIGRATION.md)。

```yaml
wx:
  store:
    appid: ${WX_STORE_APP_ID}
    secret: ${WX_STORE_SECRET}
    config-storage:
      http-client-type: HttpClient
```

## ma

[wx-java-miniapp-multi-spring-boot-starter](../../spring-boot-starters/wx-java-miniapp-multi-spring-boot-starter/README.md) 使用 wx.ma。以下按独立实例选取租户。与单账号小程序配置二选一，租户键由业务系统定义。

每个租户使用独立的 AppID。当前 [Starter 装配逻辑](../../spring-boot-starters/wx-java-miniapp-multi-spring-boot-starter/src/main/java/com/binarywang/spring/starter/wxjava/miniapp/configuration/services/AbstractWxMaConfiguration.java) 会在创建服务前拒绝重复的 AppID。复制配置时同时替换租户键和对应的环境变量，启动测试中核对各服务的实际 AppID。

```yaml
wx:
  ma:
    apps:
      north:
        app-id: ${WX_NORTH_APP_ID}
        app-secret: ${WX_NORTH_SECRET}
      south:
        app-id: ${WX_SOUTH_APP_ID}
        app-secret: ${WX_SOUTH_SECRET}
```
