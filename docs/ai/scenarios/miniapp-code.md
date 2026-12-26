# 生成小程序码

[场景索引](../business.md) · [依赖与配置](../configuration.md#miniapp) · `WxMaService`

为已发布页面生成正式版小程序码。page 使用页面路径，业务参数通过 scene 对应的服务端记录传递。

```java
import cn.binarywang.wx.miniapp.api.WxMaService;
import me.chanjar.weixin.common.error.WxErrorException;

class MiniappCode {
  static byte[] generate(WxMaService ma, String scene, String page) throws WxErrorException {
    return ma.getQrcodeService().createWxaCodeUnlimitBytes(scene, page, true, "release",
        430, true, null, false);
  }
}
```

scene 使用不含个人信息的短标识。将返回字节作为图片保存，按应用、环境、页面和 scene 区分缓存。扫码后仍要校验当前用户权限。

## 验收

验证不同 scene 不共用图片，失败响应不写缓存。用测试设备确认扫码落到指定页面。
