# 企业微信应用消息

[接入准备](../README.md) · [单账号配置](../configuration.md#cp) · [WxCpService](../../../weixin-java-cp/src/main/java/me/chanjar/weixin/cp/api/WxCpService.java)

使用企业自建应用，配置应用 Secret、AgentId 和企业 ID，确认出口 IP、应用可见范围和成员 UserID。由服务端将业务用户映射为允许接收通知的单个成员。

## 服务端调用

```java
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.message.WxCpMessage;
import me.chanjar.weixin.cp.bean.message.WxCpMessageSendResult;

class CpMessage {
  static WxCpMessageSendResult send(WxCpService service, String userId, String text)
      throws WxErrorException {
    if (userId == null || userId.isEmpty() || !userId.equals(userId.trim())
        || "@all".equalsIgnoreCase(userId) || userId.contains("|") || text == null || text.trim().isEmpty()) {
      throw new IllegalArgumentException("请指定单个成员和消息正文");
    }
    WxCpMessage message = WxCpMessage.TEXT()
        .agentId(service.getWxCpConfigStorage().getAgentId())
        .toUser(userId).content(text).build();
    if (message.getAgentId() == null || message.getAgentId().longValue() <= 0) {
      throw new IllegalArgumentException("请核对应用 AgentId");
    }
    return service.getMessageService().send(message);
  }
}
```

从已授权的业务事件读取成员和正文。检查返回码及 `invalidUser`、`unlicensedUser` 等字段，将不可达成员反馈给通知系统。按业务事件和成员去重，遇到超时先核对发送结果。接口受理后仍需确认实际送达。

[Spring MVC 模板](../templates/cp-message/CpMessageService.java)保留 SDK 的 AgentId 类型，仅在调用业务系统的 `Deliveries.claim` 时转为 `Long`。可与[企业微信网页登录](cp-oauth.md)共用同一份 Starter 配置，4.8.0 和 4.8.7.B 已覆盖组合测试。4.1.0 的 `WxCpMessageSendResult` 缺少 `getUnlicensedUser()`，只能直接编译上面的发送示例。需要核对未许可成员时，选用能读取该字段的版本，保留模板的结果校验。

模板在 SDK 发送抛出 `WxErrorException` 或运行时异常时登记 `UNKNOWN`，接口返回 HTTP 502。业务系统应保留领取记录，重复请求同一事件时让 `claim` 返回 `null`，接口返回 HTTP 409。先核对实际送达情况，避免自动重发。

## 验收

Mock 发送服务检查 AgentId、成员和消息内容。覆盖无效成员、超时和广播输入。可用[应用消息离线评测](../evaluation.md#企业微信应用消息)检查 Agent 实现的授权、消息内容和结果登记。联调仅发送给授权测试成员并确认收到。
