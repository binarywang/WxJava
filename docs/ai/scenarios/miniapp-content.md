# 小程序文本内容安全

[场景索引](../business.md) · [依赖与配置](../configuration.md#miniapp) · `WxMaService`

发布前从当前会话取得小程序 OpenID，场景值按实际业务选择。使用请求对象重载获取审核建议。

```java
import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.security.WxMaMsgSecCheckCheckRequest;
import cn.binarywang.wx.miniapp.bean.security.WxMaMsgSecCheckCheckResponse;
import me.chanjar.weixin.common.error.WxErrorException;

class MiniappContent {
  static WxMaMsgSecCheckCheckResponse check(WxMaService ma, String openid, int scene, String text)
      throws WxErrorException {
    WxMaMsgSecCheckCheckRequest request = WxMaMsgSecCheckCheckRequest.builder()
        .version("2").openid(openid).scene(scene).content(text).build();
    return ma.getSecurityService().checkMessage(request);
  }
}
```

先处理 SDK 异常和空结果，再按 getResult().getSuggest() 区分通过、复核和风险。未识别的状态保留待审，不记录原文。

## 验收

分别模拟 pass、review、risky、空结果及超时，断言只有明确通过才发布。
