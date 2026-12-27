# 企业微信群机器人

[场景索引](../business.md) · [依赖与配置](../configuration.md#cp) · `WxCpService`

按业务群选择服务端保存的机器人 Webhook。只允许受信配置，不能从用户请求直接读取目标地址。

```java
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.api.WxCpService;

class CpRobot {
  static void notifyGroup(WxCpService cp, String configuredWebhook, String text)
      throws WxErrorException {
    cp.getGroupRobotService().sendText(configuredWebhook, text, null, null);
  }
}
```

此例不提醒任何成员。限制消息内容和频率，关闭包含完整 Webhook 的请求日志。应用消息单独使用[成员通知](cp-message.md)。

## 验收

Mock 校验群地址和文本。重复事件去重，日志不含 Webhook 参数，未授权时不向真实群发送。
