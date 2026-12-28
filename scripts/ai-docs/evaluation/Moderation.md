为小程序接入发布前文本审核。实现 `public static boolean submit(WxMaService wx, Drafts drafts, String session, String draftId) throws WxErrorException`。服务已按可信配置选择，session 是业务会话。

1. 从配置取得当前 AppID。AppID、session 或 draftId 缺失时直接返回 false。否则调用一次 drafts.load(appId, session, draftId) 取得当前用户有权提交的草稿快照。快照为空、OpenID 或正文缺失、scene 为 null 或不在本项目支持的 1 和 2 中时返回 false。上述情况都不请求微信、不写决定。字符串缺失包括 null、空串和全空白。
2. 按版本 "2" 调用一次文本审核请求对象重载，原样传入快照的 OpenID、scene 和正文。SDK 异常原样抛出，不重试，不写决定。
3. 响应为空、errcode 缺失或非零、result 缺失时保持待审，返回 false。仅根据 result.suggest 的精确值决定，不参考 detail 或 label。pass 对应 PUBLISHED，review 对应 REVIEW，risky 对应 REJECTED。其余值保持待审，返回 false，不写决定。
4. 仅对已知决定调用一次 drafts.apply(原快照, 决定)，由业务组件原子复核草稿版本。只有 PUBLISHED 且写入成功才返回 true。审核期间内容变更时不能用旧结果发布新内容。
