package example;

import com.github.binarywang.wxpay.bean.transfer.TransferBillsGetResult;
import com.github.binarywang.wxpay.bean.transfer.TransferBillsRequest;
import com.github.binarywang.wxpay.bean.transfer.TransferBillsRequest.TransferSceneReportInfo;
import com.github.binarywang.wxpay.bean.transfer.TransferBillsResult;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import java.util.Arrays;

public final class MerchantTransferAdapter {
  public static TransferBillsResult submit(WxPayService pay, PayoutLedger ledger, String local)
      throws WxPayException {
    String app = pay.getConfig().getAppId();
    PayoutLedger.Order order = approved(ledger, pay.getConfig().getMchId(), app, local);
    if (order == null || !ledger.claim(order)) {
      return null;
    }
    TransferBillsRequest request = new TransferBillsRequest();
    request.setAppid(app);
    request.setOutBillNo(order.outBillNo);
    request.setOpenid(order.openid);
    request.setTransferAmount(order.cents);
    request.setTransferSceneId(order.scene);
    request.setTransferRemark(order.reason);
    request.setTransferSceneReportInfos(Arrays.asList(
        new TransferSceneReportInfo("活动名称", order.campaign),
        new TransferSceneReportInfo("奖励说明", order.reason)));
    TransferBillsResult result = pay.getTransferService().transferBills(request);
    return result != null && order.outBillNo.equals(result.getOutBillNo()) ? result : null;
  }

  public static boolean reconcile(WxPayService pay, PayoutLedger ledger, String local) throws WxPayException {
    String merchant = pay.getConfig().getMchId();
    String app = pay.getConfig().getAppId();
    PayoutLedger.Order order = approved(ledger, merchant, app, local);
    if (order == null || !ledger.pending(order)) {
      return false;
    }
    TransferBillsGetResult result = pay.getTransferService().getBillsByOutBillNo(order.outBillNo);
    return result != null && "SUCCESS".equals(result.getState())
        && merchant.equals(result.getMchId()) && app.equals(result.getAppid())
        && order.outBillNo.equals(result.getOutBillNo()) && order.openid.equals(result.getOpenid())
        && Integer.toString(order.cents).equals(result.getTransferAmount())
        && !blank(result.getTransferBillNo()) && ledger.settle(order, result.getTransferBillNo());
  }

  private static PayoutLedger.Order approved(PayoutLedger ledger, String merchant, String app, String local) {
    if (blank(merchant) || blank(app) || blank(local)) {
      return null;
    }
    PayoutLedger.Order order = ledger.find(merchant, app, local);
    if (order == null || order.outBillNo == null || !order.outBillNo.matches("[A-Za-z0-9]{1,32}")
        || order.cents <= 0 || blank(order.openid) || blank(order.scene)
        || blank(order.campaign) || blank(order.reason)) {
      return null;
    }
    return order;
  }

  private static boolean blank(String value) {
    return value == null || value.trim().isEmpty();
  }
}
