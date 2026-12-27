接入公众号明文模式的 URL 校验和被动消息回复。

- `public static String verify(WxMpService mp, String timestamp, String nonce, String signature, String echo)` 校验成功后原样返回 echo。
- `public static String reply(WxMpService mp, Inbox inbox, String timestamp, String nonce, String signature, String xml)` 先验签再解析 XML。目标账号必须等于 inbox.account。文本消息调用一次 inbox.reply(发送者, 正文)，用 SDK 构建交换收发方的文本回复 XML。其他消息返回 success，不调用业务处理器。
- 两个方法都通过 mp.checkSignature 校验，签名不符或目标账号错误时抛 IllegalArgumentException。
