为企业微信同步授权范围内的部门层级。实现 `public static boolean sync(WxCpService wx, Departments store, String operator) throws WxErrorException`。调用方已选择具有通讯录读取权限的应用。只同步部门，不处理成员和删除。

1. 当前企业 ID 或 operator 缺失时返回 false，不访问存储。否则调用一次 store.scope(operator, corpId) 获取授权。授权为空、根列表为空或其中有 null 或非正 ID 时返回 false，不请求微信。字符串缺失包括 null、空串和全空白。
2. 按根 ID 首次出现的顺序去重，逐个查询该根及其子部门，每个根只查一次，不能查询全企业。每次结果都必须包含该根。列表或部门为空、部门 ID 缺失或非正、父 ID 缺失或为负、名称缺失时返回 false。
3. 每个列表内，除该根外的部门必须能沿本次列表中的父 ID 到达根。根的父 ID 可为 0 或本列表之外的 ID。节点顺序不固定。遇到环、孤立节点或同一部门 ID 的名称或父 ID 不一致时返回 false。相同记录允许重复，多个根可嵌套。合并后也不得有环。
4. 全部通过后，只调用一次 store.merge(原授权, 去重后的部门集合)，原样返回结果。保留完整 long 精度、名称和父 ID。任何无效结果都不得写入。SDK 或存储异常原样抛出，不自动重试。
