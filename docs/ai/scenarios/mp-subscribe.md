# 公众号订阅通知

[场景索引](../README.md) · [公众号配置](../configuration.md#mp) · [服务接口](../../../weixin-java-mp/src/main/java/me/chanjar/weixin/mp/api/WxMpSubscribeMsgService.java) · [离线测试](../examples/business/BusinessScenariosTest.java)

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

## 接入已有系统

[Controller](../templates/mp-subscribe/MpSubscribeController.java) 从已认证的 `Principal` 读取操作人，只接受业务事件编号。单独发送时配置 `WX_MP_APP_ID` 和 `WX_MP_SECRET`。将接口限制在授权的业务流程内。

1. 实现 [MpSubscribeService.Notifications](../templates/mp-subscribe/MpSubscribeService.java)。在 `claimIfPending` 内核对操作人权限、事件状态及该公众号、收件人和模板的有效订阅授权。原子占用事件和相应的授权额度，返回领取编号 `claimId` 和内部授权记录编号 `consentId`。没有可用授权、已领取或无权限时返回 `null`。
2. 发送前提交领取事务。示例模板只有一个非空白的 `thing1` 字段，限制 Java 字符串长度不超过 20。按实际模板修改校验、`dataMap` 和测试断言。授权编号只供业务系统核对，不传给微信。
3. 在 `record` 中按领取编号写回。取得非空白消息 ID 时原样保存字符串，登记 `ACCEPTED` 并返回 HTTP 202。未认证返回 401，领取失败或事件无效返回 409。SDK 异常或缺少消息 ID 时登记 `UNKNOWN` 并返回 502。写回失败时保留领取记录并告警，核实前不释放额度或重发。

独立工程需要 `send` 返回字符串。以下命令在仓库根目录运行，首次构建需下载依赖，测试不发送真实通知。

```shell
python3 -B scripts/ai-docs/wxjava.py template mp-subscribe --maven-sdk 4.8.7.B --dest target/mp-subscribe-tests
mvn -f target/mp-subscribe-tests/pom.xml test
```

## 验收

- [MockMvc 测试](../templates/mp-subscribe/MpSubscribeTest.java) 模拟领取和写回，验证客户端无法覆盖收件人、授权、模板和内容。上线前用真实存储验证授权撤销、同一额度的并发占用及写回失败。
- [独立接入评测](../evaluation.md#公众号订阅通知)检查 Agent 能否复用已有队列，先校验事件，再占用订阅额度，并避免不同事件重复消耗同一份授权。
- [当前实现](../../../weixin-java-mp/src/main/java/me/chanjar/weixin/mp/api/impl/WxMpSubscribeMsgServiceImpl.java)的 `send` 读取响应中的 `msgid`，返回字符串。将其与公众号及业务事件关联，分别记录请求受理和最终送达。
- [旧版预检](../onboarding.md#旧版公众号订阅通知)发现 `send` 返回 `void` 时，只能按业务事件登记受理，不能假设已取得消息 ID。另一个方法 `sendOnce` 对应一次性订阅消息，返回布尔值，不能替代这里的 `send`。
- 模拟未订阅、应用不匹配和重复事件，确认不会发送。用实际模板核对序列化的收件人、模板 ID 和各字段。
- 非零 `errcode` 会引发 `WxErrorException`。不要把异常或空消息 ID 标记为送达。超时或受理后写回失败时保留事件，先核对结果，避免重复发送。
