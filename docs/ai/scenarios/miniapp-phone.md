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
    if (phoneCode == null || phoneCode.trim().isEmpty() || openid == null || openid.trim().isEmpty()) {
      throw new IllegalArgumentException("缺少手机号授权码或当前登录身份");
    }
    return service.getUserService().getPhoneNumber(phoneCode, openid);
  }
}
```

调用前从当前登录绑定读取同一小程序的非空 OpenID，供微信校验。按[绑定模板](../templates/miniapp-phone/MiniappPhoneService.java)分别读取 `getCountryCode()` 和 `getPurePhoneNumber()`，两者都必须是非空 ASCII 数字串。保留前导零，不从完整号码截取纯号码。写入时在同一事务内复核当前绑定和号码归属，冲突时禁止自动合并。仅向页面显示脱敏号码。

按[多租户绑定示例](../examples/miniapp-login/MultiTenantPhone.java)传入服务选择方法。Spring Boot 和 Solon 多账号项目使用 `tenants::getWxMaService`，原生 SDK 使用可信服务映射的 `services::get`。复用[多租户登录](multi-tenant.md)保存在服务端的身份，不接受客户端指定的租户、AppID 或 OpenID。

已有多租户登录的 Spring MVC 项目可用 `template miniapp-phone --miniapp-mode multi` [单独导出手机号接口](../templates/README.md#多租户登录后绑定手机号)，无需重建登录接口。

先[按实际版本适配](../onboarding.md#按实际版本适配)，核对 `WxMaUserService` 和实际实现。

- 4.1.0 没有 `getPhoneNumber`。旧版 `getPhoneNoInfo(sessionKey, encryptedData, iv)` 使用加密数据，不能用手机号 code 替代这些参数。
- 4.8.0 只有单参数 `getPhoneNumber`，无法传入 OpenID。
- 当前接口的双参数默认方法会委托给单参数方法。使用自定义实现时，要确认它像 [WxMaUserServiceImpl](../../../weixin-java-miniapp/src/main/java/cn/binarywang/wx/miniapp/api/impl/WxMaUserServiceImpl.java) 一样实际传递 `openid`。需要该校验时，先确认实现支持再接入。

## 验收

用[独立测试工程](../templates/README.md#独立运行-mockmvc-测试)运行单账号或多账号成功用例。若 `openid` 断言失败，检查业务绑定是否仍有效，再确认所用的 `WxMaUserService` 实现是否把该字段写进请求。不要删除断言或记录请求原文。

Mock 正常号码、空结果、过期 code 和号码已被占用。区号带 `+` 或纯号码含空格、字母、全角数字时，确认未调用绑定组件。失败时保留原绑定。真机验证取消授权不会请求后端。
