# 小程序订阅消息

[场景索引](../README.md) · [单账号配置](../configuration.md#miniapp) · [发送接口](../../../weixin-java-miniapp/src/main/java/cn/binarywang/wx/miniapp/api/WxMaSubscribeService.java) · [可运行模板](../templates/README.md)

适用于用户已主动订阅的小程序业务通知。先核对当前 AppID 下的模板 ID、字段名和类型。发送时从服务端的业务事件、账号绑定和订阅记录取得参数，不能用请求中的 OpenID 或客户端传来的订阅结果直接放行。

用户在公众号中订阅时，使用[公众号订阅通知](mp-subscribe.md)。两个产品的 OpenID、模板 ID 和消息对象不能混用。

## 服务端调用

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

示例中的 `data(fields)` 直接使用传入列表。先按实际模板校验字段名、值和长度，避免空值和重复字段名。[消息序列化器](../../../weixin-java-miniapp/src/main/java/cn/binarywang/wx/miniapp/json/adaptor/WxMaSubscribeMessageGsonAdapter.java) 按名称将字段写入 JSON 对象，同名字段会覆盖前一个值。

## 对接已有通知服务

1. 在 [Notifications.claimIfPending](../templates/miniapp-subscribe/MiniappSubscribeService.java) 中核对调用者对事件的权限、当前应用下的用户绑定和对应模板的订阅授权。按应用、事件、收件人和模板建立唯一约束。用同一事务领取待发送事件并预留可用订阅次数。无权、已拒绝、额度不足或重复领取时返回 `null`。
2. 提交领取事务后再调用 SDK。模板演示一个只含 `thing1` 的通知，标题按 Java 字符串长度限制为 20。接入时把字段构造、校验和测试一起换成项目的实际模板。
3. `sendSubscribeMsg` 返回 `void`。正常返回时记录 `ACCEPTED`，只代表接口受理。异常时示例记为 `UNKNOWN` 并返回空的 502 响应。根据错误码和业务记录区分拒绝、失败和结果未知。若发送后落库失败或进程中断，保留领取记录并核查，避免自动重发。日志不写 OpenID、消息正文和异常原文。

在已有队列消费者中可直接调用服务层。需要 HTTP 入口时，[Controller](../templates/miniapp-subscribe/MiniappSubscribeController.java) 只接收事件 ID 和已认证身份。未登录返回 401，不能领取或数据校验失败返回 409，已受理返回 202。

## 验收

运行 [MockMvc 测试](../templates/miniapp-subscribe/MiniappSubscribeTest.java)，核对序列化后的收件人、模板 ID 与字段。重复事件只发送一次，拒绝授权、应用不符或数据无效时不调用 SDK，异常不标记成功。在业务系统补测并发领取、撤销授权和发送后写回失败。
