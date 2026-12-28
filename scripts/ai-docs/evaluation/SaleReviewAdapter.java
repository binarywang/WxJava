package example;

import com.binarywang.wxjava.store.api.WxStoreService;
import com.binarywang.wxjava.store.bean.after.AfterSaleInfo;
import com.binarywang.wxjava.store.bean.after.AfterSaleInfoResponse;
import com.binarywang.wxjava.store.enums.AfterSaleStatus;
import com.binarywang.wxjava.store.enums.AfterSaleType;
import me.chanjar.weixin.common.error.WxErrorException;

import java.util.Arrays;

public final class SaleReviewAdapter {
  public static boolean refresh(WxStoreService wx, Cases cases, String operator, String localId) throws WxErrorException {
    String appId = wx.getConfig().getAppid();
    if (blank(appId) || blank(operator) || blank(localId)) {
      return false;
    }
    Cases.Entry entry = cases.find(operator, appId, localId);
    if (entry == null || blank(entry.afterSaleId) || blank(entry.orderId)) {
      return false;
    }
    AfterSaleInfoResponse response = wx.getAfterSaleService().get(entry.afterSaleId);
    AfterSaleInfo info = response != null && response.isSuccess() ? response.getInfo() : null;
    if (info == null || !entry.afterSaleId.equals(info.getAfterSaleOrderId()) || !entry.orderId.equals(info.getOrderId())
        || info.getUpdateTime() == null || info.getUpdateTime() <= 0 || info.getUpdateTime() <= entry.updatedAt) {
      return false;
    }
    boolean knownType = Arrays.stream(AfterSaleType.values()).anyMatch(t -> t.getKey().equals(info.getType()));
    boolean knownStatus = Arrays.stream(AfterSaleStatus.values()).anyMatch(s -> s.getKey().equals(info.getStatus()));
    if (!knownType || !knownStatus) {
      cases.review(entry, info.getUpdateTime());
      return false;
    }
    return cases.save(entry, info.getType(), info.getStatus(), info.getUpdateTime());
  }

  private static boolean blank(String value) {
    return value == null || value.trim().isEmpty();
  }
}
