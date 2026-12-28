# 公众号 HTTP 正向代理

[场景索引](../business.md) · [依赖与配置](../configuration.md#mp) · `WxMpService`

原生 Java 应用在启动时传入尚未初始化的公众号服务和已有账号配置。主机和端口来自可信部署配置。当前 [BaseWxMpServiceImpl](../../../weixin-java-mp/src/main/java/me/chanjar/weixin/mp/api/impl/BaseWxMpServiceImpl.java) 在 `setWxMpConfigStorage` 内调用 `initHttp()`，因此先校验并写入代理，再安装一次配置。

本例接受以点分隔的 ASCII 主机名或 IPv4 形式的字符串，检查各段长度和字符，不验证地址可达性或 IPv4 数值范围。主机字段不带协议、认证信息、端口或路径。需要 IPv6 时另按所选客户端支持的格式处理。

```java
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.config.impl.WxMpDefaultConfigImpl;

class HttpProxy {
  public static void install(WxMpService mp, WxMpDefaultConfigImpl config, String rawHost, Integer rawPort) {
    if (config.getAppId() == null || config.getAppId().trim().isEmpty()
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

## 验收

按[代理离线评测](../evaluation.md#公众号-http-正向代理)验证默认 Apache HttpClient 4 发出的 GET 请求包含预期代理，非法配置不会初始化客户端。其他 HTTP 实现需按实际选择验证。部署后再检查代理连通性和认证。
