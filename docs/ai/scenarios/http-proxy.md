# 公众号 HTTP 正向代理

[场景索引](../business.md) · [依赖与配置](../configuration.md#mp) · `WxMpService`

原生 Java 应用在启动时传入尚未初始化的公众号服务和已有账号配置。主机和端口来自可信部署配置。当前 [BaseWxMpServiceImpl](../../../weixin-java-mp/src/main/java/me/chanjar/weixin/mp/api/impl/BaseWxMpServiceImpl.java) 在 `setWxMpConfigStorage` 内调用 `initHttp()`，因此先校验并写入代理，再安装一次配置。

本例接受以点分隔的 ASCII 主机名或 IPv4 形式的字符串，检查各段长度和字符，不验证地址可达性或 IPv4 数值范围。主机字段不带协议、认证信息、端口或路径。需要 IPv6 时另按所选客户端支持的格式处理。

```java
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.config.impl.WxMpDefaultConfigImpl;

class HttpProxy {
  public static void install(WxMpService mp, WxMpDefaultConfigImpl config, String rawHost, Integer rawPort) {
    if (mp == null || config == null || config.getAppId() == null || config.getAppId().trim().isEmpty()
        || rawHost == null || rawPort == null) {
      throw new IllegalArgumentException();
    }
    String host = rawHost.trim();
    int port = rawPort;
    if (host.length() > 253 || port < 1 || port > 65535) {
      throw new IllegalArgumentException();
    }
    for (String label : host.split("[.]", -1)) {
      if (label.isEmpty() || label.length() > 63 || label.startsWith("-") || label.endsWith("-")
          || !label.matches("[A-Za-z0-9-]+")) {
        throw new IllegalArgumentException();
      }
    }
    config.setHttpProxyHost(host);
    config.setHttpProxyPort(port);
    mp.setWxMpConfigStorage(config);
  }
}
```

已有 AppID 和密钥的配置可调用 `HttpProxy.install(mp, config, "proxy.example.org", 8080)`。保留原有代理认证和自定义客户端构建器，不记录配置对象。若代理是部署要求，初始化失败时停止启动，避免静默直连。

使用公众号单账号 Starter 时，配置 `wx.mp.config-storage.http-proxy-host` 和 `wx.mp.config-storage.http-proxy-port`，由 [Starter](../../../spring-boot-starters/wx-java-mp-spring-boot-starter/src/main/java/com/binarywang/spring/starter/wxjava/mp/config/storage/AbstractWxMpConfigStorageConfiguration.java) 装配，无需再执行上述安装方法。入站回调的反向代理另行配置。

## 导出原生 Java 模板

在仓库或文档包根目录按宿主实际 SDK 版本导出。示例工程使用默认的 Apache HttpClient 4。

```shell
python3 scripts/ai-docs/wxjava.py template http-proxy --maven-sdk 4.8.7.B --dest target/mp-proxy
mvn -f target/mp-proxy/pom.xml test
```

将 [HttpProxyService.install](../templates/http-proxy/HttpProxyService.java) 接到应用启动流程。传入尚未安装的账号配置，先完成凭据和自定义构建器设置。若同时使用 [Redis 共享令牌](shared-redis.md)，将已经设置 AppID 和密钥的 `WxMpRedisConfigImpl` 传给此方法，只安装一次配置。不要串联两个 `install` 方法。

## 单账号 Spring Boot Starter

已有 `wx-java-mp-spring-boot-starter` 时，将以下两个代理属性合并到原来的 `config-storage` 下。保留原来的客户端、存储类型和回调配置。端口为 1 至 65535 的整数，代理认证信息从现有密钥管理系统注入。

```yaml
wx:
  mp:
    app-id: ${WX_MP_APP_ID}
    secret: ${WX_MP_SECRET}
    config-storage:
      http-proxy-host: ${WX_MP_PROXY_HOST}
      http-proxy-port: ${WX_MP_PROXY_PORT}
```

## 验收

[模板测试](../templates/http-proxy/HttpProxyTest.java) 用模拟客户端捕获 SDK 构造的请求，验证代理地址、认证配置传递、端口边界和初始化失败路径。测试不会访问微信或真实代理。

按[代理离线评测](../evaluation.md#公众号-http-正向代理)验证默认 Apache HttpClient 4 发出的 GET 请求包含预期代理，非法配置不会初始化客户端。其他 HTTP 实现需按实际选择验证。部署后再检查代理连通性和认证。
