# 小程序订阅消息

[场景索引](../business.md) · [依赖与配置](../configuration.md#miniapp) · `WxMaService`

用户主动订阅后，按应用、用户、模板和业务事件记录可发送的通知。模板字段名和类型取自已选模板。

```java
import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaSubscribeMessage;
import java.util.List;
import me.chanjar.weixin.common.error.WxErrorException;

class MiniappSubscribe {
  static void send(WxMaService ma, String openid, String template, List<WxMaSubscribeMessage.MsgData> fields)
      throws WxErrorException {
    WxMaSubscribeMessage message = WxMaSubscribeMessage.builder()
        .toUser(openid).templateId(template).data(fields).build();
    ma.getSubscribeService().sendSubscribeMsg(message);
  }
}
```

由服务端生成字段列表，例如 new WxMaSubscribeMessage.MsgData("thing1", value)。仅在模板实际含有该字段时使用。发送完成后更新通知记录，用户拒绝订阅时停止。

## 验收

捕获消息，核对同一应用下的收件人和字段。重复业务事件只入队一次，拒绝授权时不调用 SDK。
