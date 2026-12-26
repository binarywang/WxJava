# 公众号 HTTP 正向代理

[场景索引](../business.md) · [依赖与配置](../configuration.md#mp) · `WxMpService`

以下适用于原生 Java 的公众号出站请求。代理地址和端口来自部署配置，初始化 HTTP 客户端前设置。

```java
import me.chanjar.weixin.mp.config.impl.WxMpDefaultConfigImpl;

class HttpProxy {
  static void configure(WxMpDefaultConfigImpl config, String host, int port) {
    if (host == null || host.trim().isEmpty() || port < 1 || port > 65535) {
      throw new IllegalArgumentException("代理配置无效");
    }
    config.setHttpProxyHost(host);
    config.setHttpProxyPort(port);
  }
}
```

Starter 方式使用 wx.mp.config-storage.http-proxy-host 和 wx.mp.config-storage.http-proxy-port。确认实际 HTTP 客户端读取对应属性。入站回调的反向代理另行配置，不改写签名涉及的路径或正文。

## 验收

本地使用模拟客户端检查代理参数，验证无效端口被拒绝。不要将代理凭据写入日志。
