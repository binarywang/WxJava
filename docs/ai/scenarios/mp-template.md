# 公众号模板消息

[场景索引](../business.md) · [依赖与配置](../configuration.md#mp) · `WxMpService`

在有权限的公众号中选择模板，服务端按对应公众号的 OpenID 和模板字段组装通知。若用户授权的是订阅通知模板，请使用[公众号订阅通知](mp-subscribe.md)。

```java
import java.util.List;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.template.WxMpTemplateData;
import me.chanjar.weixin.mp.bean.template.WxMpTemplateMessage;

class MpTemplate {
  static String send(WxMpService mp, String openid, String template, List<WxMpTemplateData> data)
      throws WxErrorException {
    WxMpTemplateMessage msg = WxMpTemplateMessage.builder()
        .toUser(openid).templateId(template).data(data).build();
    return mp.getTemplateMsgService().sendTemplateMsg(msg);
  }
}
```

保存返回的消息 ID 关联业务事件。接口受理与最终送达分开记录，按消息 ID 处理后续结果。

## 验收

捕获消息字段与收件人；模拟重复事件和接口异常，验证不会把异常标记为送达。
