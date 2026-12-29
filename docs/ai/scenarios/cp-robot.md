# 企业微信群机器人

[场景索引](../README.md) · [依赖与配置](../configuration.md#cp) · `WxCpService`

按业务群选择服务端保存的机器人 Webhook。用户请求只传业务群编号和事件编号。操作人从已认证会话取得，企业 ID 从服务配置读取。下例的 `claim` 由业务系统实现，在服务端检查权限、限流并按企业、群、事件原子去重，再返回已审核的地址和正文。

```java
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.api.WxCpService;

import java.nio.charset.StandardCharsets;

class CpRobot {
  enum Outcome { ACCEPTED, INVALID, UNKNOWN }

  static class Notice {
    String webhook;
    String text;
    int maxBytes;
  }

  interface Outbox {
    Notice claim(String operator, String corpId, String groupId, String eventId);
    void record(Notice notice, Outcome outcome);
  }

  static boolean notifyGroup(WxCpService cp, Outbox outbox, String operator, String groupId, String eventId)
      throws WxErrorException {
    String corpId = cp.getWxCpConfigStorage().getCorpId();
    if (blank(corpId) || blank(operator) || blank(groupId) || blank(eventId)) {
      return false;
    }
    Notice notice = outbox.claim(operator, corpId, groupId, eventId);
    if (notice == null) {
      return false;
    }
    if (blank(notice.webhook) || blank(notice.text)
        || notice.text.getBytes(StandardCharsets.UTF_8).length > notice.maxBytes) {
      outbox.record(notice, Outcome.INVALID);
      return false;
    }
    try {
      cp.getGroupRobotService().sendText(notice.webhook, notice.text, null, null);
    } catch (WxErrorException | RuntimeException e) {
      outbox.record(notice, Outcome.UNKNOWN);
      throw e;
    }
    outbox.record(notice, Outcome.ACCEPTED);
    return true;
  }

  private static boolean blank(String value) {
    return value == null || value.trim().isEmpty();
  }
}
```

[四参数重载](../../../weixin-java-cp/src/main/java/me/chanjar/weixin/cp/api/impl/WxCpGroupRobotServiceImpl.java)接收完整 Webhook。三参数重载使用配置中的默认机器人，多群通知不要回退到默认地址。两个提醒参数都传 `null`，不提醒任何成员。应用消息单独使用[成员通知](cp-message.md)。

`maxBytes` 由业务系统按群策略和接口限制设置。发送返回后再登记受理结果，登记失败或发送超时时保留领取记录，核实实际送达情况后再决定是否补发。关闭会输出完整 Webhook 或正文的请求日志，异常处理也不要记录这些字段。

## 接入已有 Spring MVC 项目

执行 `python3 -B scripts/ai-docs/wxjava.py template cp-robot` 预览[完整模板](../templates/README.md)。入口 `POST /wechat/cp/groups/{groupId}/events/{eventId}/notify` 复用管理端认证与写操作防护，只传本地业务群编号和事件编号。

1. 实现 [Outbox.claimIfPending](../templates/cp-robot/CpRobotService.java)，检查操作人对当前企业、业务群和事件的权限，执行限流。对企业、群、事件建立唯一约束，原子领取后提交事务，再发送通知。重复或未授权时返回 `null`。
2. 模板使用[SDK 默认域名和路径](../../../weixin-java-cp/src/main/java/me/chanjar/weixin/cp/constant/WxCpApiPathConsts.java)。从服务端密钥存储读取该群的 `key` 参数值，传给 `Notice` 的 `webhookKey`。模板只接受字母、数字、下划线和连字符，不接收完整地址。正文来自已审核事件，按 UTF-8 字节数检查。
3. `record` 只保存领取编号和状态。未登录返回 401，未领取或输入无效返回 409，受理返回 202，发送异常登记 `UNKNOWN` 并返回 502。受理不代表已读。未知结果或登记失败时保留领取记录，不按 HTTP 状态自动重发。

上线前检查 [BaseWxCpServiceImpl.executeNormal](../../../weixin-java-cp/src/main/java/me/chanjar/weixin/cp/api/impl/BaseWxCpServiceImpl.java) 及 HTTP 客户端日志。当前源码在这条请求路径只记录操作名和结果，失败时保留错误码或异常类型。请核对项目实际依赖版本，旧版可能输出正文。调用方收到的异常仍可能包含完整地址，避免直接打印异常链。用占位数据模拟成功、微信报错和超时，确认应用、代理及追踪系统都不含密钥和正文。

## 验收

用[群机器人离线评测](../evaluation.md#企业微信群机器人)检查目标群、正文、提醒列表、重复事件和异常路径。联调只使用授权测试群，核查应用、HTTP 客户端和代理日志是否已脱敏。
