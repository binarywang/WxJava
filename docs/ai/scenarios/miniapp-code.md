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

## Spring MVC 接入

运行 `python3 scripts/ai-docs/wxjava.py template miniapp-code` 查看[完整模板](../templates/README.md)。使用单账号 Starter 注入 `WxMaService`，将业务系统的登录身份映射到 `Principal`，注册实现 `MiniappCodeService.Store` 的 Spring Bean。

- 客户端请求 `POST /wechat/miniapp/links/{linkId}/code`，只传业务链接编号。服务端用 `resolve` 按用户、AppID 和编号校验当前授权。无权或链接不存在时返回 null。
- 模板约定 scene 为 1 至 32 位英文字母、数字、下划线或短横线。page 的每个路径段使用同一字符集，以单个斜杠分隔。业务系统应在保存链接时核对发布页面。
- `get` 未命中返回 null，`put` 保存图片副本。模板固定使用正式版、430 像素和自动配色。若支持多种样式，请把样式也纳入缓存键。
- 成功返回 `application/octet-stream` 图片字节，响应禁止客户端缓存。未登录返回 401，链接不可访问返回 404，参数或链接格式无效返回 400，微信接口异常或图片为空返回 502。

## 验收

可用[小程序码离线评测](../evaluation.md#生成小程序码)验证不同应用、页面或 scene 不共用图片，撤销权限后不能获取缓存，失败响应不写缓存。用测试设备确认扫码落到指定页面。
