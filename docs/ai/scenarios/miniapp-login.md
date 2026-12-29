# 小程序登录

[接入准备](../README.md) · [单账号配置](../configuration.md#miniapp) · [Solon 插件](../configuration.md#solon) · [WxMaService](../../../weixin-java-miniapp/src/main/java/cn/binarywang/wx/miniapp/api/WxMaService.java)

小程序用 wx.login 获取临时 code，通过 HTTPS 交给登录接口。服务端按可信应用配置选择账号。不要接受客户端自报的 OpenID。

## 服务端调用

```java
import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaJscode2SessionResult;
import me.chanjar.weixin.common.error.WxErrorException;

class MiniappLogin {
  static String exchange(WxMaService service, String loginCode) throws WxErrorException {
    if (loginCode == null || loginCode.trim().isEmpty()) {
      throw new IllegalArgumentException("缺少登录码");
    }
    WxMaJscode2SessionResult identity = service.getUserService().getSessionInfo(loginCode);
    if (identity == null || identity.getOpenid() == null || identity.getOpenid().trim().isEmpty()) {
      throw new IllegalArgumentException("缺少登录身份");
    }
    return identity.getOpenid();
  }
}
```

拒绝空 OpenID。用 (AppID, OpenID) 查绑定，首次登录按业务策略注册或要求验证已有账号。用唯一约束处理并发绑定，再由现有认证组件签发会话。不要返回 SDK 原始结果或记录 session_key。

## 验收

Mock 用户服务覆盖已绑定、首次登录和无效 code。不同 AppID 的相同 OpenID 不应串号，并发首次登录只创建一个绑定。联调用新 code，失败后重新获取。
