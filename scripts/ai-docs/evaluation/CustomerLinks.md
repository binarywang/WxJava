为企业微信客户联系接入只增量合并的客户查询和已确认的关系解除。实现两个公开静态方法。调用方已按可信配置选择服务，业务系统按成员串行处理任务。字符串缺失包括 null、空串和全空白。

1. `boolean refresh(WxCpService wx, Relations store, String operator, String userId) throws WxErrorException`。从配置读取企业 ID。企业 ID、操作人或成员 UserID 缺失时直接返回 false。否则调用一次 store.authorize(operator, corpId, userId)，无授权时返回 false，不请求微信。
2. 授权通过后按该成员 UserID 调用一次 SDK 获取客户列表。列表为 null 或含缺失的外部联系人 ID 时整批返回 false，不写入。空列表返回 true，不写入。非空列表按完整 ID 区分大小写去重后，调用一次 store.merge(原授权, 去重后的 ID 集合)，原样返回结果。列表中未出现的历史关系均保留。
3. `boolean unlink(WxCpService wx, Relations store, String operator, String eventId)`。企业 ID、操作人或事件编号缺失时直接返回 false。否则调用一次 store.confirmed(operator, corpId, eventId) 获取业务系统核准的解除记录。记录为空或成员 UserID、外部联系人 ID 缺失时返回 false，不修改关系。仅调用一次 store.remove(原记录, corpId, 成员 UserID, 外部联系人 ID) 并原样返回结果。此操作只修改本地关系，不调用微信。
4. 所有异常原样抛出，不自动重试。禁止用查询失败、空列表或可见范围变化推断关系已解除。
