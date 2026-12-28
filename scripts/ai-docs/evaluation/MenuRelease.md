为公众号接入普通菜单的只读预览和管理员确认后的发布。调用方已选择服务并串行执行同一公众号的变更。复用已有 MenuChanges，提供以下两个公开静态方法，均可抛出 WxErrorException。

1. `WxMpMenu preview(WxMpService wx)`。调用一次菜单查询并原样返回，包括尚无菜单时的 null。不能创建或删除菜单。
2. `boolean publish(WxMpService wx, MenuChanges changes, String operator, String changeId)`。当前 AppID、operator 或 changeId 缺失时返回 false，不领取变更。否则只调用一次 changes.claim(operator, appId, changeId)。无权、未确认或已领取时返回 null，此时直接返回 false，不访问菜单。缺失包括 null、空串和全空白。
3. 领取成功后查询一次旧菜单，将完整查询结果的 toJson() 传给 changes.backup(原变更, 旧菜单 JSON)，无菜单时传 null。备份失败立即停止。使用变更中的 approvedJson 构造 WxMenu，仅调用一次 menuCreate(WxMenu) 创建普通菜单，不删除旧菜单。管理员已核准按钮与域名，approvedJson 是当前 SDK 支持的普通菜单创建格式。
4. 创建未抛异常时即使返回 null 也必须回读一次。仅在回读的普通菜单存在且按钮与核准内容相同时返回 true。比较有序按钮列表，包括名称、类型、事件 key、URL 和子菜单；忽略菜单 ID 和个性化菜单。空子菜单以空列表表示。
5. SDK 和存储异常原样抛出。不得自动重试、删除、回滚或释放已领取的变更。
