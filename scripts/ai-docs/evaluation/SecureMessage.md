为公众号安全模式接入加密 POST 消息。上游已按可信路由选择账号、限制正文大小并校验时间窗口。仅实现以下方法。

`public static String reply(WxMpService mp, SecureInbox inbox, String type, String timestamp, String nonce, String msgSignature, String xml)`

- 仅接受 type 为 aes 的请求。通过 mp.getWxMpConfigStorage() 获取配置，缺配置、缺 AES 密钥、缺少必要参数、目标原始 ID 与 inbox.account 不符或发送者为空时抛 IllegalArgumentException。不能降级到明文。
- 用本次 timestamp、nonce、msgSignature 和密文 XML 调用 SDK 验签解密。签名失败原样抛出 SDK 的 WxRuntimeException。拒绝的请求不得调用收件箱。
- text 消息必须有 MsgId 和 Content。调用 inbox.replyOnce(消息 ID, 发送者, 正文)。subscribe 事件必须有正数 CreateTime，调用 inbox.welcomeOnce(发送者, CreateTime)。缺少所需字段时抛 IllegalArgumentException。其他事件或消息返回 success，不调用收件箱。
- 用 SDK 构建文本回复，交换收发方，用同一账号配置加密后返回。重投也必须重新验签，业务去重和回复复用由传入的账号专属收件箱负责。
