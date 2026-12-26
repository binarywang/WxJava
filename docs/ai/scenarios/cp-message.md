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
    WxCpMessage message = WxCpMessage.TEXT()
        .agentId(service.getWxCpConfigStorage().getAgentId())
        .toUser(userId).content(text).build();
    return service.getMessageService().send(message);
  }
}
```

调用前拒绝空收件人、@all 和包含 | 的列表。检查返回码及 invalidUser、unlicensedUser 等字段，将不可达成员反馈给通知系统。按业务事件和成员去重，仅对可恢复错误有限重试。

## 验收

Mock 发送服务检查 AgentId、成员和消息内容。覆盖无效成员、超时和广播输入。联调仅发送给授权测试成员并确认收到。
