# 公众号 JS-SDK 签名

[场景索引](../business.md) · [依赖与配置](../configuration.md#mp) · `WxMpService`

前端传入当前页面的 `location.href`。服务端按可信账号选择 `WxMpService`，从服务端配置传入 `hosts`，键是公众号 AppID，值是该账号允许的完整域名，例如 `example.org`。本例每个账号允许一个 HTTPS 域名，端口省略或写作 `:443`。

```java
import java.net.URI;
import java.net.URISyntaxException;
import java.util.HashMap;
import java.util.Map;
import me.chanjar.weixin.common.bean.WxJsapiSignature;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpService;

class MpJsSdk {
  static Map<String, Object> sign(WxMpService mp, Map<String, String> hosts, String pageUrl)
      throws WxErrorException {
    String appId = mp.getWxMpConfigStorage().getAppId();
    String host = appId == null || appId.trim().isEmpty() ? null : hosts.get(appId);
    if (host == null || pageUrl == null) {
      return null;
    }
    int hash = pageUrl.indexOf('#');
    String url = hash < 0 ? pageUrl : pageUrl.substring(0, hash);
    try {
      URI uri = new URI(url);
      if (!"https".equalsIgnoreCase(uri.getScheme()) || !host.equalsIgnoreCase(uri.getHost())
          || !hostWithPort(host, uri.getPort()).equalsIgnoreCase(uri.getRawAuthority())) {
        return null;
      }
    } catch (URISyntaxException invalid) {
      return null;
    }
    WxJsapiSignature result = mp.createJsapiSignature(url);
    if (result == null || !appId.equals(result.getAppId()) || !url.equals(result.getUrl())
        || result.getTimestamp() <= 0 || blank(result.getNonceStr()) || blank(result.getSignature())) {
      return null;
    }
    Map<String, Object> config = new HashMap<>();
    config.put("appId", appId);
    config.put("nonceStr", result.getNonceStr());
    config.put("timestamp", result.getTimestamp());
    config.put("signature", result.getSignature());
    return config;
  }

  private static String hostWithPort(String host, int port) {
    return port == 443 ? host + ":443" : host;
  }

  private static boolean blank(String value) {
    return value == null || value.trim().isEmpty();
  }
}
```

只截掉第一个字面量 `#` 和后续片段。URI 仅用于校验，签名时保留原始路径、大小写、参数顺序、重复键、加号和百分号编码。调用方收到 null 时停止初始化。成功时将四个字段交给前端，时间戳单位为秒。不要记录完整 URL 或签名，不向前端发送票据和 access token。

## Spring MVC 接入

运行 `python3 scripts/ai-docs/wxjava.py template mp-js-sdk` 查看[完整模板](../templates/README.md)。实现 `MpJsSdkService.Hosts` 并注册为 Spring Bean，从服务端配置按 AppID 返回允许的完整域名，不含协议、路径和端口。没有匹配项时返回 null。单账号配置只需公众号 AppID 和 secret。

浏览器向 `POST /wechat/mp/js-sdk` 发送 JSON 请求体 `JSON.stringify({pageUrl: location.href})`，指定 `Content-Type: application/json`。沿用业务系统的访问控制，关闭该接口的请求体和响应体日志。模板对不允许的页面返回 400，对 SDK 异常或签名结果不一致返回 502。仅在成功时将四个字段交给 `wx.config`，由前端补充所需的 `jsApiList`。

## 验收

输入 `https://example.org/view?b=%23&a=+&b=2#section` 时确认 SDK 收到的地址保留 `?b=%23&a=+&b=2`。其他账号的域名、包含用户信息的地址及非授权端口均不得触发签名。见[离线评测](../evaluation.md#公众号-js-sdk-签名)。
