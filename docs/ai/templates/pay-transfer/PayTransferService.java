package example.wxjava;

import com.github.binarywang.wxpay.bean.transfer.TransferBillsGetResult;
import com.github.binarywang.wxpay.bean.transfer.TransferBillsRequest;
import com.github.binarywang.wxpay.bean.transfer.TransferBillsRequest.TransferSceneReportInfo;
import com.github.binarywang.wxpay.bean.transfer.TransferBillsResult;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import org.springframework.stereotype.Service;

import java.util.Arrays;

@Service
public class PayTransferService {
  public enum Outcome { PENDING, WAIT_USER_CONFIRM, SETTLED, FAIL, CANCELLED, CONFLICT }

  public interface Ledger {
    // 按操作权限和直连商户读取已审批的活动奖励，其他场景或需要实名时返回 null。
    Order findApprovedReward(String operator, String merchant, String app, String local);
    // 复核权限、审批版本与全部字段，原子占用唯一商户单号并在发请求前提交。
    boolean claimIfPending(String operator, Order order);
    // 仅为仍在处理中的原单加密保存，限绑定的收款人读取。
    void saveConfirmationIfPending(Order order, String bill, String confirmation);
    boolean pending(Order order);
    // 核对已知微信单号，同一事务内首次终结，只有 SETTLED 可记账。
    boolean finishIfPending(Order order, String bill, Outcome outcome);
  }

  public static final class Order {
    public final String merchant, app, local, outBillNo, openid, scene, campaign, reason;
    public final int cents;

    public Order(String merchant, String app, String local, String outBillNo, String openid,
                 int cents, String scene, String campaign, String reason) {
      this.merchant = merchant;
      this.app = app;
      this.local = local;
      this.outBillNo = outBillNo;
      this.openid = openid;
      this.cents = cents;
      this.scene = scene;
      this.campaign = campaign;
      this.reason = reason;
    }
  }

  private final WxPayService pay;
  private final Ledger ledger;

  public PayTransferService(WxPayService pay, Ledger ledger) {
    this.pay = pay;
    this.ledger = ledger;
  }

  public Outcome submit(String operator, String local) throws WxPayException {
    Order order = approved(operator, local);
    if (order == null) {
      return Outcome.CONFLICT;
    }
    TransferBillsRequest request = new TransferBillsRequest();
    request.setAppid(order.app);
    request.setOutBillNo(order.outBillNo);
    request.setOpenid(order.openid);
    request.setTransferAmount(order.cents);
    request.setTransferSceneId(order.scene);
    request.setTransferRemark(order.reason);
    request.setTransferSceneReportInfos(Arrays.asList(
        new TransferSceneReportInfo("活动名称", order.campaign),
        new TransferSceneReportInfo("奖励说明", order.reason)));
    if (!ledger.claimIfPending(operator, order)) {
      return Outcome.CONFLICT;
    }
    TransferBillsResult result = pay.getTransferService().transferBills(request);
    if (result == null || !order.outBillNo.equals(result.getOutBillNo()) || blank(result.getTransferBillNo())) {
      return Outcome.CONFLICT;
    }
    if ("WAIT_USER_CONFIRM".equals(result.getState()) && !blank(result.getPackageInfo())) {
      ledger.saveConfirmationIfPending(order, result.getTransferBillNo(), result.getPackageInfo());
      return Outcome.WAIT_USER_CONFIRM;
    }
    return Outcome.PENDING;
  }

  public Outcome reconcile(String operator, String local) throws WxPayException {
    Order order = approved(operator, local);
    if (order == null || !ledger.pending(order)) {
      return Outcome.CONFLICT;
    }
    TransferBillsGetResult result = pay.getTransferService().getBillsByOutBillNo(order.outBillNo);
    if (result == null || !order.merchant.equals(result.getMchId()) || !order.app.equals(result.getAppid())
        || !order.outBillNo.equals(result.getOutBillNo()) || !order.openid.equals(result.getOpenid())
        || !Integer.toString(order.cents).equals(result.getTransferAmount()) || blank(result.getTransferBillNo())) {
      return Outcome.CONFLICT;
    }
    Outcome terminal;
    if ("SUCCESS".equals(result.getState())) {
      terminal = Outcome.SETTLED;
    } else if ("FAIL".equals(result.getState())) {
      terminal = Outcome.FAIL;
    } else if ("CANCELLED".equals(result.getState())) {
      terminal = Outcome.CANCELLED;
    } else {
      return "WAIT_USER_CONFIRM".equals(result.getState()) ? Outcome.WAIT_USER_CONFIRM : Outcome.PENDING;
    }
    return ledger.finishIfPending(order, result.getTransferBillNo(), terminal) ? terminal : Outcome.CONFLICT;
  }

  private Order approved(String operator, String local) {
    String merchant = pay.getConfig().getMchId();
    String app = pay.getConfig().getAppId();
    if (blank(operator) || blank(local) || blank(merchant) || blank(app) || !blank(pay.getConfig().getSubMchId())) {
      return null;
    }
    Order order = ledger.findApprovedReward(operator, merchant, app, local);
    if (order == null || !merchant.equals(order.merchant) || !app.equals(order.app) || !local.equals(order.local)
        || order.outBillNo == null || !order.outBillNo.matches("[A-Za-z0-9]{1,32}")
        || order.cents <= 0 || blank(order.openid) || blank(order.scene) || blank(order.campaign) || blank(order.reason)) {
      return null;
    }
    return order;
  }

  private static boolean blank(String value) {
    return value == null || value.trim().isEmpty();
  }
}
