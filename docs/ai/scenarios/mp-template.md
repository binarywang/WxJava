# 公众号模板消息

[场景索引](../README.md) · [依赖与配置](../configuration.md#mp) · `WxMpService`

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

## 接入已有系统

[Controller](../templates/mp-template/MpTemplateController.java) 只接收事件 ID，操作者取自已认证的 `Principal`。把入口限制在有发送权限的业务流程内。单独发送只需配置 `WX_MP_APP_ID` 和 `WX_MP_SECRET`，接收回执时另行配置[公众号回调](mp-message.md)。

1. 实现 [MpTemplateService.Notifications](../templates/mp-template/MpTemplateService.java)。在 `claimIfPending` 核对操作者权限、当前公众号和事件状态，从服务端读取本公众号绑定的 OpenID、模板 ID 和业务字段。无权、已处理或正在发送时返回 `null`。
2. 按公众号、事件、收件人和模板建立唯一约束，用条件更新领取待发记录，生成唯一的 `claimId`。在请求微信前提交领取事务，避免发送成功后因本地事务回滚而重发。
3. 示例只填一个 `thing1`，按 Java 字符串长度限制为 1 到 20，纯空白也会拒绝。按已审核模板替换字段名、字段校验和测试断言。不要从客户端接收 OpenID、模板 ID 或模板内容。
4. 在 `record` 按领取标识更新状态。收到非空消息 ID 后按字符串原样保存，关联公众号和事件，返回 HTTP 202，表示微信已受理。最终送达状态需根据验签后的回执另行更新，重复回执应幂等处理。

未认证返回 401。领取失败或事件字段无效返回 409，均不调用发送接口。SDK 异常或消息 ID 为空时登记 `UNKNOWN` 并返回 502。若受理后写库失败，保持领取记录并告警，先核对结果，避免自动重发。

## 离线验收

在仓库根目录导出到新目录，使用 [MockMvc 测试](../templates/mp-template/MpTemplateTest.java) 检查 SDK 实际序列化的收件人、模板和数据，以及重复请求、异常和消息 ID 写回。首次构建需要下载 Maven 依赖，测试不向微信发送消息。

```shell
python3 -B scripts/ai-docs/wxjava.py template mp-template --maven-sdk 4.8.7.B --dest target/mp-template-tests
mvn -f target/mp-template-tests/pom.xml test
```

模板用 Mock 模拟领取和写回。上线前还要用实际存储验证并发领取、写回失败和回执乱序。

要评测 Agent 能否在已有 Java 8 业务项目中复用通知存储并正确保存消息 ID，可运行[独立接入任务](../evaluation.md#公众号模板消息)。
