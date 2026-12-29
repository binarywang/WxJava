# 新版商家转账

[场景索引](../README.md) · [依赖与配置](../configuration.md#pay) · `WxPayService`

以下示例采用直连商户、用户确认收款、活动奖励场景。调用方从可信服务端配置选择支付服务，校验操作人权限。按[发起商家转账](https://pay.weixin.qq.com/doc/v3/merchant/4012716434)核对已开通的场景、报备项和收款人信息要求。示例仅覆盖无需传入收款人姓名、报备项为活动名称和奖励说明的业务。其他场景和授权后转账见[新版转账说明](../../NEW_TRANSFER_API_USAGE.md)。

`PayoutLedger` 是业务接口，生产环境需持久化。以下约定让提交超时与并发查单都能沿用原商户单号。

1. `find` 按商户号、AppID 和本地编号读取已审批的不可变快照。收款 OpenID 必须属于该应用，金额为整数分。商户单号在审批时保存，对同一商户唯一。
2. `claim` 原子复核审批并占用单号，事务提交后才调用 SDK。重复提交返回 false。请求超时或结果不明时保留占用，交给查单任务处理。进程在占用后崩溃也需纳入排查。
3. `pending` 仅允许查已占用且未完成的原单。`settle` 以原快照为条件，在同一事务中完成状态更新与记账，仅首次成功返回 true。通知和查单共用该写入逻辑。

```java
import com.github.binarywang.wxpay.bean.transfer.TransferBillsGetResult;
import com.github.binarywang.wxpay.bean.transfer.TransferBillsRequest;
import com.github.binarywang.wxpay.bean.transfer.TransferBillsRequest.TransferSceneReportInfo;
import com.github.binarywang.wxpay.bean.transfer.TransferBillsResult;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import java.util.Arrays;

class PayTransfer {
  interface PayoutLedger {
    Order find(String merchant, String app, String local);
    boolean claim(Order order);
    boolean pending(Order order);
    boolean settle(Order order, String transferBillNo);

    interface Order {
      String outBillNo();
      String openid();
      int cents();
      String scene();
      String campaign();
      String reason();
    }
  }

  public static TransferBillsResult submit(WxPayService pay, PayoutLedger ledger, String local)
      throws WxPayException {
    String app = pay.getConfig().getAppId();
    PayoutLedger.Order order = approved(ledger, pay.getConfig().getMchId(), app, local);
    if (order == null || !ledger.claim(order)) {
      return null;
    }
    TransferBillsRequest request = new TransferBillsRequest();
    request.setAppid(app);
    request.setOutBillNo(order.outBillNo());
    request.setOpenid(order.openid());
    request.setTransferAmount(order.cents());
    request.setTransferSceneId(order.scene());
    request.setTransferRemark(order.reason());
    request.setTransferSceneReportInfos(Arrays.asList(
        new TransferSceneReportInfo("活动名称", order.campaign()),
        new TransferSceneReportInfo("奖励说明", order.reason())));
    TransferBillsResult result = pay.getTransferService().transferBills(request);
    return result != null && order.outBillNo().equals(result.getOutBillNo()) ? result : null;
  }

  public static boolean reconcile(WxPayService pay, PayoutLedger ledger, String local) throws WxPayException {
    String merchant = pay.getConfig().getMchId();
    String app = pay.getConfig().getAppId();
    PayoutLedger.Order order = approved(ledger, merchant, app, local);
    if (order == null || !ledger.pending(order)) {
      return false;
    }
    TransferBillsGetResult result = pay.getTransferService().getBillsByOutBillNo(order.outBillNo());
    return result != null && "SUCCESS".equals(result.getState())
        && merchant.equals(result.getMchId()) && app.equals(result.getAppid())
        && order.outBillNo().equals(result.getOutBillNo()) && order.openid().equals(result.getOpenid())
        && Integer.toString(order.cents()).equals(result.getTransferAmount())
        && !blank(result.getTransferBillNo()) && ledger.settle(order, result.getTransferBillNo());
  }

  private static PayoutLedger.Order approved(PayoutLedger ledger, String merchant, String app, String local) {
    if (blank(merchant) || blank(app) || blank(local)) {
      return null;
    }
    PayoutLedger.Order order = ledger.find(merchant, app, local);
    if (order == null || order.outBillNo() == null || !order.outBillNo().matches("[A-Za-z0-9]{1,32}")
        || order.cents() <= 0 || blank(order.openid()) || blank(order.scene())
        || blank(order.campaign()) || blank(order.reason())) {
      return null;
    }
    return order;
  }

  private static boolean blank(String value) {
    return value == null || value.trim().isEmpty();
  }
}
```

提交返回的 `WAIT_USER_CONFIRM` 表示还需用户确认。按[商户单号查询转账单](https://pay.weixin.qq.com/doc/v3/merchant/4012716437)核对结果。当前 SDK 的请求金额是 Integer，查单金额是 String，示例精确比较整数分文本。只有查单成功且归属和金额匹配时才尝试记账。

`reconcile` 返回 false 表示本次没有新增成功账务。生产系统需区分等待、失败、撤销、字段不匹配和已记账，分别处理后续查询、终止或人工核查。不要记录 OpenID、确认收款参数或完整响应。旧版 SDK 缺少这组接口时先做版本适配。

## 接入已有系统

用 [完整模板](../templates/pay-transfer/PayTransferController.java) 接入上述活动奖励流程。先在隔离目录导出项目，版本替换为业务系统使用的已核对版本。

```shell
python3 scripts/ai-docs/wxjava.py template pay-transfer --maven-sdk 4.8.7.B --dest /tmp/wxjava-transfer
```

- 实现 [PayTransferService.Ledger](../templates/pay-transfer/PayTransferService.java)。从登录身份和已审批的本地单读取快照，核对场景白名单、报备项、限额和实名要求。限制操作权限并启用防跨站请求保护。不要把 SDK 请求包在占用单号的数据库事务中。
- 对 `/wechat/pay/transfers/{local}/submit` 发 POST，只传本地单号。202 表示仍需查单。确认参数只在账本中加密保存，另由业务端校验收款人后交付。若超时后查到待确认但缺少确认参数，转人工核查，禁止换单重发。
- 对同一单的 `/reconcile` 发 POST。202 继续等待，200 需区分 `SETTLED`、`FAIL`、`CANCELLED`。仅首个匹配的成功终态记账。409 先复核权限、原单状态和字段差异，502 按原单查询。后台任务还需扫描长期占用的单据，设置退避和人工核查期限。
- 用 `plan "新版商家转账" --project <项目目录> --review` 分别检查提交和查单位置。代码位置仅辅助定位，需用业务数据库验证事务边界和并发幂等。


## 验收

先运行[模板测试](../templates/pay-transfer/PayTransferTest.java)，再使用[商家转账离线评测](../evaluation.md#新版商家转账)验证审批拒绝、重复提交、超时查原单、待确认、金额与收款人不符和并发记账。测试项目使用内存模拟账本，不连接商户系统。
