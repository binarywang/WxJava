# 公众号消息接收与回复

[接入准备](../README.md) · [单账号配置](../configuration.md#mp) · [WxMpService](../../../weixin-java-mp/src/main/java/me/chanjar/weixin/mp/api/WxMpService.java)

本例仅适用于后台选择明文模式的公众号。配置服务器 URL 和一致的 token。GET 验证时用 checkSignature(timestamp, nonce, signature) 校验，通过才原样返回 echostr。加密或兼容模式需单独处理 msg_signature、解密和加密回复。

## 服务端调用

```java
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.message.WxMpXmlMessage;
import me.chanjar.weixin.mp.bean.message.WxMpXmlOutMessage;

class MpMessage {
  static String reply(WxMpService service, String timestamp, String nonce,
                      String signature, String xml) {
    if (!service.checkSignature(timestamp, nonce, signature)) {
      throw new IllegalArgumentException("消息签名无效");
    }
    WxMpXmlMessage in = WxMpXmlMessage.fromXml(xml);
    if (!"text".equals(in.getMsgType())) {
      return "success";
    }
    return WxMpXmlOutMessage.TEXT().content("已收到")
        .fromUser(in.getToUser()).toUser(in.getFromUser()).build().toXml();
  }
}
```

POST 入口限制报文大小，检查必要参数、时间窗口和目标原始 ID（解析后、回复前），拒绝非法请求。文本回复按 UTF-8 输出 XML。接入业务写操作前按账号和消息 ID 去重，事件另设去重键。已有 WxMpMessageRouter 时复用路由。

## 验收

用合成文本 XML 断言收发双方互换，非文本返回 success。错误签名不得解析正文，重复投递不得重复触发业务。后台保存 URL 后用测试账号发送文本。
