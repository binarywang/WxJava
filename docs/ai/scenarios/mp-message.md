# 公众号消息接收与回复

[接入准备](../README.md) · [单账号配置](../configuration.md#mp) · [WxMpService](../../../weixin-java-mp/src/main/java/me/chanjar/weixin/mp/api/WxMpService.java)

下方最小示例仅适用于明文模式。加密推送请用[完整回调模板](../templates/mp-message/MpMessageController.java)。配置服务器 URL 和一致的 token。GET 验证时用 checkSignature(timestamp, nonce, signature) 校验，通过才原样返回 echostr。加密或兼容模式需单独处理 msg_signature、解密和加密回复。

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

## 安全模式与兼容模式

使用原始需求获取接入计划。若同时提到明文和加密，先核对公众号后台设置，再用原始需求和 `--answers '{"direction":"encrypted-reply"}'` 续答加密回调，或选 `reply` 续答明文回调。

若启动模块或显式附加模块声明了 `wx.mp.aes-key`，未指定模式的需求（包括 `mp-message`）也会触发追问。保留原需求、启动模块及附加模块，按后台设置续答。模板在运行时密钥非空时走加密链路，选择明文并不会覆盖项目的配置。不要为了套用明文示例删除已有密钥。

若 `template.mpEncrypted` 为 `true`，导出和预检均使用 `--mp-encrypted`。该选项会为单账号 Starter 增加密钥占位符，并将 [Inbox](../templates/mp-message/MpMessageService.java) 的 `requireEncryption()` 默认值设为 `true`。直接导出通用 `mp-message` 模板仍使用明文配置。

```sh
python3 -B scripts/ai-docs/wxjava.py plan '公众号安全模式回调'
python3 -B scripts/ai-docs/wxjava.py template mp-message --mp-encrypted --maven-sdk 4.8.7.B --dest target/mp-secure
mvn -f target/mp-secure/pom.xml test
```

MCP 的 `get_example` 使用 `{"scenario":"mp-message","template":"all","mp_encrypted":true}`。配置好实际 classpath 后，向 `preflight_scenario` 传入相同参数。已有项目合并时保留强制加密设置并核对下列属性，原生 SDK 项目核对当前 `WxMpConfigStorage` 的 AppID、token 和 AES 密钥。

```properties
wx.mp.aes-key=${WX_MP_AES_KEY}
```

- 从公众号后台取得对应的 EncodingAESKey，使用独立的环境变量注入。配置密钥后，模板只接收加密 POST。模板按 [WxMpCryptUtil](../../../weixin-java-mp/src/main/java/me/chanjar/weixin/mp/util/crypto/WxMpCryptUtil.java) 的处理方式忽略半角空格，检查标准 Base64 格式（32 字节对应 43 个字符，末尾可有一个 `=`）。非空密钥格式错误或强制加密时缺少密钥，POST 返回 HTTP 503，不回退到明文。格式正确仍须联调确认账号与密钥匹配。GET 校验仍使用 `signature`。
- POST 要求 `encrypt_type=aes`，检查时间窗口后，向 `WxMpXmlMessage.fromEncryptedXml` 依次传入报文、当前配置、时间戳、nonce 和 `msg_signature`。兼容模式也只路由解密后的消息，核对目标原始 ID，验签或解密失败时拒绝请求。
- 有回复时用同一账号的 `toEncryptedXml` 返回加密 XML。无需回复时返回 `success`。关闭消息解析类的 DEBUG 日志，避免输出解密后的消息。不要记录原始请求、签名、密钥或用户标识。
- 加密需求的 `plan --verify` 会预检 Controller 和 Service。在实际 SDK classpath 上用 `preflight mp-message --template all --mp-encrypted` 核对完整模板。单独预检本页的最小示例只覆盖明文。运行 [MockMvc 测试](../templates/mp-message/MpMessageTest.java)，确认加密回复能解密，错误签名、明文降级和目标账号不符均不触发业务。

### 审查已有加密回调

```sh
python3 -B scripts/ai-docs/wxjava.py plan '公众号安全模式回调' --project target/mp-secure --review --save-snapshot target/mp-secure-before.json
python3 -B scripts/ai-docs/wxjava.py plan '公众号安全模式回调' --project target/mp-secure --review --baseline target/mp-secure-before.json --fail-on-regression
```

在 `steps[].review.business.mpEncryption` 查看生产源码中的文件和行号。未定位时返回 `null`，快照中对应的 `gaps` 指标为 1。加密和明文使用不同的快照范围，升级后请重新生成加密基线。

| 指标 | 静态检查的线索 |
| --- | --- |
| `mpDecrypt` | SDK 的 `WxMpXmlMessage.fromEncryptedXml` 调用 |
| `mpEncryptReply` | 声明为 SDK 的 `WxMpXmlOutMessage` 的对象调用 `toEncryptedXml` |
| `mpRequireEncryption` | 模板中 `requireEncryption()` 直接返回 `true` |
| `mpRejectMissingKey` | 读取密钥的方法内，强制加密分支抛出异常 |

这些位置用于人工追踪。封装方法、链式构造、其他实现或启动时校验可能无法识别。找到调用也不能证明线上入口实际走到该分支。请检查业务实现是否覆盖强制加密设置，并用实际回调入口测试缺失密钥、错误签名和明文请求。

## 关注后回复欢迎语

上面的最小示例只处理文本。导出 [完整模板](../templates/mp-message/MpMessageService.java) 后，在已有的 `MpMessageService.Inbox` 实现中覆盖 `welcomeOnce(String account, String sender, long createTime)`，例如返回字符串 `"欢迎关注"`。默认实现返回 `null`，表示不回复。

模板只在 `MsgType=event` 且 `Event=subscribe` 时调用该方法。关注事件可以没有 `MsgId`。固定文案无需写库。若要记录业务状态，按公众号原始 ID、事件类型、发送者和 `CreateTime` 建立独立的去重键，在事务内保存处理结果，重试时复用。时间精度有限，不要把事件作为发放权益的唯一凭据。取消关注、已关注后的扫码和订阅通知授权事件均不触发欢迎语。

## 验收

用合成文本 XML 断言收发双方互换，未启用欢迎语时非文本返回 success。用[回调测试](../templates/mp-message/MpMessageTest.java)验证重复关注事件复用回复、新时间的再次关注独立处理，缺失事件时间或账号不符时拒绝。错误签名不得解析正文，重复投递不得重复触发业务。后台保存 URL 后用测试账号发送文本。
