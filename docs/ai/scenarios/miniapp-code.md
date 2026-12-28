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

`scene` 使用不含个人信息的短标识。按 [SDK 接口说明](../../../weixin-java-miniapp/src/main/java/cn/binarywang/wx/miniapp/api/WxMaQrcodeService.java)限制在 32 个可见字符内，支持英文字母、数字和部分符号。不要直接把中文做 URL 编码后传入，百分号不在支持范围内。`page` 只传已发布页面的路径，如 `pages/item/detail`。

先按当前用户、AppID 和业务链接编号查权限，从服务端记录取得 `page` 和 `scene`。即使命中缓存也要校验权限。固定使用示例中的尺寸和配色时，按 AppID、环境、页面和 scene 区分缓存。仅保存成功返回的非空图片字节。扫码后仍要校验当前用户权限。

## 验收

可用[小程序码离线评测](../evaluation.md#生成小程序码)验证不同应用、页面或 scene 不共用图片，撤销权限后不能获取缓存，失败响应不写缓存。用测试设备确认扫码落到指定页面。
