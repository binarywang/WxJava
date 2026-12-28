# 公众号订阅通知

[场景索引](../business.md) · [公众号配置](../configuration.md#mp) · [服务接口](../../../weixin-java-mp/src/main/java/me/chanjar/weixin/mp/api/WxMpSubscribeMsgService.java) · [离线测试](../examples/business/BusinessScenariosTest.java)

本例使用 `weixin-java-mp` 的 `WxMpService` 发送公众号订阅通知（`bizsend`）。先在业务系统核对用户授权的公众号、模板和收件人。若用户在小程序里完成订阅，请改用[小程序订阅消息](miniapp-subscribe.md)。公众号的[模板消息](mp-template.md)也有独立接口。

## 发送前

从服务端的业务记录选取已授权的公众号和对应 OpenID，按应用、事件、模板和收件人原子去重。只使用该公众号下已获授权的模板。按模板定义校验字段名、类型和长度，拒绝空字段。不要接受客户端指定的收件人、模板或任意消息正文。

```java
import java.util.Map;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.subscribe.WxMpSubscribeMessage;

class MpSubscribe {
  static String send(WxMpService mp, String openId, String templateId, Map<String, String> fields)
      throws WxErrorException {
    WxMpSubscribeMessage message = WxMpSubscribeMessage.builder()
        .toUser(openId).templateId(templateId).dataMap(fields).build();
    return mp.getSubscribeMsgService().send(message);
  }
}
```

传给 `dataMap` 的值是字符串。[序列化器](../../../weixin-java-mp/src/main/java/me/chanjar/weixin/mp/util/json/WxMpSubscribeMessageGsonAdapter.java)会把每个字段写入 `data.<字段名>.value`。例如模板字段为 `thing1` 时，可传入 `Collections.singletonMap("thing1", "已备货")`。不要自行再包一层 `value`。

## 验收

- [当前实现](../../../weixin-java-mp/src/main/java/me/chanjar/weixin/mp/api/impl/WxMpSubscribeMsgServiceImpl.java)的 `send` 读取响应中的 `msgid`，返回字符串。将其与公众号及业务事件关联，分别记录请求受理和最终送达。
- [旧版预检](../onboarding.md#旧版公众号订阅通知)发现 `send` 返回 `void` 时，只能按业务事件登记受理，不能假设已取得消息 ID。另一个方法 `sendOnce` 对应一次性订阅消息，返回布尔值，不能替代这里的 `send`。
- 模拟未订阅、应用不匹配和重复事件，确认不会发送。用实际模板核对序列化的收件人、模板 ID 和各字段。
- 非零 `errcode` 会引发 `WxErrorException`。不要把异常或空消息 ID 标记为送达。超时或受理后写回失败时保留事件，先核对结果，避免重复发送。
