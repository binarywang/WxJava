package me.chanjar.weixin.cp.api.impl;

import com.google.gson.JsonObject;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.enums.WxType;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.cp.api.WxCpMiniAppPayService;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.bean.miniapppay.WxCpMiniAppPayBill;
import me.chanjar.weixin.cp.bean.miniapppay.WxCpMiniAppPayNotification;
import me.chanjar.weixin.cp.bean.miniapppay.WxCpMiniAppPayOrder;
import me.chanjar.weixin.cp.bean.miniapppay.WxCpMiniAppPayOrderRequest;
import me.chanjar.weixin.cp.bean.miniapppay.WxCpMiniAppPayPrepay;
import me.chanjar.weixin.cp.bean.miniapppay.WxCpMiniAppPayRefund;
import me.chanjar.weixin.cp.bean.miniapppay.WxCpMiniAppPayRefundDetail;
import me.chanjar.weixin.cp.bean.miniapppay.WxCpMiniAppPayRefundRequest;
import me.chanjar.weixin.cp.bean.miniapppay.WxCpMiniAppPaySign;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;
import org.apache.commons.lang3.StringUtils;

import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.MiniAppPay.*;

@RequiredArgsConstructor
public class WxCpMiniAppPayServiceImpl implements WxCpMiniAppPayService {
  private final WxCpService cpService;

  private <T extends WxCpBaseResp> T post(String path, JsonObject request, Class<T> type) throws WxErrorException {
    try {
      String url = cpService.getWxCpConfigStorage().getApiUrl(path);
      String response = cpService.post(url, request.toString());
      WxError error = WxError.fromJson(response, WxType.CP);
      if (error.getErrorCode() != 0) {
        throw new WxErrorException(error);
      }
      return WxCpGsonBuilder.create().fromJson(response, type);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  private void require(String value, int max, String field) {
    if (StringUtils.isBlank(value) || value.codePointCount(0, value.length()) > max) {
      throw new IllegalArgumentException(field + "不能为空且长度不能超过" + max);
    }
  }

  private void checkOrder(String mchId, String outTradeNo) {
    require(mchId, 32, "mchid");
    if (outTradeNo == null || !outTradeNo.matches("[A-Za-z0-9_|*-]{6,32}")) {
      throw new IllegalArgumentException("商户订单号格式不正确");
    }
  }

  private void checkAmount(Integer total, String currency) {
    if (total == null || total <= 0 || !"CNY".equals(currency)) {
      throw new IllegalArgumentException("订单总金额必须为正整数分，币种为CNY");
    }
  }

  private void checkDetail(WxCpMiniAppPayOrderRequest.Detail detail) {
    if (detail == null || detail.getGoodsDetail() == null) {
      return;
    }
    for (WxCpMiniAppPayOrderRequest.Goods goods : detail.getGoodsDetail()) {
      if (goods == null || goods.getQuantity() == null || goods.getQuantity() <= 0
        || goods.getUnitPrice() == null || goods.getUnitPrice() < 0) {
        throw new IllegalArgumentException("商品数量或单价无效");
      }
      require(goods.getMerchantGoodsId(), 32, "merchant_goods_id");
    }
  }

  @Override
  public WxCpMiniAppPayPrepay createOrder(WxCpMiniAppPayOrderRequest order) throws WxErrorException {
    if (order == null || order.getAmount() == null || order.getPayer() == null
      || order.getSceneInfo() == null || order.getSceneInfo().getStoreInfo() == null) {
      throw new IllegalArgumentException("下单须指定金额、支付者、终端和门店信息");
    }
    checkOrder(order.getMchId(), order.getOutTradeNo());
    require(order.getAppId(), 32, "appid");
    require(order.getDescription(), 127, "description");
    require(order.getPayer().getOpenId(), 128, "openid");
    require(order.getSceneInfo().getPayerClientIp(), 45, "payer_client_ip");
    require(order.getSceneInfo().getStoreInfo().getId(), 32, "store_info.id");
    checkAmount(order.getAmount().getTotal(), order.getAmount().getCurrency());
    checkDetail(order.getDetail());
    return post(CREATE_ORDER, WxCpGsonBuilder.create().toJsonTree(order).getAsJsonObject(), WxCpMiniAppPayPrepay.class);
  }

  @Override
  public WxCpMiniAppPaySign getSign(String appId, String prepayId, String nonce, long timestamp)
    throws WxErrorException {
    require(appId, 32, "appid");
    require(prepayId, 128, "prepay_id");
    if (nonce == null || !nonce.matches("[A-Za-z0-9]{1,32}") || timestamp <= 0) {
      throw new IllegalArgumentException("请提供有效的随机字符串及秒级时间戳");
    }
    JsonObject body = new JsonObject();
    body.addProperty("appid", appId);
    body.addProperty("prepay_id", prepayId);
    body.addProperty("sign_type", "RSA");
    body.addProperty("nonce", nonce);
    body.addProperty("timestamp", timestamp);
    return post(GET_SIGN, body, WxCpMiniAppPaySign.class);
  }

  private JsonObject orderKey(String mchId, String outTradeNo) {
    checkOrder(mchId, outTradeNo);
    JsonObject body = new JsonObject();
    body.addProperty("mchid", mchId);
    body.addProperty("out_trade_no", outTradeNo);
    return body;
  }

  @Override
  public WxCpMiniAppPayOrder getOrder(String mchId, String outTradeNo) throws WxErrorException {
    return post(GET_ORDER, orderKey(mchId, outTradeNo), WxCpMiniAppPayOrder.class);
  }

  @Override
  public void closeOrder(String mchId, String outTradeNo) throws WxErrorException {
    post(CLOSE_ORDER, orderKey(mchId, outTradeNo), WxCpBaseResp.class);
  }

  private void checkRefundNo(String outRefundNo) {
    if (outRefundNo == null || !outRefundNo.matches("[A-Za-z0-9_|*@-]{1,64}")) {
      throw new IllegalArgumentException("商户退款单号格式不正确");
    }
  }

  @Override
  public WxCpMiniAppPayRefund refund(WxCpMiniAppPayRefundRequest request) throws WxErrorException {
    if (request == null || request.getAmount() == null) {
      throw new IllegalArgumentException("退款申请及金额不能为空");
    }
    require(request.getAppId(), 32, "appid");
    checkOrder(request.getMchId(), request.getOutTradeNo());
    checkRefundNo(request.getOutRefundNo());
    WxCpMiniAppPayRefundRequest.Amount amount = request.getAmount();
    checkAmount(amount.getTotal(), amount.getCurrency());
    if (amount.getRefund() == null || amount.getRefund() <= 0 || amount.getRefund() > amount.getTotal()) {
      throw new IllegalArgumentException("退款金额须为正整数分且不超过原订单金额");
    }
    if (request.getReason() != null) {
      require(request.getReason(), 80, "reason");
    }
    if (request.getFundsAccount() != null && !"AVAILABLE".equals(request.getFundsAccount())) {
      throw new IllegalArgumentException("仅支持指定可用余额账户");
    }
    return post(REFUND, WxCpGsonBuilder.create().toJsonTree(request).getAsJsonObject(), WxCpMiniAppPayRefund.class);
  }

  @Override
  public WxCpMiniAppPayRefundDetail getRefundDetail(String mchId, String outRefundNo) throws WxErrorException {
    require(mchId, 32, "mchid");
    checkRefundNo(outRefundNo);
    JsonObject body = new JsonObject();
    body.addProperty("mchid", mchId);
    body.addProperty("out_refund_no", outRefundNo);
    return post(GET_REFUND_DETAIL, body, WxCpMiniAppPayRefundDetail.class);
  }

  @Override
  public WxCpMiniAppPayBill getBill(
    String mchId, LocalDate billDate, String billType, String tarType) throws WxErrorException {
    require(mchId, 32, "mchid");
    if (mchId.length() < 8 || billDate == null) {
      throw new IllegalArgumentException("请提供有效商户号及账单日期");
    }
    JsonObject body = new JsonObject();
    body.addProperty("bill_date", billDate.toString());
    body.addProperty("mchid", mchId);
    if (billType != null) {
      if (!"ALL".equals(billType) && !"SUCCESS".equals(billType) && !"REFUND".equals(billType)) {
        throw new IllegalArgumentException("账单类型须为ALL、SUCCESS或REFUND");
      }
      body.addProperty("bill_type", billType);
    }
    if (tarType != null) {
      if (!"GZIP".equals(tarType)) {
        throw new IllegalArgumentException("仅支持GZIP压缩");
      }
      body.addProperty("tar_type", tarType);
    }
    return post(GET_BILL, body, WxCpMiniAppPayBill.class);
  }

  @Override
  public WxCpMiniAppPayNotification parseNotification(String body, String signature, String timestamp, String nonce) {
    return WxCpMiniAppPayNotifyParser.parse(cpService.getWxCpConfigStorage(), body, signature, timestamp, nonce);
  }
}
