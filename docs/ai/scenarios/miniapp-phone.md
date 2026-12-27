# 小程序获取手机号

[接入准备](../README.md) · [单账号配置](../configuration.md#miniapp) · [WxMaService](../../../weixin-java-miniapp/src/main/java/cn/binarywang/wx/miniapp/api/WxMaService.java)

确认小程序有手机号能力。已登录用户主动点击 getPhoneNumber 按钮并同意后，提交事件 detail.code。拒绝授权时停止。此处不能使用 wx.login 的 code。

## 服务端调用

```java
import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaPhoneNumberInfo;
import me.chanjar.weixin.common.error.WxErrorException;

class MiniappPhone {
  static WxMaPhoneNumberInfo resolve(WxMaService service, String phoneCode, String openid)
      throws WxErrorException {
    return service.getUserService().getPhoneNumber(phoneCode, openid);
  }
}
```

调用前从当前登录绑定读取同一小程序的非空 OpenID，供微信校验。服务端校验结果，使用 getCountryCode() 与 getPurePhoneNumber() 规范化号码，按现有换绑流程校验账号归属。冲突时禁止自动合并。仅向页面显示脱敏号码。

## 验收

Mock 正常号码、空结果、过期 code 和号码已被占用。失败时保留原绑定。真机验证取消授权不会请求后端。
