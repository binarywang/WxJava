# 公众号 JS-SDK 签名

[场景索引](../business.md) · [依赖与配置](../configuration.md#mp) · `WxMpService`

页面传入当前地址。服务端先解析并校验协议、域名与端口，仅允许已配置的业务页面。

```java
import me.chanjar.weixin.common.bean.WxJsapiSignature;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpService;

class MpJsSdk {
  static WxJsapiSignature sign(WxMpService mp, String approvedUrl) throws WxErrorException {
    int hash = approvedUrl.indexOf('#');
    return mp.createJsapiSignature(hash < 0 ? approvedUrl : approvedUrl.substring(0, hash));
  }
}
```

保留查询串顺序和原始编码。前端仅接收初始化所需的签名结果，不能获得票据或 access token。

## 验收

对含转义查询参数及片段的地址捕获调用，确认只移除片段。拒绝非白名单域名。
