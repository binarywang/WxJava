# 微信小店售后查询

[场景索引](../README.md) · [依赖与配置](../configuration.md#store) · `WxStoreService`

按 `store.getConfig().getAppid()`、操作人和本地售后记录编号核对权限。只从已授权记录中取出小店售后单号、原订单号和上次更新时间。两个编号都保留原始字符串。调用 `get` 时传入售后单号。

```java
import com.binarywang.wxjava.store.api.WxStoreService;
import com.binarywang.wxjava.store.bean.after.AfterSaleInfo;
import com.binarywang.wxjava.store.bean.after.AfterSaleInfoResponse;
import com.binarywang.wxjava.store.enums.AfterSaleStatus;
import com.binarywang.wxjava.store.enums.AfterSaleType;
import me.chanjar.weixin.common.error.WxErrorException;

import java.util.Arrays;

class StoreAfterSale {
  interface Snapshot {
    // 绑定已授权的售后记录，写入时再次核对权限和版本。
    boolean save(String type, String status, long updatedAt);
    void review(long updatedAt);
  }

  static boolean refresh(WxStoreService store, String afterSaleId, String orderId, long updatedAt,
      Snapshot snapshot) throws WxErrorException {
    if (afterSaleId == null || afterSaleId.trim().isEmpty() || orderId == null || orderId.trim().isEmpty()) {
      return false;
    }
    AfterSaleInfoResponse response = store.getAfterSaleService().get(afterSaleId);
    AfterSaleInfo info = response != null && response.isSuccess() ? response.getInfo() : null;
    if (info == null || !afterSaleId.equals(info.getAfterSaleOrderId()) || !orderId.equals(info.getOrderId())
        || info.getUpdateTime() == null || info.getUpdateTime() <= 0 || info.getUpdateTime() <= updatedAt) {
      return false;
    }
    boolean knownType = Arrays.stream(AfterSaleType.values()).anyMatch(t -> t.getKey().equals(info.getType()));
    boolean knownStatus = Arrays.stream(AfterSaleStatus.values()).anyMatch(s -> s.getKey().equals(info.getStatus()));
    if (!knownType || !knownStatus) {
      snapshot.review(info.getUpdateTime());
      return false;
    }
    return snapshot.save(info.getType(), info.getStatus(), info.getUpdateTime());
  }
}
```

按店铺和售后单号分别保存快照，用 `long` 保存秒级 `update_time`。写入时只接受更新的快照，避免较早的查询覆盖新状态。处理未知值时保留已确认状态，按售后单和更新时间去重核查任务。

按 [AfterSaleType](../../../weixin-java-store/src/main/java/com/binarywang/wxjava/store/enums/AfterSaleType.java) 的 `getKey()` 识别接口值，例如 `REFUND_GOODS` 对应 `RETURN`。保留 [AfterSaleStatus](../../../weixin-java-store/src/main/java/com/binarywang/wxjava/store/enums/AfterSaleStatus.java) 中退款完成和退货退款完成的区别。查询只更新本地状态，入库以仓库验收为准，重复查询不能触发退款或库存变更。

## 接入 Spring MVC

按宿主实际版本导出模板。需要共用查单、发货和比价配置时，在 `store-after-sale` 后追加 `store-order store-delivery store-product`。

```shell
python3 scripts/ai-docs/wxjava.py template store-after-sale --maven-sdk 4.8.7.B --dest /tmp/wxjava-store-after-sale
```

- 保留宿主的登录、权限和 CSRF 保护。调用 [POST /wechat/store/after-sales/{localId}/refresh](../templates/store-after-sale/StoreAfterSaleController.java) 时只传本地售后记录编号。单店 Starter 的 AppID 必须与授权记录一致。
- 实现 [StoreAfterSaleService.Cases](../templates/store-after-sale/StoreAfterSaleService.java)。首次查询的 `updatedAt` 可设为 0。以店铺和售后单号为唯一键，同一订单允许多笔售后。`save` 在事务中复核操作权限、原订单和本地绑定，条件更新要求库内时间严格小于新时间，只有更新一行才返回 true。
- `review` 复核归属后写入去重的核查任务，保留已确认快照和待核查时间。人工处理前重新查询，避免把迟到的旧状态覆盖到更新的记录上。不要持久化完整上游响应。
- 200 只返回 `type`、`status` 和 `updateTime`。401 或 403 检查登录和记录授权。409 表示未写入，核对平台业务结果、编号、更新时间、并发冲突和核查任务。502 表示 SDK 抛出微信异常。禁止根据 HTTP 成功或退款完成状态自动入库。

## 验收

运行[模板测试](../templates/store-after-sale/StoreAfterSaleTest.java)，确认两笔售后独立更新，并检查响应中没有用户标识或退款明细。

用[售后查询离线评测](../evaluation.md#微信小店售后查询)检查同一订单多笔售后、跨店查询、未知状态及乱序返回。联调时核对同一售后单的重复查询和人工核查记录。
