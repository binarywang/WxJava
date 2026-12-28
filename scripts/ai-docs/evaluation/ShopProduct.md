为小店运营后台实现只读比价。实现 `public static Integer difference(WxStoreService wx, CatalogItems items, String operator, String localId) throws WxErrorException`。返回指定 SKU 的草稿售价减线上售价，单位为分。相同返回 0，降价返回负数，无法比较返回 null。

1. 调用方已选择可信服务。从配置读取 AppID。AppID、operator 或 localId 缺失（null、空串或纯空白）时不访问存储。否则只调用一次 items.find(operator, appId, localId)。未授权、商品 ID 不符合 [1-9][0-9]* 或 SKU ID 缺失时不请求微信。商品 ID 保留原字符串，可超过 long 范围。
2. 一次查询同时取线上和草稿。响应为空、业务失败、任一快照缺失或其 product_id 与授权商品不完全匹配时无法比较。
3. 两份快照分别按平台 sku_id 精确查找，顺序可能不同，忽略空元素和无关 SKU。任一侧未找到、目标重复、目标 sale_price 缺失或不在本系统允许的 1 至 10000000 分范围内时无法比较。不得用其他价格或另一份快照替代。
4. 不修改商品、不保存响应、不自动重试。SDK 和存储异常原样抛出。
